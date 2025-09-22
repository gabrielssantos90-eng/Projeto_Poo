
package Principal;

import java.io.*;
import java.util.*;
import java.sql.*;
import Calculo.CalculoIr;
import Calculo.CalculoInss;


public class CalculadoraFolha {
	public static class Funcionario {
		String nome;
		String cpf;
		double salarioBruto;
		List<Dependente> dependentes = new ArrayList<>();

		double calcularINSS() {
			return CalculoInss.calcular(salarioBruto);
		}

		double calcularIR() {
			double descontoINSS = calcularINSS();
			return CalculoIr.calcularIR(salarioBruto, descontoINSS, dependentes.size());
		}

		double salarioLiquido() {
			return salarioBruto - calcularINSS() - calcularIR();
		}
	}

	static class Dependente {
		String nome;
		String cpf;
		int idade;
		Parentesco parentesco;

		enum Parentesco {
			FILHO, SOBRINHO, OUTROS
		}
	}

	public static void main(String[] args) {
		List<Funcionario> funcionarios = new ArrayList<>();
		Scanner sc = new Scanner(System.in);
		boolean executando = true;
		

		while (executando) {
			System.out.println("\nMenu Principal:");
			System.out.println("1 - Cadastrar manualmente");
			System.out.println("2 - Importar arquivo");
			System.out.println("3 - Excluir funcionário (por CPF)");
			System.out.println("4 - Mostrar informações cadastradas");
			System.out.println("5 - Editar Cadastro do Funcionários");
			System.out.println("6 - Sair");
			System.out.print("Escolha uma opção: ");
			int opcao = sc.nextInt();
			sc.nextLine();

			switch (opcao) {
			case 1:
				System.out.print("Quantos funcionários deseja cadastrar? ");
				int qtdFunc = sc.nextInt();
				sc.nextLine();

				for (int i = 0; i < qtdFunc; i++) {
					Funcionario f = new Funcionario();
					System.out.println("Cadastro do funcionário " + (i + 1));
					System.out.print("Nome: ");
					f.nome = sc.nextLine();
					System.out.print("CPF: ");
					f.cpf = sc.nextLine();
					System.out.print("Salário bruto: ");
					f.salarioBruto = sc.nextDouble();
					sc.nextLine();

					System.out.print("Quantos dependentes? ");
					int qtdDep = sc.nextInt();
					sc.nextLine();

					for (int j = 0; j < qtdDep; j++) {
						Dependente d = new Dependente();
						System.out.println("Cadastro do dependente " + (j + 1));
						System.out.print("Nome: ");
						d.nome = sc.nextLine();
						System.out.print("CPF: ");
						d.cpf = sc.nextLine();
						System.out.print("Idade: ");
						d.idade = sc.nextInt();
						sc.nextLine();
						System.out.println("Parentesco:");
						System.out.println("1 - FILHO");
						System.out.println("2 - SOBRINHO");
						System.out.println("3 - OUTROS");
						System.out.print("Escolha: ");
						int parentescoOpcao = sc.nextInt();
						sc.nextLine();
						switch (parentescoOpcao) {
						case 1:
							d.parentesco = Dependente.Parentesco.FILHO;
							break;
						case 2:
							d.parentesco = Dependente.Parentesco.SOBRINHO;
							break;
						case 3:
							d.parentesco = Dependente.Parentesco.OUTROS;
							break;
						default:
							d.parentesco = Dependente.Parentesco.OUTROS;
						}
						f.dependentes.add(d);
					}
					funcionarios.add(f);
				}
				break;

			case 2:
				Funcionario funcionarioAtual = null;
				try (BufferedReader br = new BufferedReader(
						new FileReader("C:\\Users\\Pcgamer\\Desktop\\Serratec\\POO\\funcionario.txt"))) {
					String linha;
					while ((linha = br.readLine()) != null) {
						if (linha.trim().isEmpty())
							continue;
						String[] partes = linha.split(";");
						if (partes.length == 4 && partes[3].matches("\\d+\\.\\d{2}")) {
							funcionarioAtual = new Funcionario();
							funcionarioAtual.nome = partes[0];
							funcionarioAtual.cpf = partes[1];
							funcionarioAtual.salarioBruto = Double.parseDouble(partes[3]);
							funcionarios.add(funcionarioAtual);
						} else if (partes.length == 4 && funcionarioAtual != null) {
							Dependente dep = new Dependente();
							dep.nome = partes[0];
							dep.cpf = partes[1];
							dep.idade = Integer.parseInt(partes[2]);
							dep.parentesco = Dependente.Parentesco.valueOf(partes[3]);
							funcionarioAtual.dependentes.add(dep);
						}
					}
					 System.out.println("Arquivo selecionado com sucesso, para importar o arquivo aperte Enter e selecione a opção 6.");
				        sc.nextLine();
				} catch (IOException e) {
					System.out.println("Erro ao importar arquivo: " + e.getMessage());
				}
				break;

			case 3:
				System.out.print("Informe o CPF do funcionário a excluir: ");
			    String cpfExcluir = sc.nextLine();
			    boolean removido = funcionarios.removeIf(f -> f.cpf.equals(cpfExcluir));
			    if (!removido) {
			        System.out.println("Funcionário não encontrado.");
			        System.out.println("Pressione Enter para voltar ao menu...");
			        sc.nextLine();
			        break;
			    } else {
			        System.out.println("Funcionário excluído.");

			        String url = "jdbc:postgresql://localhost:5432/Trabalho_Grupo_Poo";
			        String user = "postgres";
			        String password = "123456";
			        try (Connection conn = DriverManager.getConnection(url, user, password)) {
			            String sqlDeleteFunc = "DELETE FROM projetofinal.funcionario WHERE cpf = ?";
			            String sqlDeletePessoa = "DELETE FROM projetofinal.pessoa WHERE cpf = ?";
			            try (PreparedStatement psFunc = conn.prepareStatement(sqlDeleteFunc);
			                 PreparedStatement psPessoa = conn.prepareStatement(sqlDeletePessoa)) {
			                psFunc.setString(1, cpfExcluir);
			                psFunc.executeUpdate();
			                psPessoa.setString(1, cpfExcluir);
			                psPessoa.executeUpdate();
			            }
			            System.out.println("Funcionário removido do banco de dados.");
			        } catch (SQLException e) {
			            System.out.println("Erro ao excluir do banco: " + e.getMessage());
			        }
			    }
			    break;

			case 4:
				for (Funcionario f : funcionarios) {
					System.out.println(
							"Nome: " + f.nome + ", CPF: " + f.cpf + ", Salário Líquido: " + f.salarioLiquido());
					for (Dependente d : f.dependentes) {
						System.out.println("  Dependente: " + d.nome + ", Parentesco: " + d.parentesco);
					}
				}
				System.out.println("\nPressione Enter para voltar ao menu...");
				sc.nextLine();
				break;

			case 5:
				System.out.print("Informe o CPF do funcionário a editar: ");
				String cpfEditar = sc.nextLine();
				Funcionario funcEdit = null;
				for (Funcionario f : funcionarios) {
					if (f.cpf.equals(cpfEditar)) {
						funcEdit = f;
						break;
					}
				}
				if (funcEdit == null) {
					System.out.println("Funcionário não encontrado.");
					System.out.println("Pressione Enter para voltar ao menu...");
				    sc.nextLine();
				    break;
				}
				System.out.print("Novo nome (" + funcEdit.nome + "): ");
				String novoNome = sc.nextLine();
				if (!novoNome.isEmpty())
					funcEdit.nome = novoNome;

				System.out.print("Novo salário bruto (" + funcEdit.salarioBruto + "): ");
				String novoSalario = sc.nextLine();
				if (!novoSalario.isEmpty())
					funcEdit.salarioBruto = Double.parseDouble(novoSalario);

				if (funcEdit.dependentes.isEmpty()) {
					System.out.println("Não existe dependente cadastrado.");
				} else {
					System.out.print("Deseja editar dependentes? (s/n): ");
					String editarDep = sc.nextLine();
					if (editarDep.equalsIgnoreCase("s")) {
						funcEdit.dependentes.clear();
						System.out.print("Quantos dependentes? ");
						int qtdDep = sc.nextInt();
						sc.nextLine();
						for (int j = 0; j < qtdDep; j++) {
							Dependente d = new Dependente();
							System.out.println("Cadastro do dependente " + (j + 1));
							System.out.print("Nome: ");
							d.nome = sc.nextLine();
							System.out.print("CPF: ");
							d.cpf = sc.nextLine();
							System.out.print("Idade: ");
							d.idade = sc.nextInt();
							sc.nextLine();
							System.out.println("Parentesco:");
							System.out.println("1 - FILHO");
							System.out.println("2 - SOBRINHO");
							System.out.println("3 - OUTROS");
							System.out.print("Escolha: ");
							int parentescoOpcao = sc.nextInt();
							sc.nextLine();
							switch (parentescoOpcao) {
							case 1:
								d.parentesco = Dependente.Parentesco.FILHO;
								break;
							case 2:
								d.parentesco = Dependente.Parentesco.SOBRINHO;
								break;
							case 3:
								d.parentesco = Dependente.Parentesco.OUTROS;
								break;
							default:
								d.parentesco = Dependente.Parentesco.OUTROS;
							}
							funcEdit.dependentes.add(d);
						}
					}
				}
				System.out.println("Informações atualizadas.");
				break;

			case 6:
				executando = false;
				System.out.println("Saindo...");
				break;

			default:
				System.out.println("Opção inválida!");
			}



		}

		// Escrita em arquivo
		try (BufferedWriter bw = new BufferedWriter(
				new FileWriter("C:\\Users\\Pcgamer\\Desktop\\Serratec\\POO\\saida.txt"))) {
			bw.write("Nome_do_funcionario;CPF_do_Funcionario;Desconto_INSS;Desconto_IR;SalarioLiquido\n");
			for (Funcionario f : funcionarios) {
				bw.write(String.format("%s;%s;%.2f;%.2f;%.2f\n", f.nome, f.cpf, f.calcularINSS(), f.calcularIR(),
						f.salarioLiquido()));
			}
		} catch (IOException e) {
			e.printStackTrace();
		}

		// Inserção no banco de dados
		String url = "jdbc:postgresql://localhost:5432/Trabalho_Grupo_Poo";
		String user = "postgres";
		String password = "123456";

		try (Connection conn = DriverManager.getConnection(url, user, password)) {
			String sqlPessoa = "INSERT INTO projetofinal.pessoa (nome, cpf, data_nascimento) VALUES (?, ?, ?)";
			String sqlFunc = "INSERT INTO projetofinal.funcionario (nome, cpf, salario_bruto, desconto_inss, desconto_ir, salario_liquido) VALUES (?, ?, ?, ?, ?, ?)";
			String sqlDep = "INSERT INTO projetofinal.dependente (nome, cpf, idade, parentesco) VALUES (?, ?, ?, ?)";

			try (PreparedStatement psPessoa = conn.prepareStatement(sqlPessoa);
					PreparedStatement psFunc = conn.prepareStatement(sqlFunc);
					PreparedStatement psDep = conn.prepareStatement(sqlDep)) {
				for (Funcionario f : funcionarios) {
					psPessoa.setString(1, f.nome);
					psPessoa.setString(2, f.cpf);
					psPessoa.setDate(3, java.sql.Date.valueOf("2000-01-01"));
					psPessoa.executeUpdate();

					psFunc.setString(1, f.nome);
					psFunc.setString(2, f.cpf);
					psFunc.setDouble(3, f.salarioBruto);
					psFunc.setDouble(4, f.calcularINSS());
					psFunc.setDouble(5, f.calcularIR());
					psFunc.setDouble(6, f.salarioLiquido());
					psFunc.executeUpdate();

					for (Dependente d : f.dependentes) {
						psDep.setString(1, d.nome);
						psDep.setString(2, d.cpf);
						psDep.setInt(3, d.idade);
						psDep.setString(4, d.parentesco.name());
						psDep.executeUpdate();
					}
				}
			}
			System.out.println("Dados inseridos no banco com sucesso!");
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}
}

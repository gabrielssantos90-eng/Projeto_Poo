
package Interface;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

public class CalculadoraFolhaGUI extends JFrame {
    ArrayList<Funcionario> funcionarios = new ArrayList<>();
    DefaultTableModel model = new DefaultTableModel(new Object[]{"Nome", "CPF", "Salário"}, 0);
    JTable tabela = new JTable(model);

    public CalculadoraFolhaGUI() {
        setTitle("Funcionários");
        setSize(600, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JButton btnCadastrar = new JButton("Cadastrar");
        JButton btnEditar = new JButton("Editar");
        JButton btnExcluir = new JButton("Excluir");

        JPanel panel = new JPanel();
        panel.add(btnCadastrar);
        panel.add(btnEditar);
        panel.add(btnExcluir);

        add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(panel, BorderLayout.SOUTH);

        btnCadastrar.addActionListener(e -> cadastrarFuncionario());
        btnEditar.addActionListener(e -> editarFuncionario());
        btnExcluir.addActionListener(e -> excluirFuncionario());

        setVisible(true);
    }

    void cadastrarFuncionario() {
        String nome = JOptionPane.showInputDialog("Nome:");
        String cpf = JOptionPane.showInputDialog("CPF:");
        String salario = JOptionPane.showInputDialog("Salário:");
        funcionarios.add(new Funcionario(nome, cpf, Double.parseDouble(salario)));
        model.addRow(new Object[]{nome, cpf, salario});
    }

    void editarFuncionario() {
        int row = tabela.getSelectedRow();
        if (row >= 0) {
            String nome = JOptionPane.showInputDialog("Novo nome:", model.getValueAt(row, 0));
            String cpf = JOptionPane.showInputDialog("Novo CPF:", model.getValueAt(row, 1));
            String salario = JOptionPane.showInputDialog("Novo salário:", model.getValueAt(row, 2));
            funcionarios.set(row, new Funcionario(nome, cpf, Double.parseDouble(salario)));
            model.setValueAt(nome, row, 0);
            model.setValueAt(cpf, row, 1);
            model.setValueAt(salario, row, 2);
        }
    }

    void excluirFuncionario() {
        int row = tabela.getSelectedRow();
        if (row >= 0) {
            funcionarios.remove(row);
            model.removeRow(row);
        }
    }
}

class Funcionario {
    String nome, cpf;
    double salario;
    Funcionario(String nome, String cpf, double salario) {
        this.nome = nome;
        this.cpf = cpf;
        this.salario = salario;
    }
}

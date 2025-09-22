package Cadastros;




import java.util.ArrayList;
import java.util.List;

public class Funcionario extends Pessoa {
    private List<Dependente> dependentes = new ArrayList<>();

    public Funcionario(String nome, String cpf, java.time.LocalDate dataNascimento) {
        this.nome = nome;
        this.cpf = cpf;
        this.dataNascimento = dataNascimento;
    }

    public void adicionarDependente(Dependente d) throws DependenteException {
        for (Dependente dep : dependentes) {
            if (dep.cpf.equals(d.cpf)) {
                throw new DependenteException("CPF de dependente duplicado.");
            }
            
            
        }
        dependentes.add(d);
    }
   
    public List<Dependente> getDependentes() {
        return dependentes;
    }
}



package Cadastros;

public class Dependente extends Pessoa {
    int idade;
    Parentesco parentesco;

    public enum Parentesco {
        FILHO,
        SOBRINHO,
        OUTROS
    }

    public Dependente(String nome, String cpf, int idade, Parentesco parentesco) throws DependenteException {
        if (idade >= 18) throw new DependenteException("Dependente deve ser menor que 18 anos.");
        this.nome = nome;
        this.cpf = cpf;
        this.idade = idade;
        this.parentesco = parentesco;
    }
}	

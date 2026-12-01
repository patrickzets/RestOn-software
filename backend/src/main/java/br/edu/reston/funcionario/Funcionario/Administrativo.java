package Colaboradores;

// Especialização de Funcionarios para colaboradores da área administrativa
public class Administrativo extends Funcionarios {
    private String setor;

    public Administrativo(String nome, String cpf, double salario, String setor) {
        super(nome, cpf, salario);
        this.setor = setor;
    }

    public String getSetor() {
        return setor;
    }

    public void setSetor(String setor) {
        this.setor = setor;
    }
}

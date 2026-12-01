package Colaboradores;

// Especialização de Funcionarios para atendimento de salão e controle de seção de mesas
public class Garcom extends Funcionarios {
    private int numeroSecao;

    public Garcom(String nome, String cpf, double salario, int numeroSecao) {
        super(nome, cpf, salario);
        this.numeroSecao = numeroSecao;
    }

    public int getNumeroSecao() {
        return numeroSecao;
    }

    public void setNumeroSecao(int numeroSecao) {
        this.numeroSecao = numeroSecao;
    }
}

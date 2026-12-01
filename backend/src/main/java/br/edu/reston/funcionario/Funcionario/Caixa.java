package Colaboradores;

// Especialização de Funcionarios para operadores de frente de caixa
public class Caixa extends Funcionarios {
    private int numeroTerminal;

    public Caixa(String nome, String cpf, double salario, int numeroTerminal) {
        super(nome, cpf, salario);
        this.numeroTerminal = numeroTerminal;
    }

    public int getNumeroTerminal() {
        return numeroTerminal;
    }

    public void setNumeroTerminal(int numeroTerminal) {
        this.numeroTerminal = numeroTerminal;
    }
}

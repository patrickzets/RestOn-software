package Colaboradores;

public class Manobrista extends Funcionarios {
    private String cnh;

    public Manobrista(String nome, String cpf, double salario, String cnh) {
        super(nome, cpf, salario);
        this.cnh = cnh;
    }

    public String getCnh() {
        return cnh;
    }

    public void setCnh(String cnh) {
        this.cnh = cnh;
    }
}
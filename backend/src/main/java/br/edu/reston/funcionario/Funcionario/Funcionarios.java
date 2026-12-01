package Colaboradores;

// Classe base com os dados comuns e o comportamento padrão compartilhado entre todos os cargos
public class Funcionarios {
    private String nome;
    private String cpf;
    private double salario;

    public Funcionarios(String nome, String cpf, double salario) {
        this.nome = nome;
        this.cpf = cpf;
        this.salario = salario;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public double getSalario() {
        return salario;
    }

    public void setSalario(double salario) {
        this.salario = salario;
    }

    // Comportamento padrão herdado ou sobrescrito pelas subclasses de cada cargo
    public void trabalhar() {
        System.out.println(nome + " está trabalhando.");
    }
}

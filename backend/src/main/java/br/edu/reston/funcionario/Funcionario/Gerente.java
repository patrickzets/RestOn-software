package Colaboradores;

// Especialização de Funcionarios para gestão operacional e controle de bônus anual
public class Gerente extends Funcionarios {
    private double bonusAnual;

    public Gerente(String nome, String cpf, double salario, double bonusAnual) {
        super(nome, cpf, salario);
        this.bonusAnual = bonusAnual;
    }

    public double getBonusAnual() {
        return bonusAnual;
    }

    public void setBonusAnual(double bonusAnual) {
        this.bonusAnual = bonusAnual;
    }
}

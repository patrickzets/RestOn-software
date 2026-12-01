package Colaboradores;

// Especialização de Funcionarios para equipe de limpeza e conservação por turno
public class Limpeza extends Funcionarios {
    private String turno;

    public Limpeza(String nome, String cpf, double salario, String turno) {
        super(nome, cpf, salario);
        this.turno = turno;
    }

    public String getTurno() {
        return turno;
    }

    public void setTurno(String turno) {
        this.turno = turno;
    }
}

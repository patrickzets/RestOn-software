package Colaboradores;

public class Barman extends Funcionarios {
    private String especialidadeDrink;

    public Barman(String nome, String cpf, double salario, String especialidadeDrink) {
        super(nome, cpf, salario);
        this.especialidadeDrink = especialidadeDrink;
    }

    public String getEspecialidadeDrink() {
        return especialidadeDrink;
    }

    public void setEspecialidadeDrink(String especialidadeDrink) {
        this.especialidadeDrink = especialidadeDrink;
    }
}
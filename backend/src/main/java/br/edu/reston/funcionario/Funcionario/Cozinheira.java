package Colaboradores;

// Especialização de Funcionarios para profissionais da cozinha e preparo de pratos
public class Cozinheira extends Funcionarios {
    private String especialidadeCulinaria;

    public Cozinheira(String nome, String cpf, double salario, String especialidadeCulinaria) {
        super(nome, cpf, salario);
        this.especialidadeCulinaria = especialidadeCulinaria;
    }

    public String getEspecialidadeCulinaria() {
        return especialidadeCulinaria;
    }

    public void setEspecialidadeCulinaria(String especialidadeCulinaria) {
        this.especialidadeCulinaria = especialidadeCulinaria;
    }
}

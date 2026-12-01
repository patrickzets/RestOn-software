package Colaboradores;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

// Gerencia o cadastro e a listagem em memória dos colaboradores via console
public class Cadastracolaborador {
    private List<Funcionarios> listaFuncionarios;

    public Cadastracolaborador() {
        this.listaFuncionarios = new ArrayList<>();
    }

    public void adicionarFuncionario(Funcionarios funcionario) {
        listaFuncionarios.add(funcionario);
        System.out.println("\nFuncionário(a) " + funcionario.getNome() + " cadastrado(a) com sucesso!");
    }

    // Exibe os dados básicos e identifica o cargo pelo nome da subclasse instanciada
    public void listarFuncionarios() {
        if (listaFuncionarios.isEmpty()) {
            System.out.println("\nNenhum funcionário cadastrado.");
            return;
        }

        System.out.println("\n=== LISTA DE COLABORADORES ===");
        for (Funcionarios f : listaFuncionarios) {
            System.out.println("Nome: " + f.getNome() +
                    " | CPF: " + f.getCpf() +
                    " | Salário: R$" + f.getSalario() +
                    " | Cargo: " + f.getClass().getSimpleName());
        }
    }

    public static void main(String[] args) {
        Cadastracolaborador sistema = new Cadastracolaborador();
        Scanner scanner = new Scanner(System.in);
        int opcao;

        do {
            System.out.println("\n--- SISTEMA DE CADASTRO DE COLABORADORES ---");
            System.out.println("1. Cadastrar Novo Funcionário");
            System.out.println("2. Listar Funcionários");
            System.out.println("0. Sair");
            System.out.print("Escolha uma opção: ");

            opcao = scanner.nextInt();
            // Consome a quebra de linha residual antes da próxima leitura textual
            scanner.nextLine();

            switch (opcao) {
                case 1:
                    System.out.println("\n--- ESCOLHA A ÁREA / CARGO ---");
                    System.out.println("1. Administrativo");
                    System.out.println("2. Barman");
                    System.out.println("3. Caixa");
                    System.out.println("4. Cozinheira");
                    System.out.println("5. Garçom");
                    System.out.println("6. Gerente");
                    System.out.println("7. Limpeza");
                    System.out.println("8. Manobrista");
                    System.out.print("Digite o número correspondente ao cargo: ");
                    int cargoOpcao = scanner.nextInt();
                    scanner.nextLine();

                    System.out.print("Digite o Nome: ");
                    String nome = scanner.nextLine();

                    System.out.print("Digite o CPF: ");
                    String cpf = scanner.nextLine();

                    System.out.print("Digite o Salário: R$");
                    double salario = scanner.nextDouble();
                    scanner.nextLine();

                    // Instancia a subclasse correspondente com seu atributo específico
                    switch (cargoOpcao) {
                        case 1:
                            System.out.print("Digite o Setor: ");
                            String setor = scanner.nextLine();
                            sistema.adicionarFuncionario(new Administrativo(nome, cpf, salario, setor));
                            break;
                        case 2:
                            System.out.print("Digite a Especialidade de Drink: ");
                            String drink = scanner.nextLine();
                            sistema.adicionarFuncionario(new Barman(nome, cpf, salario, drink));
                            break;
                        case 3:
                            System.out.print("Digite o Número do Terminal: ");
                            int terminal = scanner.nextInt();
                            scanner.nextLine();
                            sistema.adicionarFuncionario(new Caixa(nome, cpf, salario, terminal));
                            break;
                        case 4:
                            System.out.print("Digite a Especialidade Culinária: ");
                            String culinaria = scanner.nextLine();
                            sistema.adicionarFuncionario(new Cozinheira(nome, cpf, salario, culinaria));
                            break;
                        case 5:
                            System.out.print("Digite o Número da Seção: ");
                            int secao = scanner.nextInt();
                            scanner.nextLine();
                            sistema.adicionarFuncionario(new Garcom(nome, cpf, salario, secao));
                            break;
                        case 6:
                            System.out.print("Digite o Bônus Anual: R$");
                            double bonus = scanner.nextDouble();
                            scanner.nextLine();
                            sistema.adicionarFuncionario(new Gerente(nome, cpf, salario, bonus));
                            break;
                        case 7:
                            System.out.print("Digite o Turno de Limpeza: ");
                            String turno = scanner.nextLine();
                            sistema.adicionarFuncionario(new Limpeza(nome, cpf, salario, turno));
                            break;
                        case 8:
                            System.out.print("Digite a CNH: ");
                            String cnh = scanner.nextLine();
                            sistema.adicionarFuncionario(new Manobrista(nome, cpf, salario, cnh));
                            break;
                        default:
                            System.out.println("Opção de cargo inválida! Cadastro cancelado.");
                            break;
                    }
                    break;

                case 2:
                    sistema.listarFuncionarios();
                    break;

                case 0:
                    System.out.println("Saindo do sistema...");
                    break;

                default:
                    System.out.println("Opção inválida! Tente novamente.");
                    break;
            }
        } while (opcao != 0);

        scanner.close();
    }
}

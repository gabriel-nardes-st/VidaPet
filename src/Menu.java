
import Enums.Especie;
import Exceptions.RegraDeNegocioException;
import model.Animal;
import model.Consulta;
import model.Veterinario;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;
import java.util.function.Function;

public class Menu {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final ClinicaVeterinaria clinica;
    private final Scanner in = new Scanner(System.in);

    public Menu(ClinicaVeterinaria clinica) {
        if (clinica == null) {
            throw new IllegalArgumentException("A clínica é obrigatória.");
        }
        this.clinica = clinica;
    }

    public void exibirMenu() {
        int opcao;
        do {
            System.out.println();
            System.out.println("===== CLÍNICA VETERINÁRIA VIDAPET =====");
            System.out.println("--- Recepção ---");
            System.out.println("1 - Cadastrar animal");
            System.out.println("2 - Cadastrar veterinário");
            System.out.println("3 - Consultar animais cadastrados");
            System.out.println("4 - Consultar veterinários cadastrados");
            System.out.println("5 - Agendar consulta");
            System.out.println("6 - Cancelar consulta");
            System.out.println("--- Veterinário ---");
            System.out.println("7 - Consultar agenda diária");
            System.out.println("8 - Registrar consulta como realizada");
            System.out.println("0 - Sair");

            System.out.print("Escolha uma opção (0 a 8): ");
            opcao = in.nextInt();
            in.nextLine();

            switch (opcao) {
                case 1 -> iniciarCadastroAnimal();
                case 2 -> iniciarCadastroVeterinario();
                case 3 -> iniciarConsultaAnimais();
                case 4 -> iniciarConsultaVeterinarios();
                case 5 -> iniciarAgendamento();
                case 6 -> iniciarCancelamento();
                case 7 -> iniciarConsultaAgenda();
                case 8 -> iniciarRegistroConsulta();
                case 0 -> System.out.println("Encerrando o sistema.");
                default -> System.out.println("Opção inválida.");
            }
        } while (opcao != 0);
    }

    private void iniciarAgendamento() {
        System.out.println("\n=== Agendar consulta ===");

        Animal animal = escolher("Animais", clinica.consultarAnimais(), a -> "nome: %s | espécie: %s | idade: %d | nomeTutor: %s | telefoneTutor: %s\n".formatted(a.getNome(), a.getEspecie() == Especie.CAO ? "cão": "gato", a.getIdade(), a.getNomeTutor(), a.getTelefoneTutor()));
        if (animal == null) {
            return;
        }

        Veterinario veterinario = escolher("Veterinários", clinica.consultarVeterinarios(), v -> " nome: " + v.getNome() + " | CRMV: " + v.getCRMV());
        if (veterinario == null) {
            return;
        }

        LocalDate data;
        while (true) {
            System.out.print("Data da consulta (dd/MM/aaaa): ");
            try {
                data = LocalDate.parse(in.nextLine().trim(), FORMATO_DATA);
                break;
            } catch (DateTimeParseException e) {
                System.out.println("[Erro]: Data inválida. Use o formato dd/MM/aaaa.");
            }
        }

        List<LocalTime> horarios = clinica.listarHorariosDisponiveis(veterinario, data);
        if (horarios.isEmpty()) {
            System.out.println("Não há horários disponíveis para esse veterinário nessa data.");
            return;
        }

        LocalTime horario = escolher("Horários disponíveis", horarios, LocalTime::toString);
        if (horario == null) {
            return;
        }

        try {
            Consulta consulta = new Consulta(animal, veterinario, data, horario);
            clinica.agendarConsulta(consulta);
            System.out.println("Consulta agendada com sucesso.");
        } catch (RegraDeNegocioException e) {
            System.out.println("[Erro]: " + e.getMessage());
        }
    }

    private void iniciarCancelamento() {
        System.out.println("\n=== Cancelar consulta ===");

        Consulta consulta = escolher("Consultas", clinica.consultarConsultas(), this::descreverConsulta);

        if (consulta == null) {
            return;
        }

        System.out.println("\nConsulta selecionada: " + descreverConsulta(consulta));
        System.out.println("Confirmar o cancelamento?");
        System.out.println("1 - Sim");
        System.out.println("2 - Nao");
        System.out.print("Escolher (1 ou 2): ");
        if (!(in.nextInt() == 1)) {
            System.out.println("Operação abortada.");
            return;
        }

        in.nextLine();

        try {
            consulta.cancelar();
            System.out.println("Consulta cancelada com sucesso.");
        } catch (RegraDeNegocioException e) {
            System.out.println("[Erro]: " + e.getMessage());
        }
    }

    private void iniciarConsultaAgenda() {
        System.out.println("\n=== Agenda diária ===");

        Veterinario veterinario = escolher("Veterinários", clinica.consultarVeterinarios(), v -> "nome: " + v.getNome() + " | CRMV: " + v.getCRMV());
        if (veterinario == null) {
            return;
        }

        List<Consulta> agenda = clinica.consultarAgendaDiaria(veterinario);
        if (agenda.isEmpty()) {
            System.out.println("Não há atendimentos previstos para hoje.");
            return;
        }

        System.out.println("\nAtendimentos de hoje - " + veterinario.getNome() + ":");
        for (Consulta c : agenda) {
            System.out.println(" - " + descreverConsulta(c));
        }
    }

    private void iniciarRegistroConsulta() {
        System.out.println("\n=== Registrar consulta como realizada ===");

        Veterinario veterinario = escolher("Veterinários", clinica.consultarVeterinarios(),  v -> "nome: " + v.getNome() + " | CRMV: " + v.getCRMV());
        if (veterinario == null) {
            return;
        }

        Consulta consulta = escolher("Agenda de hoje", clinica.consultarAgendaDiaria(veterinario), this::descreverConsulta);
        if (consulta == null) {
            return;
        }

        System.out.printf("\nConsulta selecionada: %s", descreverConsulta(consulta));
        System.out.print("Observações do atendimento: ");
        String observacoes = in.nextLine().trim();

        try {
            consulta.marcarComoRealizada(veterinario, observacoes);
            System.out.println("Consulta registrada como realizada.");
        } catch (RegraDeNegocioException e) {
            System.out.println("[Erro]: " + e.getMessage());
        }
    }

    private void iniciarCadastroAnimal() {
        System.out.println("\n=== Cadastrar animal ===");

        System.out.print("Digite o nome do animal: ");
        String nome = in.nextLine().trim();
        Especie especie;

        while (true) {
            System.out.println("Espécie: 1 - CÃO | 2 - GATO");

            System.out.print("Escolha uma opção (1 ou 2): ");
            int opcao = in.nextInt();
            in.nextLine();

            if (opcao == 1) {
                especie =  Especie.CAO;
                break;
            }

            if (opcao == 2) {
                especie = Especie.GATO;
                break;
            }

            System.out.println("Opção inválida.");
        }

        int idade;

        try {
            System.out.print("Digite a idade do animal: ");
            idade = in.nextInt();
            in.nextLine();
        } catch (InputMismatchException e) {
            System.out.println("[Erro]: Idade inválida");
            return;
        }

        System.out.print("Digite o nome do tutor: ");
        String nomeTutor = in.nextLine().trim();
        System.out.print("Digite o telefone do tutor: ");
        String telefoneTutor = in.nextLine().trim();

        try {
            Animal animal = new Animal(nome, especie, idade, nomeTutor, telefoneTutor);
            clinica.cadastrarAnimal(animal);
            System.out.println("Animal cadastrado com sucesso");
        } catch (RegraDeNegocioException | IllegalArgumentException e) {
            System.out.println("[Erro]: " + e.getMessage());
        }
    }

    private void iniciarCadastroVeterinario() {
        System.out.println("\n=== Cadastrar veterinário ===");

        System.out.print("Digite o nome do veterinário: ");
        String nome = in.nextLine().trim() ;
        System.out.print("Digite o crmv do veterinário: ");
        String crmv = in.nextLine().trim() ;

        try {
            Veterinario veterinario = new Veterinario(nome, crmv);
            clinica.cadastrarVeterinario(veterinario);
            System.out.println("veterinário cadastrado com sucesso.");
        } catch (RegraDeNegocioException | IllegalArgumentException e) {
            System.out.println("[Erro]: " + e.getMessage());
        }
    }

    private void iniciarConsultaAnimais() {
        System.out.println("\n=== Animais cadastrados ===");

        List<Animal> animais = clinica.consultarAnimais();

        if (animais.isEmpty()) {
            System.out.println("Não há registros disponíveis.");
            return;
        }

        for (Animal a : animais) {
            System.out.printf(" - nome: %s | espécie: %s | idade: %d | nomeTutor: %s | telefoneTutor: %s\n",
                    a.getNome(), a.getEspecie() == Especie.CAO ? "cão": "gato", a.getIdade(), a.getNomeTutor(), a.getTelefoneTutor());
        }
    }

    private void iniciarConsultaVeterinarios() {
        System.out.println("\n=== Veterinários cadastrados ===");

        List<Veterinario> veterinarios = clinica.consultarVeterinarios();

        if (veterinarios.isEmpty()) {
            System.out.println("Não há registros disponíveis.");
            return;
        }

        for (Veterinario v : veterinarios) {
            System.out.printf(" -  nome: %s | CRMV: %s\n", v.getNome(), v.getCRMV());
        }
    }

    private <T> T escolher(String titulo, List<T> itens, Function<T, String> descricao) {
        if (itens.isEmpty()) {
            System.out.println("Não há registros disponíveis em: " + titulo + ".");
            return null;
        }

        System.out.println("\n" + titulo + ":");
        for (int i = 0; i < itens.size(); i++) {
            System.out.println((i + 1) + " - " + descricao.apply(itens.get(i)));
        }

        System.out.println("0 - Cancelar");

        while (true) {
            System.out.print("Escolha: ");
            int numero = in.nextInt();
            in.nextLine();

            if (numero == 0) {
                return null;
            }

            if (numero >= 1 && numero <= itens.size()) {
                return itens.get(numero - 1);
            }

            System.out.println("Número fora da lista.");
        }
    }

    private String descreverConsulta(Consulta c) {
        String texto = c.getData().format(FORMATO_DATA) + " " + c.getHorario()
                + " | " + c.getAnimal().getNome()
                + " | " + c.getVeterinario().getNome()
                + " | " + c.getSituacao();

        if (c.getObservacoes() != null && !c.getObservacoes().isBlank()) {
            texto += " | obs: " + c.getObservacoes();
        }

        return texto;
    }
}

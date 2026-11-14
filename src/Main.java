
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {

        System.out.println("Simulação de Agendamento VidaPet");
        Scanner in = new Scanner(System.in);

        System.out.print("Digite o nome do animal: ");
        String nomeAnimal = in.nextLine();

        System.out.print("Digite a espécie (cão ou gato): ");
        String especieAnimal = in.nextLine().toLowerCase();

        switch (especieAnimal) {
            case "cão":
            case "cao":
                especieAnimal = "Cão";
                break;
            case "gato":
                especieAnimal = "Gato";
                break;
            default:
                System.out.println("Espécie inválida!");
                return;
        }

        System.out.print("Qual vai ser o dia da consulta (dd/MM/yyyy)? ");
        String diaDaConsulta = in.nextLine();

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("dd/MM/yyyy");

        LocalDate data = LocalDate.parse(diaDaConsulta, formatter);

        System.out.print("Qual vai ser a hora da consulta (HH:mm)? ");
        String horaDaConsulta = in.nextLine();

        LocalTime hora = LocalTime.parse(horaDaConsulta);

        if (data.isBefore(LocalDate.now())) {
            System.out.println("Não é possível agendar em datas passadas!");
            return;
        }

        if (data.getDayOfWeek().getValue() > 5) {
            System.out.println("A clínica não funciona aos finais de semana!");
            return;
        }

        if (hora.isBefore(LocalTime.of(8, 0))
                || hora.isAfter(LocalTime.of(17, 30))) {
            System.out.println("Horário indisponível!");
            return;
        }

        System.out.println("\n=== RESUMO DO AGENDAMENTO ===");
        System.out.println("Animal: " + nomeAnimal);
        System.out.println("Espécie: " + especieAnimal);
        System.out.println("Data: " + data.format(formatter));
        System.out.println("Horário: " + hora);

        System.out.println("Agendamento permitido!");

        in.close();
    }
}

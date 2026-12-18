import Enums.SituacaoConsulta;
import Exceptions.AgendamentoInvalidoException;
import Exceptions.OperacaoInvalidaException;
import model.Animal;
import model.Consulta;
import model.Veterinario;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ClinicaVeterinaria {
    private final List<Animal> animais = new ArrayList<>();
    private final List<Veterinario> veterinarios = new ArrayList<>();
    private final List<Consulta> consultas = new ArrayList<>();
    private static final LocalTime ABERTURA = LocalTime.of(8, 0);
    private static final LocalTime ULTIMO_HORARIO = LocalTime.of(17, 30);
    private static final int DURACAO_MINUTOS = 30;

    public void cadastrarAnimal(Animal animal) throws OperacaoInvalidaException {
        if (animal == null) {
            throw new IllegalArgumentException("Animal é obrigatório");
        }

        if (animais.contains(animal)) {
            throw new OperacaoInvalidaException("Este animal já existe");
        }

        animais.add(animal);
    }

    public List<Animal> consultarAnimais() {
        return animais;
    }

    public void cadastrarVeterinario(Veterinario veterinario) throws OperacaoInvalidaException {
        if (veterinario == null) {
            throw new IllegalArgumentException("Veterinário é obrigatório");
        }

        if (veterinarios.contains(veterinario)) {
            throw new OperacaoInvalidaException("Este veterinário já existe");
        }

        veterinarios.add(veterinario);
    }


    public List<Veterinario> consultarVeterinarios() {
        return veterinarios;
    }

    public void agendarConsulta(Consulta consultaNova) throws AgendamentoInvalidoException {
        if (consultaNova == null) {
            throw new IllegalArgumentException("Consulta ausente.");
        }

        LocalDate data = consultaNova.getData();
        LocalTime horario = consultaNova.getHorario();

        DayOfWeek dia = data.getDayOfWeek();
        if (dia == DayOfWeek.SATURDAY || dia == DayOfWeek.SUNDAY) {
            throw new AgendamentoInvalidoException("Consultas só de segunda a sexta.");
        }
        if (horario.isBefore(LocalTime.of(8, 0)) || horario.isAfter(LocalTime.of(17, 30))) {
            throw new AgendamentoInvalidoException("Horário fora do expediente (8h às 17h30).");
        }
        if (LocalDateTime.of(data, horario).isBefore(LocalDateTime.now())) {
            throw new AgendamentoInvalidoException("Data e hora já passaram.");
        }
        if (temConflito(consultaNova.getVeterinario(), data, horario)) {
            throw new AgendamentoInvalidoException("Veterinário já tem consulta nesse horário.");
        }

        consultas.add(consultaNova);
    }

    private boolean temConflito(Veterinario veterinario, LocalDate data, LocalTime horario) {
        return consultas.stream().anyMatch(c ->
                c.getVeterinario().equals(veterinario)
                        && c.getData().equals(data)
                        && c.getSituacao() == SituacaoConsulta.AGENDADA
                        && horario.isBefore(c.getHorario().plusMinutes(DURACAO_MINUTOS))
                        && c.getHorario().isBefore(horario.plusMinutes(DURACAO_MINUTOS)));
    }

    public List<Consulta> consultarAgendaDiaria(Veterinario veterinario) {
        if (veterinario == null) {
            throw new IllegalArgumentException("Veterinário está faltando");
        }
        return consultas.stream().filter(c -> c.getVeterinario().equals(veterinario) && c.getData().equals(LocalDate.now()))
                .sorted(Comparator.comparing(Consulta::getHorario))
                .toList();
    }

    public List<LocalTime> listarHorariosDisponiveis(Veterinario veterinario, LocalDate data) {
        if (veterinario == null || data == null) {
            throw new IllegalArgumentException("Veterinário e data são obrigatórios.");
        }

        List<LocalTime> livres = new ArrayList<>();

        DayOfWeek dia = data.getDayOfWeek();
        if (dia == DayOfWeek.SATURDAY || dia == DayOfWeek.SUNDAY) {
            return livres;
        }

        for (LocalTime h = ABERTURA; !h.isAfter(ULTIMO_HORARIO); h = h.plusMinutes(DURACAO_MINUTOS)) {
            boolean jaPassou = LocalDateTime.of(data, h).isBefore(LocalDateTime.now());
            if (!jaPassou && !temConflito(veterinario, data, h)) {
                livres.add(h);
            }
        }
        return livres;
    }

    public List<Consulta> consultarConsultas(){
        return consultas;
    }
}

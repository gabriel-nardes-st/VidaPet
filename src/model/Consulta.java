package model;

import Enums.SituacaoConsulta;
import Exceptions.OperacaoInvalidaException;

import java.time.LocalDate;
import java.time.LocalTime;

public class Consulta  {
    private final Animal animal;
    private final Veterinario veterinario;
    private LocalDate data;
    private LocalTime horario;
    private SituacaoConsulta situacao;
    private String observacoes;

    public Consulta(Animal animal, Veterinario veterinario, LocalDate data, LocalTime horario) {
        this.animal = animal;
        this.veterinario = veterinario;
        this.data = data;
        this.horario = horario;
        this.situacao = SituacaoConsulta.AGENDADA;
        this.observacoes = "";
    }

    public void marcarComoRealizada(Veterinario veterinario, String observacoes) throws OperacaoInvalidaException {
        if (veterinario == null) {
            throw new IllegalArgumentException("Veterinário não pode ser nulo");
        }
        if (!this.veterinario.equals(veterinario)){
            throw new OperacaoInvalidaException("Veterinário diferente do responsável");
        }

        if(situacao != SituacaoConsulta.AGENDADA){
            throw new OperacaoInvalidaException("model.Consulta não está agendada. Estado: " + situacao);
        }
        this.situacao = SituacaoConsulta.REALIZADA;
        this.observacoes = observacoes;
    }

    public void cancelar() throws OperacaoInvalidaException {
        if (situacao != SituacaoConsulta.AGENDADA){
            throw new OperacaoInvalidaException("model.Consulta precisa está agendada");
        }
        this.situacao = SituacaoConsulta.CANCELADA;
    }

    public Animal getAnimal() {
        return animal;
    }

    public Veterinario getVeterinario() {
        return veterinario;
    }

    public LocalDate getData() {
        return data;
    }

    public LocalTime getHorario() {
        return horario;
    }

    public SituacaoConsulta getSituacao() {
        return situacao;
    }

    public String getObservacoes() {
        return observacoes;
    }
}

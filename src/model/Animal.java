package model;

import Enums.Especie;

import java.util.Objects;

public class Animal {
    private final String nome;
    private final Especie especie;
    private int idade;
    private String nomeTutor;
    private String telefoneTutor;

    public Animal(String nome, Especie especie, int idade, String nomeTutor, String telefoneTutor) {
        if (idade <= 0 ){
            throw new IllegalArgumentException("Idade precisa ser maior que 0");
        }
        if (nome.isBlank() || nomeTutor.isBlank() || telefoneTutor.isBlank()){
            throw new IllegalArgumentException("Campos não podem estar vazios");
        }
        this.nome = nome;
        this.especie = especie;
        this.idade = idade;
        this.nomeTutor = nomeTutor;
        this.telefoneTutor = telefoneTutor;
    }

    public String getNome() {
        return nome;
    }
    public Especie getEspecie() {
        return especie;
    }
    public int getIdade() {
        return idade;
    }
    public String getNomeTutor() {
        return nomeTutor;
    }

    public String getTelefoneTutor() {
        return telefoneTutor;
    }

    public void setIdade(int idade) {
        if (idade <= this.idade){
            throw new IllegalArgumentException("Idade precisa ser maior que atual");
        }
        this.idade = idade;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Animal outro)) return false;
        return nome.equalsIgnoreCase(outro.nome) && nomeTutor.equalsIgnoreCase(outro.nomeTutor);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nome.toLowerCase(), nomeTutor.toLowerCase());
    }
}

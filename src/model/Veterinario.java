package model;

public class Veterinario {
    private final String nome;
    private final String crmv;

    public  Veterinario(String nome, String crmv) {
        if (nome == null || crmv == null || nome.isBlank() || crmv.isBlank() ) {
            throw new IllegalArgumentException("Nome não pode ser nulo ou estar em branco.");
        }
        this.nome = nome;
        this.crmv = crmv;
    }

    public String getCRMV() {
        return crmv;
    }

    public String getNome() {
        return nome;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Veterinario outro)) return false;
        return crmv.equalsIgnoreCase(outro.crmv);
    }

    @Override
    public int hashCode() {
        return crmv.toLowerCase().hashCode();
    }
}

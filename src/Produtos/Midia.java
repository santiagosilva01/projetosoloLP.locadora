package Produtos;

import java.util.Objects;

public abstract class Midia {
    private int id;
    private String nome;
    private Double valorBase;
    private boolean alugado;

    // Construtor 1 (completo)
    public Midia(int id, String nome, Double valorBase, boolean alugado) {
        this.id = id;
        this.nome = nome;
        this.valorBase = valorBase;
        this.alugado = alugado;
    }

    // Construtor 2 (novo): toda mídia nova começa disponível
    public Midia(int id, String nome, Double valorBase) {
        this(id, nome, valorBase, false);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public Double getValorBase() { return valorBase; }
    public void setValorBase(Double valorBase) { this.valorBase = valorBase; }

    public boolean isAlugado() { return alugado; }
    public void setAlugado(boolean alugado) { this.alugado = alugado; }

    public abstract String getDescricao();

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{id=" + id + ", nome=" + nome
                + ", valorBase=" + valorBase + ", alugado=" + alugado + "}";
    }

    // Duas mídias são iguais se forem do mesmo tipo e tiverem o mesmo id
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Midia outra = (Midia) o;
        return id == outra.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), id);
    }
}

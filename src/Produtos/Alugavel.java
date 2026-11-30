package Produtos;

public interface Alugavel {
    String getNome();
    String getDescricao();
    Double getValorBase();

    void alugar();
    void devolver();
}

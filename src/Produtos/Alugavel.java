package Produtos;

public interface Alugavel {
    void alugar();
    void devolver();
    boolean isAlugado();
    int getId();
    String getNome();
    String getDescricao();
    Double getValorBase();
}
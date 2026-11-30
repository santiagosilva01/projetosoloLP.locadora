package Produtos;

public interface Compravel {
    void comprar();
    void reembolso();
    boolean isVendido();
    int getId();
    String getNome();
    String getDescricao();
    Double getValorBase();
}
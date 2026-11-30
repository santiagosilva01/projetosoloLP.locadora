package Produtos;

public interface Compravel {
    String getNome();
    String getDescricao();
    Double getValorBase();

    void comprar();
    void reembolso();
    boolean isVendido();
}

package Produtos;

public class Jogo extends Midia implements Compravel {
    private String empresa;
    private boolean vendido;

    public String getEmpresa() {
        return empresa;
    }

    public void setEmpresa(String empresa) {
        this.empresa = empresa;
    }

    public Jogo(int id, String nome, Double valorBase, boolean vendido, String empresa) {
        super(id, nome, valorBase, false);
        this.empresa = empresa;
        this.vendido = vendido;
    }

    @Override
    public void comprar() {
        this.vendido = true;
    }

    @Override
    public void reembolso() {
        this.vendido = false;
    }

    @Override
    public boolean isVendido() {
        return vendido;
    }

    @Override
    public String getDescricao() {
        return "da empresa " + empresa;
    }
}

package Produtos;

public class Musica extends Midia implements Compravel{
    private String autor;
    private boolean vendido;

    public Musica(int id, String nome, Double valorBase, boolean vendido, String autor) {
        super(id, nome, valorBase, false);
        this.autor = autor;
        this.vendido = vendido;
    }
    @Override
    public void comprar(){
        this.vendido = true;
    }
    @Override
    public void reembolso(){
        this.vendido = false;
    }
    @Override
    public boolean isVendido() {
        return vendido;
    }

    public String getAutor() {
        return autor;
    }
    @Override
    public String getDescricao() {
        return "do autor " + autor;
    }

}

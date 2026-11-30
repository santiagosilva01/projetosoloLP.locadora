package Produtos;

public class FilmeESerie extends Midia implements Alugavel {
    private String diretor;

    public FilmeESerie(int id, String nome, Double valorBase, boolean alugado, String diretor) {
        super(id, nome, valorBase, alugado);
        this.diretor = diretor;
    }

    @Override
    public String getDescricao() {
        return "do diretor " + diretor;
    }

    @Override
    public void alugar() {
        if (isAlugado()) {
            throw new MidiaJaAlugadaException(getNome() + " já está alugada.");
        }
        setAlugado(true);
    }

    @Override
    public void devolver() {
        setAlugado(false);
    }
}

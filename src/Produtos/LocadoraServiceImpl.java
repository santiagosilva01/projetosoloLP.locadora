package Produtos;

import java.util.ArrayList;
import java.util.List;
import Produtos.Alugavel;
import Produtos.Midia;
import Produtos.MidiaJaAlugadaException;

public class LocadoraServiceImpl implements LocadoraService {

    private List<Midia> midias = new ArrayList<>();

    @Override
    public void cadastrarMidia(Midia midia) {
        if (midia == null) {
            throw new IllegalArgumentException("Mídia inválida.");
        }
        if (midias.contains(midia)) { // usa o equals() da Midia
            throw new IllegalArgumentException("Já existe uma mídia com o ID " + midia.getId() + ".");
        }
        midias.add(midia);
    }

    @Override
    public List<Midia> listarMidias() {
        return new ArrayList<>(midias); // cópia: ninguém mexe na lista interna
    }

    @Override
    public Midia buscarPorId(int id) {
        for (Midia m : midias) {
            if (m.getId() == id) {
                return m;
            }
        }
        return null;
    }

    // Valida o aluguel; quem efetiva (cobra e marca como alugada) é o Cliente
    @Override
    public void alugarMidia(Alugavel midia) throws MidiaJaAlugadaException {
        if (midia == null) {
            throw new IllegalArgumentException("Mídia inválida.");
        }
        if (midia.isAlugado()) {
            throw new MidiaJaAlugadaException(midia.getNome() + " já está alugada.");
        }
    }

    @Override
    public void devolverMidia(Alugavel midia) {
        if (midia == null) {
            throw new IllegalArgumentException("Mídia inválida.");
        }
    }

    private void verificarCadastro(Alugavel midia) {
        if (!(midia instanceof Midia) || !midias.contains(midia)) {
            throw new IllegalArgumentException("Mídia não cadastrada na locadora.");
        }
    }
}
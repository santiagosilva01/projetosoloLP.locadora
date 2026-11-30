package Produtos;

import java.util.List;

public interface LocadoraService {
    void cadastrarMidia(Midia midia);
    List<Midia> listarMidias();
    Midia buscarPorId(int id);
    void alugarMidia(Alugavel midia) throws MidiaJaAlugadaException;
    void devolverMidia(Alugavel midia);
}
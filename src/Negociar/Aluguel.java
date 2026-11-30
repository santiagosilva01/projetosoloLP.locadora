package Negociar;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.swing.JOptionPane;

import Produtos.Alugavel;
import Produtos.Compravel;
import Produtos.FilmeESerie;
import Produtos.Jogo;
import Produtos.Midia;
import Produtos.MidiaJaAlugadaException;
import Produtos.Musica;
import Produtos.LocadoraService;
import Produtos.LocadoraServiceImpl;

public class Aluguel {

    public static void main(String[] args) {
        Cliente san = new Cliente(1, "San", 500.0);
        Cliente vector = new Cliente(2, "Vector", 300.0);

        Jogo jogo1 = new Jogo(1, "The Last of Us", 120.0, false, "Naughty Dog");
        FilmeESerie filme1 = new FilmeESerie(2, "Pulp Fiction", 15.0, false, "Tarantino");
        Musica musica1 = new Musica(3, "Billie Jean", 5.0, false, "Michael Jackson");

        // Serviço da locadora (guarda as mídias numa List)
        LocadoraService locadora = new LocadoraServiceImpl();
        locadora.cadastrarMidia(jogo1);
        locadora.cadastrarMidia(filme1);
        locadora.cadastrarMidia(musica1);

        String[] acoes = {
                "Comprar mídia", "Alugar mídia", "Devolver mídia", "Pedir reembolso",
                "Listar mídias alugadas", "Listar compras",
                "Listar acervo", "Buscar mídia por ID", "Sair"
        };

        while (true) {
            String acao = escolherOpcao("Escolha uma ação", "Locadora", acoes);

            if (acao == null || acao.equals("Sair")) {
                JOptionPane.showMessageDialog(null, "Programa encerrado.");
                break;
            }

            switch (acao) {
                case "Comprar mídia":
                    comprarMidia(locadora, san, vector);
                    break;
                case "Alugar mídia":
                    alugarMidia(locadora, san, vector);
                    break;
                case "Devolver mídia":
                    devolverMidia(locadora, san, vector);
                    break;
                case "Pedir reembolso":
                    pedirReembolso(locadora, san, vector);
                    break;
                case "Listar mídias alugadas": {
                    Cliente c = escolherCliente(san, vector);
                    if (c != null) c.listarColecao();
                    break;
                }
                case "Listar compras": {
                    Cliente c = escolherCliente(san, vector);
                    if (c != null) c.listarCompras();
                    break;
                }
                case "Listar acervo":
                    listarAcervo(locadora);
                    break;
                case "Buscar mídia por ID":
                    buscarPorId(locadora);
                    break;
                default:
                    JOptionPane.showMessageDialog(null, "Ação inválida.");
            }
        }
    }

    // ---------- Ações ----------

    private static void comprarMidia(LocadoraService locadora, Cliente san, Cliente vector) {
        Cliente c = escolherCliente(san, vector);
        if (c == null) return;
        Midia m = escolherMidia(locadora, "Escolha a mídia para comprar", "Compra", false);
        if (m == null) return;
        c.comprarMidia((Compravel) m);
    }

    private static void alugarMidia(LocadoraService locadora, Cliente san, Cliente vector) {
        Cliente c = escolherCliente(san, vector);
        if (c == null) return;
        Midia m = escolherMidia(locadora, "Escolha a mídia para alugar", "Aluguel", true);
        if (m == null) return;
        try {
            locadora.alugarMidia((Alugavel) m);   // 1) serviço valida
            c.AlugarMidia((Alugavel) m);          // 2) cliente efetiva
        } catch (MidiaJaAlugadaException e) {
            JOptionPane.showMessageDialog(null, "ERRO NO ALUGUEL\n\n" + e.getMessage());
        }
    }

    private static void devolverMidia(LocadoraService locadora, Cliente san, Cliente vector) {
        Cliente c = escolherCliente(san, vector);
        if (c == null) return;
        Midia m = escolherMidia(locadora, "Escolha a mídia para devolver", "Devolução", true);
        if (m == null) return;
        locadora.devolverMidia((Alugavel) m);
        c.devolverMidia((Alugavel) m);
    }

    private static void pedirReembolso(LocadoraService locadora, Cliente san, Cliente vector) {
        Cliente c = escolherCliente(san, vector);
        if (c == null) return;
        Midia m = escolherMidia(locadora, "Escolha a mídia para reembolsar", "Reembolso", false);
        if (m == null) return;
        c.reembolsoMidia((Compravel) m);
    }

    private static void listarAcervo(LocadoraService locadora) {
        StringBuilder sb = new StringBuilder("ACERVO DA LOCADORA\n\n");
        List<Midia> acervo = locadora.listarMidias();
        if (acervo.isEmpty()) {
            sb.append("Nenhuma mídia cadastrada.");
        }
        for (Midia m : acervo) {
            sb.append("- ").append(rotulo(m));
            if (m.isAlugado()) sb.append(" (alugada)");
            sb.append("\n");
        }
        JOptionPane.showMessageDialog(null, sb.toString());
    }

    private static void buscarPorId(LocadoraService locadora) {
        String texto = JOptionPane.showInputDialog(null, "Digite o ID da mídia:");
        if (texto == null) return;
        try {
            Midia m = locadora.buscarPorId(Integer.parseInt(texto.trim()));
            if (m == null) {
                JOptionPane.showMessageDialog(null, "Nenhuma mídia encontrada com esse ID.");
            } else {
                JOptionPane.showMessageDialog(null, m.toString() + "\n" + m.getDescricao());
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "ID inválido. Digite apenas números.");
        }
    }

    // ---------- Auxiliares de escolha ----------

    private static Cliente escolherCliente(Cliente a, Cliente b) {
        String[] nomes = {a.getNome(), b.getNome()};
        String escolha = escolherOpcao("Escolha o cliente", "Cliente", nomes);
        if (escolha == null) return null;
        return escolha.equals(a.getNome()) ? a : b;
    }

    // Mostra só as mídias que servem para a ação (alugáveis ou comprávieis), vindas do serviço
    private static Midia escolherMidia(LocadoraService locadora, String mensagem,
                                       String titulo, boolean alugaveis) {
        List<Midia> candidatas = new ArrayList<>();
        for (Midia m : locadora.listarMidias()) {
            if (alugaveis ? (m instanceof Alugavel) : (m instanceof Compravel)) {
                candidatas.add(m);
            }
        }
        if (candidatas.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Nenhuma mídia disponível para esta ação.");
            return null;
        }
        String[] opcoes = new String[candidatas.size()];
        for (int i = 0; i < opcoes.length; i++) {
            opcoes[i] = rotulo(candidatas.get(i));
        }
        String escolha = escolherOpcao(mensagem, titulo, opcoes);
        if (escolha == null) return null;
        return candidatas.get(Arrays.asList(opcoes).indexOf(escolha));
    }

    private static String rotulo(Midia m) {
        String tipo = (m instanceof Jogo) ? "Jogo"
                : (m instanceof Musica) ? "Música"
                  : "Filme/Série";
        return "[" + m.getId() + "] " + tipo + ": " + m.getNome();
    }

    private static String escolherOpcao(String mensagem, String titulo, String[] opcoes) {
        return (String) JOptionPane.showInputDialog(
                null, mensagem, titulo, JOptionPane.QUESTION_MESSAGE, null, opcoes, opcoes[0]);
    }
}
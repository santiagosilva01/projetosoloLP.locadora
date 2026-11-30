package Negociar;

import java.util.ArrayList;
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
        Cliente cliente1 = new Cliente(1, "Ana", 300.0);
        Cliente cliente2 = new Cliente(2, "Carlos", 200.0);

        List<Cliente> clientes = new ArrayList<>();
        clientes.add(cliente1);
        clientes.add(cliente2);

        Jogo jogo1 = new Jogo(1, "The Last of Us", 150.0, false, "Naughty Dog");
        FilmeESerie filme1 = new FilmeESerie(2, "Pulp Fiction", 25.0, false, "Quentin Tarantino");
        Musica musica1 = new Musica(3, "Bohemian Rhapsody", 15.0, false, "Queen");

        LocadoraService locadora = new LocadoraServiceImpl();
        locadora.cadastrarMidia(jogo1);
        locadora.cadastrarMidia(filme1);
        locadora.cadastrarMidia(musica1);

        List<Alugavel> alugaveis = new ArrayList<>();
        alugaveis.add(filme1);

        List<Compravel> compraveis = new ArrayList<>();
        compraveis.add(jogo1);
        compraveis.add(musica1);

        String[] opcoes = {
                "Comprar mídia",
                "Alugar mídia",
                "Devolver mídia",
                "Pedir reembolso",
                "Listar mídias alugadas",
                "Listar compras",
                "Listar acervo",
                "Buscar mídia por ID",
                "Sair"
        };

        while (true) {
            String escolha = escolherOpcao("Escolha uma opção:", "Locadora de Mídias", opcoes);

            if (escolha == null || escolha.equals("Sair")) {
                break;
            }

            switch (escolha) {
                case "Comprar mídia": {
                    Cliente c = escolherCliente(clientes);
                    if (c == null) break;
                    Compravel m = escolherCompravel(compraveis);
                    if (m == null) break;
                    c.comprarMidia(m);
                    break;
                }
                case "Alugar mídia": {
                    Cliente c = escolherCliente(clientes);
                    if (c == null) break;
                    Alugavel m = escolherAlugavel(alugaveis);
                    if (m == null) break;
                    try {
                        locadora.alugarMidia(m);
                        c.AlugarMidia(m);
                    } catch (MidiaJaAlugadaException e) {
                        JOptionPane.showMessageDialog(null, "ERRO NO ALUGUEL\n\n" + e.getMessage());
                    }
                    break;
                }
                case "Devolver mídia": {
                    Cliente c = escolherCliente(clientes);
                    if (c == null) break;
                    Alugavel m = escolherAlugavel(alugaveis);
                    if (m == null) break;
                    locadora.devolverMidia(m);
                    c.devolverMidia(m);
                    break;
                }
                case "Pedir reembolso": {
                    Cliente c = escolherCliente(clientes);
                    if (c == null) break;
                    Compravel m = escolherCompravel(compraveis);
                    if (m == null) break;
                    c.reembolsoMidia(m);
                    break;
                }
                case "Listar mídias alugadas": {
                    Cliente c = escolherCliente(clientes);
                    if (c != null) {
                        c.listarColecao();
                    }
                    break;
                }
                case "Listar compras": {
                    Cliente c = escolherCliente(clientes);
                    if (c != null) {
                        c.listarCompras();
                    }
                    break;
                }
                case "Listar acervo": {
                    listarAcervo(locadora);
                    break;
                }
                case "Buscar mídia por ID": {
                    buscarPorId(locadora);
                    break;
                }
            }
        }
    }

    private static String escolherOpcao(String mensagem, String titulo, String[] opcoes) {
        return (String) JOptionPane.showInputDialog(
                null,
                mensagem,
                titulo,
                JOptionPane.QUESTION_MESSAGE,
                null,
                opcoes,
                opcoes[0]
        );
    }

    private static Cliente escolherCliente(List<Cliente> clientes) {
        String[] nomes = new String[clientes.size()];
        for (int i = 0; i < clientes.size(); i++) {
            Cliente c = clientes.get(i);
            nomes[i] = c.getNome() + " (Saldo: R$ " + c.getDinheiro() + ")";
        }

        String escolha = escolherOpcao("Escolha o cliente:", "Clientes", nomes);
        if (escolha == null) return null;

        for (int i = 0; i < nomes.length; i++) {
            if (nomes[i].equals(escolha)) {
                return clientes.get(i);
            }
        }
        return null;
    }

    private static Alugavel escolherAlugavel(List<Alugavel> lista) {
        String[] itens = new String[lista.size()];
        for (int i = 0; i < lista.size(); i++) {
            Alugavel m = lista.get(i);
            itens[i] = "[" + m.getId() + "] " + m.getNome() + " - R$ " + m.getValorBase();
        }

        String escolha = escolherOpcao("Escolha a mídia para alugar/devolver:", "Mídias Alugáveis", itens);
        if (escolha == null) return null;

        for (int i = 0; i < itens.length; i++) {
            if (itens[i].equals(escolha)) {
                return lista.get(i);
            }
        }
        return null;
    }

    private static Compravel escolherCompravel(List<Compravel> lista) {
        String[] itens = new String[lista.size()];
        for (int i = 0; i < lista.size(); i++) {
            Compravel m = lista.get(i);
            itens[i] = "[" + m.getId() + "] " + m.getNome() + " - R$ " + m.getValorBase();
        }

        String escolha = escolherOpcao("Escolha a mídia para comprar/reembolsar:", "Mídias Compráveis", itens);
        if (escolha == null) return null;

        for (int i = 0; i < itens.length; i++) {
            if (itens[i].equals(escolha)) {
                return lista.get(i);
            }
        }
        return null;
    }

    private static void listarAcervo(LocadoraService locadora) {
        List<Midia> lista = locadora.listarMidias();
        if (lista.isEmpty()) {
            JOptionPane.showMessageDialog(null, "O acervo está vazio.");
            return;
        }

        String texto = "=== ACERVO DA LOCADORA ===\n\n";
        for (Midia m : lista) {
            texto += "[" + m.getId() + "] " + m.getNome()
                    + " (" + m.getDescricao() + ") - R$ " + m.getValorBase() + "\n";
        }
        JOptionPane.showMessageDialog(null, texto);
    }

    private static void buscarPorId(LocadoraService locadora) {
        String entrada = JOptionPane.showInputDialog(null, "Digite o ID da mídia:");
        if (entrada == null) return;

        try {
            int id = Integer.parseInt(entrada);
            Midia m = locadora.buscarPorId(id);
            if (m == null) {
                JOptionPane.showMessageDialog(null, "Nenhuma mídia encontrada com o ID " + id + ".");
            } else {
                JOptionPane.showMessageDialog(null, "Mídia encontrada:\n\n" + m);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Digite um número inteiro válido.");
        }
    }
}
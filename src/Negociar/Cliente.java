package Negociar;

import Produtos.Alugavel;
import Produtos.Compravel;
import Produtos.MidiaJaAlugadaException;

import javax.swing.JOptionPane;
import java.util.ArrayList;
import java.util.List;

public class Cliente {
    private Double dinheiro;
    private int id;
    private String nome;
    private List<Alugavel> colecao;
    private List<Compravel> compras;

    public Cliente(int id, String nome, Double dinheiro) {
        this.colecao = new ArrayList<>();
        this.compras = new ArrayList<>();
        this.id = id;
        this.nome = nome;
        this.dinheiro = dinheiro;
    }

    public String getNome() {
        return nome;
    }

    public void AlugarMidia(Alugavel midia) {
        try {
            midia.alugar();
            this.colecao.add(midia);
            this.dinheiro -= midia.getValorBase();

            mostrarMensagem(
                    "ALUGUEL\n\n"
                            + nome + " alugou " + midia.getNome() + ".\n"
                            + "Valor do aluguel: R$" + midia.getValorBase() + ".\n"
                            + "Saldo atual: R$" + dinheiro + "."
            );
        } catch (MidiaJaAlugadaException e) {
            mostrarMensagem("ERRO NO ALUGUEL\n\n" + e.getMessage());
        }
    }

    public void devolverMidia(Alugavel midia) {
        if (this.colecao.contains(midia)) {
            midia.devolver();
            this.colecao.remove(midia);
            mostrarMensagem("DEVOLUÇÃO\n\n" + nome + " devolveu " + midia.getNome() + ".");
        } else {
            mostrarMensagem("ERRO NA DEVOLUÇÃO\n\n" + midia.getNome()
                    + " não está alugado por " + nome + ".");
        }
    }

    public void comprarMidia(Compravel midia) {
        if (midia.isVendido()) {
            mostrarMensagem("ERRO NA COMPRA\n\n" + midia.getNome() + " já foi vendido.");
            return;
        }

        midia.comprar();
        this.compras.add(midia);
        this.dinheiro -= midia.getValorBase();

        mostrarMensagem(
                "COMPRA\n\n"
                        + nome + " comprou " + midia.getNome() + ".\n"
                        + "Valor pago: R$" + midia.getValorBase() + ".\n"
                        + "Saldo atual: R$" + dinheiro + "."
        );
    }

    public void reembolsoMidia(Compravel midia) {
        if (this.compras.contains(midia)) {
            double valorReembolso = midia.getValorBase() * 0.50;
            midia.reembolso();
            this.compras.remove(midia);
            this.dinheiro += valorReembolso;

            mostrarMensagem(
                    "REEMBOLSO\n\n"
                            + "A compra de " + midia.getNome() + " foi cancelada.\n"
                            + "Somente 50% do valor foi devolvido: R$" + valorReembolso + ".\n"
                            + "Saldo atual: R$" + dinheiro + ".\n"
                            + "A mídia está disponível novamente."
            );
        } else {
            mostrarMensagem("ERRO NO REEMBOLSO\n\n" + midia.getNome()
                    + " não está na lista de compras de " + nome + ".");
        }
    }

    public void listarColecao() {
        StringBuilder mensagem = new StringBuilder("MÍDIAS ALUGADAS DE " + nome.toUpperCase() + "\n\n");

        if (this.colecao.isEmpty()) {
            mensagem.append("Nenhuma mídia alugada.");
        } else {
            for (Alugavel midia : this.colecao) {
                mensagem.append("- ")
                        .append(midia.getNome())
                        .append(" — ")
                        .append(midia.getDescricao())
                        .append(" | R$")
                        .append(midia.getValorBase())
                        .append("\n");
            }
        }

        mostrarMensagem(mensagem.toString());
    }

    public void listarCompras() {
        StringBuilder mensagem = new StringBuilder("COMPRAS DE " + nome.toUpperCase() + "\n\n");

        if (this.compras.isEmpty()) {
            mensagem.append("Nenhuma mídia comprada.");
        } else {
            for (Compravel midia : this.compras) {
                mensagem.append("- ")
                        .append(midia.getNome())
                        .append(" — ")
                        .append(midia.getDescricao())
                        .append(" | R$")
                        .append(midia.getValorBase())
                        .append("\n");
            }
        }

        mostrarMensagem(mensagem.toString());
    }

    private void mostrarMensagem(String mensagem) {
        JOptionPane.showMessageDialog(null, mensagem);
    }
}

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Board {
    private String nome;
    private List<Column> colunas;

    public Board(String nome) {
        this.nome = nome;
        this.colunas = new ArrayList<>();
    }

    public String getNome() { return nome; }
    public List<Column> getColunas() { return colunas; }

    public void adicionarColuna(Column coluna) {
        colunas.add(coluna);
        colunas.sort(Comparator.comparingInt(Column::getOrdem));
    }

    public Column getColunaPorTipo(ColumnType tipo) {
        return colunas.stream()
                .filter(c -> c.getTipo() == tipo)
                .findFirst()
                .orElse(null);
    }

    public Card getCardPorTitulo(String titulo) {
        for (Column coluna : colunas) {
            for (Card card : coluna.getCards()) {
                if (card.getTitulo().equalsIgnoreCase(titulo)) {
                    return card;
                }
            }
        }
        return null;
    }

    public Column getColunaDoCard(Card card) {
        for (Column coluna : colunas) {
            if (coluna.getCards().contains(card)) return coluna;
        }
        return null;
    }

    public Column getProximaColuna(Column atual, Card card) {
        // Coluna cancelamento pode receber de qualquer coluna não final
        Column cancelamento = getColunaPorTipo(ColumnType.CANCELAMENTO);
        if (cancelamento != null && atual.getTipo() != ColumnType.FINAL) return cancelamento;

        // Próxima coluna na ordem
        int index = colunas.indexOf(atual);
        if (index == -1 || index + 1 >= colunas.size()) return null;

        Column next = colunas.get(index + 1);
        if (next.getTipo() == ColumnType.CANCELAMENTO) {
            // Pular cancelamento para próxima válida
            if (index + 2 < colunas.size()) return colunas.get(index + 2);
            else return null;
        }
        return next;
    }
}

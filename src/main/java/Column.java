import java.util.ArrayList;
import java.util.List;

public class Column {
    private String nome;
    private ColumnType tipo;
    private int ordem;
    private List<Card> cards;

    public Column(String nome, ColumnType tipo, int ordem) {
        this.nome = nome;
        this.tipo = tipo;
        this.ordem = ordem;
        this.cards = new ArrayList<>();
    }

    // Getters e setters
    public String getNome() { return nome; }
    public ColumnType getTipo() { return tipo; }
    public int getOrdem() { return ordem; }
    public List<Card> getCards() { return cards; }

    public void adicionarCard(Card card) { cards.add(card); }
    public void removerCard(Card card) { cards.remove(card); }
}

import java.time.LocalDateTime;

public class Card {
    private String titulo;
    private String descricao;
    private LocalDateTime dataCriacao;
    private boolean bloqueado;
    private String motivoBloqueio;

    public Card(String titulo, String descricao, LocalDateTime dataCriacao) {
        this.titulo = titulo;
        this.descricao = descricao;
        this.dataCriacao = dataCriacao;
        this.bloqueado = false;
        this.motivoBloqueio = "";
    }

    // Getters e setters
    public String getTitulo() { return titulo; }
    public String getDescricao() { return descricao; }
    public LocalDateTime getDataCriacao() { return dataCriacao; }
    public boolean isBloqueado() { return bloqueado; }
    public String getMotivoBloqueio() { return motivoBloqueio; }

    public void setBloqueado(boolean bloqueado) { this.bloqueado = bloqueado; }
    public void setMotivoBloqueio(String motivo) { this.motivoBloqueio = motivo; }
}

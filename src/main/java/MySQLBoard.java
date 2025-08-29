import java.sql.*;
import java.time.LocalDateTime;
import java.util.List;

public class MySQLBoard {

    private static final String URL = "jdbc:mysql://localhost:3306/boarddb?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "sua senha"; // coloque a sua senha aqui

    public void salvarBoard(Board board) {
        try {
            // Registrar o driver MySQL
            Class.forName("com.mysql.cj.jdbc.Driver");

            try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {

                // Salvar o board
                String sqlBoard = "INSERT INTO boards (nome) VALUES (?)";
                try (PreparedStatement ps = conn.prepareStatement(sqlBoard, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, board.getNome());
                    ps.executeUpdate();

                    ResultSet rsBoard = ps.getGeneratedKeys();
                    int boardId = rsBoard.next() ? rsBoard.getInt(1) : 0;

                    // Salvar as colunas
                    String sqlColuna = "INSERT INTO colunas (board_id, nome, tipo, ordem) VALUES (?,?,?,?)";
                    for (Column coluna : board.getColunas()) {
                        try (PreparedStatement psCol = conn.prepareStatement(sqlColuna, Statement.RETURN_GENERATED_KEYS)) {
                            psCol.setInt(1, boardId);
                            psCol.setString(2, coluna.getNome());
                            psCol.setString(3, coluna.getTipo().name());
                            psCol.setInt(4, coluna.getOrdem());
                            psCol.executeUpdate();

                            ResultSet rsCol = psCol.getGeneratedKeys();
                            int colunaId = rsCol.next() ? rsCol.getInt(1) : 0;

                            // Salvar os cards
                            String sqlCard = "INSERT INTO cards (coluna_id, titulo, descricao, data_criacao, bloqueado, motivo_bloqueio) VALUES (?,?,?,?,?,?)";
                            for (Card card : coluna.getCards()) {
                                try (PreparedStatement psCard = conn.prepareStatement(sqlCard)) {
                                    psCard.setInt(1, colunaId);
                                    psCard.setString(2, card.getTitulo());
                                    psCard.setString(3, card.getDescricao());
                                    psCard.setTimestamp(4, Timestamp.valueOf(card.getDataCriacao()));
                                    psCard.setBoolean(5, card.isBloqueado());
                                    psCard.setString(6, card.getMotivoBloqueio());
                                    psCard.executeUpdate();
                                }
                            }
                        }
                    }
                }
            }

        } catch (ClassNotFoundException e) {
            System.out.println("Driver MySQL não encontrado!");
            e.printStackTrace();
        } catch (SQLException e) {
            System.out.println("Erro ao salvar board no banco:");
            e.printStackTrace();
        }
    }
}

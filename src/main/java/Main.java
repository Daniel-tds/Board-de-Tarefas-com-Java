import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final List<Board> boards = new ArrayList<>();
    private static final MySQLBoard mysqlBoard = new MySQLBoard();

    public static void main(String[] args) {
        boolean running = true;

        while (running) {
            System.out.println("\n=== MENU PRINCIPAL ===");
            System.out.println("1 - Criar novo board");
            System.out.println("2 - Selecionar board");
            System.out.println("3 - Excluir boards");
            System.out.println("4 - Sair");
            System.out.print("Escolha uma opção: ");
            int opcao = scanner.nextInt();
            scanner.nextLine();

            switch (opcao) {
                case 1 -> criarBoard();
                case 2 -> selecionarBoard();
                case 3 -> {
                    boards.clear();
                    System.out.println("Todos os boards foram excluídos!");
                }
                case 4 -> running = false;
                default -> System.out.println("Opção inválida!");
            }
        }

        System.out.println("Programa encerrado.");
        scanner.close();
    }

    private static void criarBoard() {
        System.out.print("Nome do board: ");
        String nome = scanner.nextLine();
        Board board = new Board(nome);

        // Colunas obrigatórias
        board.adicionarColuna(new Column("Backlog", ColumnType.INICIAL, 1));
        board.adicionarColuna(new Column("Em andamento", ColumnType.PENDENTE, 2));
        board.adicionarColuna(new Column("Concluídas", ColumnType.FINAL, 3));
        board.adicionarColuna(new Column("Canceladas", ColumnType.CANCELAMENTO, 4));

        boards.add(board);

        // Salvar no MySQL
        try {
            mysqlBoard.salvarBoard(board);
            System.out.println("Board '" + nome + "' criado e salvo no banco!");
        } catch (Exception e) {
            System.out.println("Erro ao salvar board no banco:");
            e.printStackTrace();
        }
    }

    private static void selecionarBoard() {
        if (boards.isEmpty()) {
            System.out.println("Não há boards cadastrados.");
            return;
        }

        System.out.println("\n=== BOARDS DISPONÍVEIS ===");
        for (int i = 0; i < boards.size(); i++) {
            System.out.println((i + 1) + " - " + boards.get(i).getNome());
        }

        System.out.print("Escolha o board: ");
        int escolha = scanner.nextInt() - 1;
        scanner.nextLine();

        if (escolha < 0 || escolha >= boards.size()) {
            System.out.println("Escolha inválida!");
            return;
        }

        Board board = boards.get(escolha);
        menuBoard(board);
    }

    private static void menuBoard(Board board) {
        boolean open = true;

        while (open) {
            System.out.println("\n=== BOARD: " + board.getNome() + " ===");
            System.out.println("1 - Criar card");
            System.out.println("2 - Listar cards");
            System.out.println("3 - Mover card");
            System.out.println("4 - Bloquear card");
            System.out.println("5 - Desbloquear card");
            System.out.println("6 - Cancelar card");
            System.out.println("7 - Voltar ao menu principal");
            System.out.print("Escolha uma opção: ");
            int opcao = scanner.nextInt();
            scanner.nextLine();

            switch (opcao) {
                case 1 -> criarCard(board);
                case 2 -> listarCards(board);
                case 3 -> moverCard(board);
                case 4 -> bloquearCard(board);
                case 5 -> desbloquearCard(board);
                case 6 -> cancelarCard(board);
                case 7 -> open = false;
                default -> System.out.println("Opção inválida!");
            }
        }
    }

    private static void criarCard(Board board) {
        System.out.print("Título do card: ");
        String titulo = scanner.nextLine();
        System.out.print("Descrição do card: ");
        String descricao = scanner.nextLine();

        Card card = new Card(titulo, descricao, LocalDateTime.now());

        // Adiciona à coluna inicial
        Column inicial = board.getColunaPorTipo(ColumnType.INICIAL);
        if (inicial != null) {
            inicial.adicionarCard(card);
            System.out.println("Card criado e adicionado à coluna inicial!");

            // Salvar no MySQL
            try {
                mysqlBoard.salvarBoard(board);
                System.out.println("Board atualizado no banco!");
            } catch (Exception e) {
                System.out.println("Erro ao salvar card no banco:");
                e.printStackTrace();
            }
        } else {
            System.out.println("Erro: coluna inicial não encontrada!");
        }
    }

    private static void listarCards(Board board) {
        System.out.println("\n=== CARDS DO BOARD ===");
        for (Column coluna : board.getColunas()) {
            System.out.println("Coluna: " + coluna.getNome() + " (" + coluna.getTipo() + ")");
            if (coluna.getCards().isEmpty()) {
                System.out.println("  (vazia)");
            } else {
                for (Card card : coluna.getCards()) {
                    System.out.println("  - " + card.getTitulo() + (card.isBloqueado() ? " [BLOQUEADO]" : ""));
                }
            }
        }
    }

    private static void moverCard(Board board) {
        System.out.print("Digite o título do card para mover: ");
        String titulo = scanner.nextLine();

        Card card = board.getCardPorTitulo(titulo);
        if (card == null) {
            System.out.println("Card não encontrado!");
            return;
        }
        if (card.isBloqueado()) {
            System.out.println("Card bloqueado! Desbloqueie antes de mover.");
            return;
        }

        Column colunaAtual = board.getColunaDoCard(card);
        if (colunaAtual == null) {
            System.out.println("Erro: coluna do card não encontrada!");
            return;
        }

        Column proximaColuna = board.getProximaColuna(colunaAtual, card);
        if (proximaColuna != null) {
            colunaAtual.removerCard(card);
            proximaColuna.adicionarCard(card);
            System.out.println("Card movido para a coluna: " + proximaColuna.getNome());

            try {
                mysqlBoard.salvarBoard(board);
                System.out.println("Board atualizado no banco!");
            } catch (Exception e) {
                System.out.println("Erro ao atualizar board no banco:");
                e.printStackTrace();
            }
        } else {
            System.out.println("Não é possível mover o card para a próxima coluna!");
        }
    }

    private static void bloquearCard(Board board) {
        System.out.print("Digite o título do card para bloquear: ");
        String titulo = scanner.nextLine();
        Card card = board.getCardPorTitulo(titulo);
        if (card == null) {
            System.out.println("Card não encontrado!");
            return;
        }
        if (card.isBloqueado()) {
            System.out.println("Card já está bloqueado!");
            return;
        }
        System.out.print("Motivo do bloqueio: ");
        String motivo = scanner.nextLine();
        card.setBloqueado(true);
        card.setMotivoBloqueio(motivo);
        System.out.println("Card bloqueado!");

        try {
            mysqlBoard.salvarBoard(board);
            System.out.println("Board atualizado no banco!");
        } catch (Exception e) {
            System.out.println("Erro ao atualizar board no banco:");
            e.printStackTrace();
        }
    }

    private static void desbloquearCard(Board board) {
        System.out.print("Digite o título do card para desbloquear: ");
        String titulo = scanner.nextLine();
        Card card = board.getCardPorTitulo(titulo);
        if (card == null) {
            System.out.println("Card não encontrado!");
            return;
        }
        if (!card.isBloqueado()) {
            System.out.println("Card já está desbloqueado!");
            return;
        }
        System.out.print("Motivo do desbloqueio: ");
        String motivo = scanner.nextLine();
        card.setBloqueado(false);
        card.setMotivoBloqueio(motivo);
        System.out.println("Card desbloqueado!");

        try {
            mysqlBoard.salvarBoard(board);
            System.out.println("Board atualizado no banco!");
        } catch (Exception e) {
            System.out.println("Erro ao atualizar board no banco:");
            e.printStackTrace();
        }
    }

    private static void cancelarCard(Board board) {
        System.out.print("Digite o título do card para cancelar: ");
        String titulo = scanner.nextLine();
        Card card = board.getCardPorTitulo(titulo);
        if (card == null) {
            System.out.println("Card não encontrado!");
            return;
        }

        Column colunaAtual = board.getColunaDoCard(card);
        if (colunaAtual == null) {
            System.out.println("Erro: coluna do card não encontrada!");
            return;
        }

        Column cancelamento = board.getColunaPorTipo(ColumnType.CANCELAMENTO);
        if (cancelamento != null) {
            colunaAtual.removerCard(card);
            cancelamento.adicionarCard(card);
            System.out.println("Card movido para a coluna de cancelamento!");

            try {
                mysqlBoard.salvarBoard(board);
                System.out.println("Board atualizado no banco!");
            } catch (Exception e) {
                System.out.println("Erro ao atualizar board no banco:");
                e.printStackTrace();
            }
        } else {
            System.out.println("Coluna de cancelamento não encontrada!");
        }
    }
}

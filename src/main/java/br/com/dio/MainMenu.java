package br.com.dio;

import br.com.dio.persistence.entity.BoardColumnEntity;
import br.com.dio.persistence.entity.BoardColumnKindEnum;
import br.com.dio.persistence.entity.BoardEntity;
import br.com.dio.persistence.entity.CardEntity;
import br.com.dio.service.BlockService;
import br.com.dio.service.BoardQueryService;
import br.com.dio.service.BoardService;
import br.com.dio.service.CardService;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class MainMenu {

    private final Connection connection;
    private final Scanner scanner = new Scanner(System.in);

    public MainMenu(final Connection connection) {
        this.connection = connection;
    }

    public void execute() {
        boolean running = true;

        while (running) {
            showMenu();  

            try {
                if (!scanner.hasNextLine()) {
                    System.out.println("\nEntrada encerrada. Finalizando o menu.");
                    break;
                }

                String input = scanner.nextLine().trim();

                int option = Integer.parseInt(input);

                switch (option) {
                    case 1 -> createBoard();
                    case 2 -> showBoard();
                    case 3 -> createCard();
                    case 4 -> moveCard();
                    case 5 -> blockCard();
                    case 6 -> unblockCard();
                    case 7 -> deleteBoard();
                    case 0 -> {
                        System.out.println("Encerrando o sistema...");
                        running = false;
                    }
                    default -> System.out.println("Opção inválida.");
                }

            } catch (NumberFormatException e) {
                System.out.println("Digite uma opção numérica.");

            } catch (Exception e) {
                System.out.println("Erro: " + e.getMessage());
            }
        }
    }  
/*
                    default -> System.out.println("Opção inválida.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Digite uma opção numérica.");
            } catch (Exception e) {
                System.out.println("Erro: " + e.getMessage());
            }
        }
    }*/

    private void showMenu() {

        System.out.println("\n========== BOARD DE TAREFAS ==========");
        System.out.println("1 - Criar quadro");
        System.out.println("2 - Consultar quadro e cartões");
        System.out.println("3 - Criar cartão");
        System.out.println("4 - Mover cartão");
        System.out.println("5 - Bloquear cartão");
        System.out.println("6 - Desbloquear cartão");
        System.out.println("7 - Excluir quadro");
        System.out.println("0 - Sair");
        System.out.print("Escolha uma opção: ");
    }

    private void createBoard() throws SQLException {

        System.out.print("Nome do quadro: ");
        String name = scanner.nextLine();

        if (name.isBlank()) {
            System.out.println("O nome do quadro é obrigatório.");
            return;
        }

        var board = new BoardEntity();
        board.setName(name);

        var columns = List.of(
                createColumn("A Fazer", 0, BoardColumnKindEnum.INITIAL),
                createColumn("Em andamento", 1, BoardColumnKindEnum.PENDING),
                createColumn("Concluído", 2, BoardColumnKindEnum.FINAL),
                createColumn("Cancelado", 3, BoardColumnKindEnum.CANCEL)
        );

        board.setBoardColumns(columns);

        new BoardService(connection).insert(board);

        System.out.println("Quadro criado com sucesso!");
        System.out.println("ID do quadro: " + board.getId());
    }

    private BoardColumnEntity createColumn(
            String name,
            int order,
            BoardColumnKindEnum kind) {

        var column = new BoardColumnEntity();

        column.setName(name);
        column.setOrder(order);
        column.setKind(kind);

        return column;
    }

    private void showBoard() throws SQLException {

        long boardId = readLong("ID do quadro: ");

        var board = new BoardQueryService(connection)
                .findById(boardId);

        if (board.isEmpty()) {
            System.out.println("Quadro não encontrado.");
            return;
        }

        var entity = board.get();

        System.out.println("\n========== " + entity.getName() + " ==========");
        System.out.println("ID: " + entity.getId());

        for (var column : entity.getBoardColumns()) {

            System.out.println("\nColuna: " + column.getName()
                    + " | Tipo: " + column.getKind());

            if (column.getCards().isEmpty()) {
                System.out.println("  Nenhum cartão.");
            }

            for (var card : column.getCards()) {
                System.out.println("  Cartão ID: " + card.getId());
                System.out.println("  Título: " + card.getTitle());
                System.out.println("  Descrição: " + card.getDescription());
            }
        }
    }

    private void createCard() throws SQLException {

        long boardId = readLong("ID do quadro: ");

        var board = new BoardQueryService(connection)
                .findById(boardId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Quadro não encontrado.")
                );

        var initialColumn = board.getInitialColumn();

        System.out.print("Título do cartão: ");
        String title = scanner.nextLine();

        System.out.print("Descrição do cartão: ");
        String description = scanner.nextLine();

        if (title.isBlank() || description.isBlank()) {
            System.out.println("Título e descrição são obrigatórios.");
            return;
        }

        var card = new CardEntity();

        card.setTitle(title);
        card.setDescription(description);
        card.setBoardColumn(initialColumn);

        new CardService(connection).insert(card);

        System.out.println("Cartão criado com sucesso!");
        System.out.println("ID do cartão: " + card.getId());
    }

    private void moveCard() throws SQLException {

        long cardId = readLong("ID do cartão: ");

        new CardService(connection).moveToNextColumn(cardId);

        System.out.println("Cartão movimentado com sucesso!");
    }

    private void blockCard() throws SQLException {

        long cardId = readLong("ID do cartão: ");

        System.out.print("Motivo do bloqueio: ");
        String reason = scanner.nextLine();

        new BlockService(connection).block(cardId, reason);

        System.out.println("Cartão bloqueado com sucesso!");
    }

    private void unblockCard() throws SQLException {

        long cardId = readLong("ID do cartão: ");

        System.out.print("Motivo do desbloqueio: ");
        String reason = scanner.nextLine();

        new BlockService(connection).unblock(cardId, reason);

        System.out.println("Cartão desbloqueado com sucesso!");
    }

    private void deleteBoard() throws SQLException {

        long boardId = readLong("ID do quadro que deseja excluir: ");

        boolean deleted = new BoardService(connection).delete(boardId);

        if (deleted) {
            System.out.println("Quadro excluído com sucesso!");
        } else {
            System.out.println("Quadro não encontrado.");
        }
    }

    private long readLong(String message) {

        System.out.print(message);

        return Long.parseLong(scanner.nextLine());
    }
}
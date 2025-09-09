package controller;

import dao.GameDAO;
import model.Game;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

/**
 * Controlador responsável por gerenciar a lógica de negócio e validações da aplicação.
 * Atua como intermediário entre a interface gráfica (View) e o acesso ao banco de dados (DAO).
 */

public class GameController {
    private GameDAO dao;

    public GameController() {
        try {
            dao = new GameDAO();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Falha de conexão ao banco de dados: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Adiciona um novo jogo à coleção.
     * Valida os dados do jogo antes de inseri-lo no banco e exibe mensagens de sucesso ou erro.
     *
     * @param game O objeto Game contendo os dados do jogo a ser adicionado.
     */

    public void addGame(Game game) {
        try {
            validateGame(game);
            dao.create(game);
            JOptionPane.showMessageDialog(null, "Jogo adicionado com sucesso!");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao adicionar jogo: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Lista os jogos da coleção com base em filtros opcionais de gênero, plataforma ou status.
     * Retorna uma lista vazia em caso de erro no acesso ao banco de dados.
     *
     */

    public List<Game> listGames(String genre, String platform, String status) {
        try {
            return dao.read(genre, platform, status);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao listar jogos: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            return new ArrayList<>();
        }
    }

    /**
     * Atualiza as informações de um jogo existente na coleção.
     * Valida os dados antes da atualização e exibe mensagens de sucesso ou erro.
     *
     * @param game O objeto Game com as informações atualizadas.
     */

    public void updateGame(Game game) {
        try {
            validateGame(game);
            dao.update(game);
            JOptionPane.showMessageDialog(null, "Jogo atualizado com sucesso!");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao atualizar jogo: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Remove um jogo da coleção com base no seu ID.
     * Exibe mensagens de sucesso ou erro após a tentativa de remoção.
     *
     * @param id O identificador único do jogo a ser removido.
     */

    public void deleteGame(int id) {
        try {
            dao.delete(id);
            JOptionPane.showMessageDialog(null, "Jogo removido com sucesso!");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao remover jogo: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    public String getReport(String by) {
        try {
            return dao.generateReport(by);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao gerar relatório: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            return "";
        }
    }

    private void validateGame(Game game) {
        if (game.getTitle() == null || game.getTitle().isEmpty()) {
            throw new IllegalArgumentException("Título é obrigatório.");
        }
        if (game.getGenre() == null || game.getGenre().isEmpty()) {
            throw new IllegalArgumentException("Gênero é obrigatório.");
        }
        if (game.getPlatform() == null || game.getPlatform().isEmpty()) {
            throw new IllegalArgumentException("Plataforma é obrigatória.");
        }
        if (game.getStatus() == null || (!game.getStatus().equals("Jogando") && !game.getStatus().equals("Concluído") && !game.getStatus().equals("Wishlist"))) {
            throw new IllegalArgumentException("Status inválido.");
        }
        // Other validations centralized here
    }
}
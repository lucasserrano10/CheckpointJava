package controller;

import dao.GameDAO;
import model.Game;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;


public class GameController {
    private GameDAO dao;

    public GameController() {
        try {
            dao = new GameDAO();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Falha de conexão ao banco de dados: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void addGame(Game game) {
        try {
            validateGame(game);
            dao.create(game);
            JOptionPane.showMessageDialog(null, "Jogo adicionado com sucesso!");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao adicionar jogo: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    public List<Game> listGames(String genre, String platform, String status) {
        try {
            return dao.read(genre, platform, status);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao listar jogos: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            return new ArrayList<>();
        }
    }

    public void updateGame(Game game) {
        try {
            validateGame(game);
            dao.update(game);
            JOptionPane.showMessageDialog(null, "Jogo atualizado com sucesso!");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao atualizar jogo: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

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
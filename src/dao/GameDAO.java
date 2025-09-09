package dao;

import model.Game;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;


public class GameDAO {
    private static final String DB_URL = "jdbc:h2:~/gamecollection";
    private static final String USER = "sa";
    private static final String PASS = "";
    private static final int CURRENT_YEAR = 2025; // Based on current date

    public GameDAO() {
        createTableIfNotExists();
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, USER, PASS);
    }

    private void createTableIfNotExists() {
        String sql = "CREATE TABLE IF NOT EXISTS games (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "title VARCHAR(255), " +
                "genre VARCHAR(255), " +
                "platform VARCHAR(255), " +
                "year_launch INT, " +
                "status VARCHAR(50), " +
                "note INT" +
                ");";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao criar tabela: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Adds a new game to the database.
     *
     * @param game The game to add.
     * @throws SQLException If database error occurs.
     */
    public void create(Game game) throws SQLException {
        if (isDuplicate(game.getTitle(), game.getPlatform())) {
            throw new SQLException("Jogo com mesmo título e plataforma já existe.");
        }
        if (game.getYearLaunch() > CURRENT_YEAR) {
            throw new SQLException("Ano de lançamento inválido (no futuro).");
        }
        if (game.getNote() < 0 || game.getNote() > 10) {
            throw new SQLException("Nota deve ser entre 0 e 10.");
        }
        String sql = "INSERT INTO games (title, genre, platform, year_launch, status, note) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, game.getTitle());
            pstmt.setString(2, game.getGenre());
            pstmt.setString(3, game.getPlatform());
            pstmt.setInt(4, game.getYearLaunch());
            pstmt.setString(5, game.getStatus());
            pstmt.setInt(6, game.getNote());
            pstmt.executeUpdate();
            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                game.setId(rs.getInt(1));
            }
        }
    }

    private boolean isDuplicate(String title, String platform) throws SQLException {
        String sql = "SELECT COUNT(*) FROM games WHERE title = ? AND platform = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, title);
            pstmt.setString(2, platform);
            ResultSet rs = pstmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    /**
     * Reads all games, with optional filters.
     *
     * @param genre    Filter by genre (null to ignore).
     * @param platform Filter by platform (null to ignore).
     * @param status   Filter by status (null to ignore).
     * @return List of games.
     * @throws SQLException If database error.
     */
    public List<Game> read(String genre, String platform, String status) throws SQLException {
        List<Game> games = new ArrayList<>();
        String sql = "SELECT * FROM games";
        String where = "";
        if (genre != null && !genre.isEmpty()) where += " WHERE genre = '" + genre + "'";
        if (platform != null && !platform.isEmpty()) {
            where += (where.isEmpty() ? " WHERE" : " AND") + " platform = '" + platform + "'";
        }
        if (status != null && !status.isEmpty()) {
            where += (where.isEmpty() ? " WHERE" : " AND") + " status = '" + status + "'";
        }
        sql += where;
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                games.add(new Game(rs.getInt("id"), rs.getString("title"), rs.getString("genre"),
                        rs.getString("platform"), rs.getInt("year_launch"),
                        rs.getString("status"), rs.getInt("note")));
            }
        }
        return games;
    }

    /**
     * Updates a game in the database.
     *
     * @param game The game to update.
     * @throws SQLException If database error.
     */
    public void update(Game game) throws SQLException {
        if (game.getYearLaunch() > CURRENT_YEAR) {
            throw new SQLException("Ano de lançamento inválido (no futuro).");
        }
        if (game.getNote() < 0 || game.getNote() > 10) {
            throw new SQLException("Nota deve ser entre 0 e 10.");
        }
        // Check duplicate excluding self
        String sqlCheck = "SELECT COUNT(*) FROM games WHERE title = ? AND platform = ? AND id != ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmtCheck = conn.prepareStatement(sqlCheck)) {
            pstmtCheck.setString(1, game.getTitle());
            pstmtCheck.setString(2, game.getPlatform());
            pstmtCheck.setInt(3, game.getId());
            ResultSet rs = pstmtCheck.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) {
                throw new SQLException("Jogo com mesmo título e plataforma já existe.");
            }
        }
        String sql = "UPDATE games SET title = ?, genre = ?, platform = ?, year_launch = ?, status = ?, note = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, game.getTitle());
            pstmt.setString(2, game.getGenre());
            pstmt.setString(3, game.getPlatform());
            pstmt.setInt(4, game.getYearLaunch());
            pstmt.setString(5, game.getStatus());
            pstmt.setInt(6, game.getNote());
            pstmt.setInt(7, game.getId());
            pstmt.executeUpdate();
        }
    }

    /**
     * Deletes a game by ID.
     *
     * @param id The ID to delete.
     * @throws SQLException If database error.
     */
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM games WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }

    /**
     * Generates a report of completed games by platform or genre.
     *
     * @param by "platform" or "genre"
     * @return Report string.
     * @throws SQLException If database error.
     */
    public String generateReport(String by) throws SQLException {
        String sql = "SELECT " + by + ", COUNT(*) AS count FROM games WHERE status = 'Concluído' GROUP BY " + by;
        StringBuilder report = new StringBuilder("Relatório de jogos concluídos por " + by + ":\n");
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                report.append(rs.getString(by)).append(": ").append(rs.getInt("count")).append("\n");
            }
        }
        return report.toString();
    }
}
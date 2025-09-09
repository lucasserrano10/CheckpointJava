package dao;

import model.Game;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

/**
 * Objeto de Acesso a Dados (DAO) para operações com jogos no banco de dados H2.
 * Gerencia todas as operações CRUD (criar, ler, atualizar, excluir) e relatórios,
 * utilizando JDBC para interação com o banco de dados embarcado H2.
 */

public class GameDAO {
    private static final String DB_URL = "jdbc:h2:~/gamecollection";
    private static final String USER = "sa";
    private static final String PASS = "";
    private static final int CURRENT_YEAR = 2025; // Based on current date

    public GameDAO() {
        createTableIfNotExists();
    }
    /**
     * Estabelece uma conexão com o banco de dados H2.
     *
     * @return Uma conexão ativa com o banco.
     * @throws SQLException Se ocorrer um erro ao conectar.
     */
    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, USER, PASS);
    }
    /**
     * Cria a tabela 'games' no banco de dados, caso ela ainda não exista.
     * A tabela armazena informações dos jogos com os campos: id, title, genre,
     * platform, year_launch, status e note.
     */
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
     * Adiciona um novo jogo ao banco de dados.
     * Realiza validações para evitar duplicatas, anos inválidos ou notas fora do intervalo.
     *
     * @param game O objeto Game contendo os dados do jogo a ser adicionado.
     * @throws SQLException Se ocorrer um erro no banco ou nas validações.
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
    /**
     * Verifica se já existe um jogo com o mesmo título e plataforma no banco.
     * Usado para evitar duplicatas durante a criação ou atualização de jogos.
     */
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
     * Recupera uma lista de jogos do banco, com filtros opcionais por gênero,
     * plataforma ou status.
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

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM games WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }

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
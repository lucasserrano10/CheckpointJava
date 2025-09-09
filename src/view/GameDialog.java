package view;

import model.Game;

import javax.swing.*;
import java.awt.*;

/**
 * Dialog for adding/updating a game.
 *
 * @author YourName
 */
public class GameDialog extends JDialog {
    private JTextField titleField, genreField, platformField, yearField, noteField;
    private JComboBox<String> statusCombo;
    private boolean confirmed = false;
    private Game game;

    public GameDialog(Frame parent, String title, Game existingGame) {
        super(parent, title, true);
        setSize(300, 300);
        setLayout(new GridLayout(7, 2));

        add(new JLabel("Título:"));
        titleField = new JTextField();
        add(titleField);

        add(new JLabel("Gênero:"));
        genreField = new JTextField();
        add(genreField);

        add(new JLabel("Plataforma:"));
        platformField = new JTextField();
        add(platformField);

        add(new JLabel("Ano de Lançamento:"));
        yearField = new JTextField();
        add(yearField);

        add(new JLabel("Status:"));
        statusCombo = new JComboBox<>(new String[]{"Jogando", "Concluído", "Wishlist"});
        add(statusCombo);

        add(new JLabel("Nota (0-10):"));
        noteField = new JTextField();
        add(noteField);

        JButton saveButton = new JButton("Salvar");
        saveButton.addActionListener(e -> save());
        add(saveButton);

        JButton cancelButton = new JButton("Cancelar");
        cancelButton.addActionListener(e -> dispose());
        add(cancelButton);

        if (existingGame != null) {
            game = existingGame;
            titleField.setText(game.getTitle());
            genreField.setText(game.getGenre());
            platformField.setText(game.getPlatform());
            yearField.setText(String.valueOf(game.getYearLaunch()));
            statusCombo.setSelectedItem(game.getStatus());
            noteField.setText(String.valueOf(game.getNote()));
        } else {
            game = new Game(0, "", "", "", 0, "Jogando", 0);
        }
    }

    private void save() {
        try {
            game.setTitle(titleField.getText());
            game.setGenre(genreField.getText());
            game.setPlatform(platformField.getText());
            game.setYearLaunch(Integer.parseInt(yearField.getText()));
            game.setStatus((String) statusCombo.getSelectedItem());
            game.setNote(Integer.parseInt(noteField.getText()));
            confirmed = true;
            dispose();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Valores numéricos inválidos.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public Game getGame() {
        return game;
    }
}
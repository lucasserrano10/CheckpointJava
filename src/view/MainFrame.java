package view;

import controller.GameController;
import model.Game;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import static javax.swing.JOptionPane.NO_OPTION;

/**
 * Janela principal da interface gráfica do Gerenciador de Coleção de Games.
 * Utiliza Swing para exibir uma tabela com os jogos cadastrados, filtros para busca
 * e um menu com ações para gerenciar a coleção (adicionar, atualizar, remover e gerar relatórios).
 */

public class MainFrame extends JFrame {
    private GameController controller;
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField filterGenre, filterPlatform, filterStatus;

    public MainFrame() {
        controller = new GameController();
        setTitle("Gerenciador de Coleção de Games");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());


        JMenuBar menuBar = new JMenuBar();
        JMenu menu = new JMenu("Ações");
        JMenuItem addItem = new JMenuItem("Cadastrar Novo Jogo");
        addItem.addActionListener(e -> showAddDialog());
        JMenuItem updateItem = new JMenuItem("Atualizar Jogo");
        updateItem.addActionListener(e -> showUpdateDialog());
        JMenuItem deleteItem = new JMenuItem("Remover Jogo");
        deleteItem.addActionListener(e -> showDeleteDialog());
        JMenuItem reportPlatform = new JMenuItem("Relatório por Plataforma");
        reportPlatform.addActionListener(e -> showReport("platform"));
        JMenuItem reportGenre = new JMenuItem("Relatório por Gênero");
        reportGenre.addActionListener(e -> showReport("genre"));
        menu.add(addItem);
        menu.add(updateItem);
        menu.add(deleteItem);
        menu.add(reportPlatform);
        menu.add(reportGenre);
        menuBar.add(menu);
        setJMenuBar(menuBar);


        JPanel filterPanel = new JPanel();
        filterPanel.add(new JLabel("Gênero:"));
        filterGenre = new JTextField(10);
        filterPanel.add(filterGenre);
        filterPanel.add(new JLabel("Plataforma:"));
        filterPlatform = new JTextField(10);
        filterPanel.add(filterPlatform);
        filterPanel.add(new JLabel("Status:"));
        filterStatus = new JTextField(10);
        filterPanel.add(filterStatus);
        JButton filterButton = new JButton("Filtrar");
        filterButton.addActionListener(e -> refreshTable());
        filterPanel.add(filterButton);
        add(filterPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{"ID", "Título", "Gênero", "Plataforma", "Ano", "Status", "Nota"}, 0);
        table = new JTable(tableModel);
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);

        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        refreshTable();
        setVisible(true);
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        List<Game> games = controller.listGames(filterGenre.getText(), filterPlatform.getText(), filterStatus.getText());
        for (Game game : games) {
            tableModel.addRow(new Object[]{game.getId(), game.getTitle(), game.getGenre(), game.getPlatform(),
                    game.getYearLaunch(), game.getStatus(), game.getNote()});
        }
    }

    private void showAddDialog() {
        GameDialog dialog = new GameDialog(this, "Cadastrar Jogo", null);
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            controller.addGame(dialog.getGame());
            refreshTable();
        }
    }

    private void showUpdateDialog() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um jogo para atualizar.");
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        String title = (String) tableModel.getValueAt(row, 1);
        String genre = (String) tableModel.getValueAt(row, 2);
        String platform = (String) tableModel.getValueAt(row, 3);
        int year = (int) tableModel.getValueAt(row, 4);
        String status = (String) tableModel.getValueAt(row, 5);
        int note = (int) tableModel.getValueAt(row, 6);
        Game game = new Game(id, title, genre, platform, year, status, note);
        GameDialog dialog = new GameDialog(this, "Atualizar Jogo", game);
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            controller.updateGame(dialog.getGame());
            refreshTable();
        }
    }

    private void showDeleteDialog() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um jogo para remover.");
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Deseja remover este jogo?", "Confirmação", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            controller.deleteGame(id);
            refreshTable();
        }
    }

    private void showReport(String by) {
        String report = controller.getReport(by);
        JOptionPane.showMessageDialog(this, report, "Relatório", JOptionPane.INFORMATION_MESSAGE);
    }
}
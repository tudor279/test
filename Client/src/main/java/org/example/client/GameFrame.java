package org.example.client;

import org.example.model.GameStateDto;
import org.example.model.LeaderboardEntryDto;
import org.example.model.Player;
import org.example.network.jsonprotocol.Response;
import org.example.network.jsonprotocol.ServicesJsonProxy;
import org.example.services.AppException;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class GameFrame extends JFrame {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final ServicesJsonProxy proxy;
    private final Player player;

    private final JLabel moneyLabel = new JLabel("Bani: -");
    private final JLabel positionLabel = new JLabel("Pozitie: -");
    private final JLabel roundLabel = new JLabel("Runda: 0/3");
    private final JLabel statusLabel = new JLabel("Apasati 'Incepe joc' pentru a porni.");
    private final JLabel lastRollLabel = new JLabel("");
    private final JPanel boardPanel = new JPanel(new GridLayout(1, 5, 8, 8));
    private final DefaultTableModel leaderboardModel = new DefaultTableModel(
            new String[]{"Loc", "Alias", "Data start", "Suma (lei)"}, 0);
    private final JTable leaderboardTable = new JTable(leaderboardModel);

    private JButton startButton;
    private JButton rollButton;
    private long currentGameId = -1;

    public GameFrame(ServicesJsonProxy proxy, Player player) {
        super("MutariMPP - " + player.getAlias());
        this.proxy = proxy;
        this.player = player;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        proxy.setPushListener(this::onLeaderboardPush);

        JPanel top = new JPanel(new GridLayout(4, 1, 4, 4));
        top.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        top.add(moneyLabel);
        top.add(positionLabel);
        top.add(roundLabel);
        top.add(statusLabel);
        top.add(lastRollLabel);

        boardPanel.setBorder(BorderFactory.createTitledBorder("Tabla (5 pozitii)"));
        for (int i = 0; i < 5; i++) {
            boardPanel.add(createPositionLabel("-"));
        }

        JPanel buttons = new JPanel(new FlowLayout());
        startButton = new JButton("Incepe joc");
        rollButton = new JButton("Genereaza numar (1-3)");
        rollButton.setEnabled(false);
        startButton.addActionListener(e -> startGame());
        rollButton.addActionListener(e -> rollDice());
        buttons.add(startButton);
        buttons.add(rollButton);

        leaderboardTable.setFillsViewportHeight(true);
        JScrollPane scroll = new JScrollPane(leaderboardTable);
        scroll.setBorder(BorderFactory.createTitledBorder("Clasament jocuri finalizate"));

        JPanel center = new JPanel(new BorderLayout(8, 8));
        center.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        center.add(boardPanel, BorderLayout.NORTH);
        center.add(buttons, BorderLayout.CENTER);
        center.add(scroll, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);

        loadLeaderboard();
        pack();
        setSize(700, 550);
        setLocationRelativeTo(null);
    }

    private JLabel createPositionLabel(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setOpaque(true);
        label.setBackground(new Color(230, 240, 255));
        label.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        label.setPreferredSize(new Dimension(100, 60));
        return label;
    }

    private void startGame() {
        try {
            GameStateDto state = proxy.startGame(player.getAlias());
            applyState(state);
            startButton.setEnabled(false);
            rollButton.setEnabled(!state.isFinished());
            statusLabel.setText("Joc pornit. Generati numarul (max 3 runde).");
        } catch (AppException | IOException ex) {
            showError(ex.getMessage());
        }
    }

    private void rollDice() {
        if (currentGameId < 0) {
            return;
        }
        try {
            GameStateDto state = proxy.roll(currentGameId, player.getAlias());
            applyState(state);
            lastRollLabel.setText("Ultima generare: " + state.getLastRoll()
                    + " | Schimbare bani runda: " + state.getLastRoundScore() + " lei");
            if (state.isFinished()) {
                rollButton.setEnabled(false);
                statusLabel.setText("Joc terminat! Suma finala: " + state.getMoney() + " lei");
                loadLeaderboard();
                showRankMessage();
            }
        } catch (AppException | IOException ex) {
            showError(ex.getMessage());
        }
    }

    private void applyState(GameStateDto state) {
        currentGameId = state.getGameId();
        moneyLabel.setText("Bani: " + state.getMoney() + " lei");
        positionLabel.setText("Pozitie curenta (de la start): " + state.getPosition());
        roundLabel.setText("Runda: " + state.getCurrentRound() + "/" + state.getMaxRounds());
        updateBoard(state.getConfigValues());
    }

    private void updateBoard(List<Integer> values) {
        boardPanel.removeAll();
        if (values == null) {
            for (int i = 0; i < 5; i++) {
                boardPanel.add(createPositionLabel("-"));
            }
        } else {
            for (int i = 0; i < values.size(); i++) {
                boardPanel.add(createPositionLabel("Poz " + (i + 1) + ": " + values.get(i) + " lei"));
            }
        }
        boardPanel.revalidate();
        boardPanel.repaint();
    }

    private void loadLeaderboard() {
        try {
            updateLeaderboardTable(proxy.getLeaderboard(player.getAlias()));
        } catch (AppException | IOException ex) {
            showError(ex.getMessage());
        }
    }

    private void onLeaderboardPush(Response response) {
        SwingUtilities.invokeLater(() -> updateLeaderboardTable(response.getLeaderboard()));
    }

    private void updateLeaderboardTable(List<LeaderboardEntryDto> entries) {
        leaderboardModel.setRowCount(0);
        if (entries == null) {
            return;
        }
        for (LeaderboardEntryDto entry : entries) {
            String time = entry.getStartTime() != null ? entry.getStartTime().format(TIME_FORMAT) : "-";
            leaderboardModel.addRow(new Object[]{
                    entry.getRank(),
                    entry.getAlias(),
                    time,
                    entry.getTotalMoney()
            });
        }
    }

    private void showRankMessage() {
        try {
            List<LeaderboardEntryDto> board = proxy.getLeaderboard(player.getAlias());
            int rank = board.stream()
                    .filter(e -> e.getGameId() == currentGameId)
                    .mapToInt(LeaderboardEntryDto::getRank)
                    .findFirst()
                    .orElse(-1);
            if (rank > 0) {
                JOptionPane.showMessageDialog(this,
                        "Pozitia dvs. in clasament: " + rank,
                        "Clasament",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (AppException | IOException ignored) {
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Eroare", JOptionPane.ERROR_MESSAGE);
    }
}

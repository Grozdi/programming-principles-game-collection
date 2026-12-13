import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.*;

/** Programming Principles coursework: Java Swing + JDBC + MS SQL Server. */
public class GameCollection extends JFrame {
    private static final long serialVersionUID = 1L;
    private final GameDatabase database;
    private final GameTableModel model = new GameTableModel();
    private final JTable table = new JTable(model);
    private final JLabel status = new JLabel("Use Database > Connection, then Data > Display / Refresh.");
    private final JButton add = new JButton("Add game");
    private final JButton delete = new JButton("Delete selected");
    private final JButton refresh = new JButton("Display / Refresh");
    private boolean busy;

    public GameCollection(GameDatabase database) {
        super("Game Collection - Kristian Kosev - 24180121");
        this.database = database;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setJMenuBar(createMenuBar());
        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        JLabel heading = new JLabel("GAME COLLECTION");
        heading.setFont(heading.getFont().deriveFont(20f));
        content.add(heading, BorderLayout.NORTH);
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.setRowHeight(26);
        table.getColumnModel().getColumn(0).setPreferredWidth(45);
        table.getColumnModel().getColumn(1).setPreferredWidth(260);
        content.add(new JScrollPane(table), BorderLayout.CENTER);
        JPanel bottom = new JPanel(new BorderLayout(8, 8));
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        buttons.add(add);
        buttons.add(Box.createHorizontalStrut(8));
        buttons.add(delete);
        buttons.add(Box.createHorizontalStrut(8));
        buttons.add(refresh);
        bottom.add(buttons, BorderLayout.NORTH);
        bottom.add(status, BorderLayout.SOUTH);
        content.add(bottom, BorderLayout.SOUTH);
        setContentPane(content);
        add.addActionListener(event -> showAddDialog());
        delete.addActionListener(event -> deleteSelected());
        refresh.addActionListener(event -> refreshTable());
        setSize(950, 560);
        setMinimumSize(new java.awt.Dimension(760, 420));
        setLocationRelativeTo(null);
    }

    private JMenuBar createMenuBar() {
        JMenuBar bar = new JMenuBar();
        JMenu file = new JMenu("File");
        JMenuItem exit = new JMenuItem("Exit");
        exit.addActionListener(event -> dispose());
        file.add(exit);
        bar.add(file);
        JMenu data = new JMenu("Data");
        JMenuItem create = new JMenuItem("Add game (INSERT)");
        create.addActionListener(event -> showAddDialog());
        data.add(create);
        JMenuItem display = new JMenuItem("Display / Refresh (SELECT)");
        display.addActionListener(event -> refreshTable());
        data.add(display);
        JMenuItem remove = new JMenuItem("Delete selected (DELETE)");
        remove.addActionListener(event -> deleteSelected());
        data.add(remove);
        bar.add(data);
        JMenu connection = new JMenu("Database");
        JMenuItem settings = new JMenuItem("Connection...");
        settings.addActionListener(event -> showConnectionDialog());
        connection.add(settings);
        JMenuItem setup = new JMenuItem("Create database / table");
        setup.addActionListener(event -> {
            if (busy) return;
            int choice = JOptionPane.showConfirmDialog(this,
                    "Create database '" + database.get("database", "GameCollection")
                    + "' and its games table if missing? Existing records are preserved.",
                    "Database setup", JOptionPane.OK_CANCEL_OPTION);
            if (choice == JOptionPane.OK_OPTION) {
                runTask(() -> { database.initializeDatabase(); return null; },
                        ignored -> { status.setText("Database ready."); refreshTable(); });
            }
        });
        connection.add(setup);
        bar.add(connection);
        JMenu help = new JMenu("Help");
        JMenuItem about = new JMenuItem("About...");
        about.addActionListener(event -> JOptionPane.showMessageDialog(this,
                "Project topic: Game Collection\nKristian Kosev\nFaculty number: 24180121",
                "About Game Collection", JOptionPane.INFORMATION_MESSAGE));
        help.add(about);
        bar.add(help);
        return bar;
    }

    private void refreshTable() {
        if (busy) return;
        runTask(() -> database.selectGames(), rows -> {
            model.setGames(rows);
            status.setText(rows.size() + " game(s) loaded from MS SQL Server.");
        });
    }

    private void showAddDialog() {
        if (busy) return;
        JTextField title = new JTextField(25);
        JTextField platform = new JTextField("PC");
        JTextField genre = new JTextField();
        JTextField year = new JTextField("2026");
        JTextField price = new JTextField("0.00");
        JPanel fields = new JPanel(new GridLayout(0, 2, 8, 10));
        fields.add(new JLabel("Title:")); fields.add(title);
        fields.add(new JLabel("Platform:")); fields.add(platform);
        fields.add(new JLabel("Genre:")); fields.add(genre);
        fields.add(new JLabel("Release year:")); fields.add(year);
        fields.add(new JLabel("Price (EUR):")); fields.add(price);
        while (JOptionPane.showConfirmDialog(this, fields, "Add game", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            try {
                final Game game = new Game(0, title.getText(), platform.getText(), genre.getText(),
                        Integer.parseInt(year.getText().trim()), new BigDecimal(price.getText().trim()));
                runTask(() -> { database.insertGame(game); return null; }, ignored -> {
                    status.setText("Game added.");
                    refreshTable();
                });
                return;
            } catch (NumberFormatException ex) {
                showError("Enter a whole number for the year and a decimal price, for example 29.99.");
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void deleteSelected() {
        if (busy) return;
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            showError("Select a game in the table first.");
            return;
        }
        // Convert after sorting so the correct database ID is deleted.
        final Game game = model.getGame(table.convertRowIndexToModel(viewRow));
        int choice = JOptionPane.showConfirmDialog(this, "Delete '" + game.title + "' (ID " + game.id + ")?",
                "Delete game", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            runTask(() -> database.deleteGame(game.id), removed -> {
                status.setText(removed ? "Game deleted." : "This game was already removed.");
                refreshTable();
            });
        }
    }

    private void showConnectionDialog() {
        if (busy) return;
        JTextField host = new JTextField(database.get("host", "localhost"), 22);
        JTextField port = new JTextField(database.get("port", "1433"));
        JTextField name = new JTextField(database.get("database", "GameCollection"));
        JTextField user = new JTextField(database.get("user", "sa"));
        JPasswordField password = new JPasswordField();
        JCheckBox windowsAuthentication = new JCheckBox("Use my Windows account",
                Boolean.parseBoolean(database.get("integratedSecurity", "false")));
        Runnable updateAuthenticationFields = () -> {
            user.setEnabled(!windowsAuthentication.isSelected());
            password.setEnabled(!windowsAuthentication.isSelected());
        };
        windowsAuthentication.addActionListener(event -> updateAuthenticationFields.run());
        updateAuthenticationFields.run();
        JPanel fields = new JPanel(new GridLayout(0, 2, 8, 10));
        fields.add(new JLabel("Server host:")); fields.add(host);
        fields.add(new JLabel("TCP port:")); fields.add(port);
        fields.add(new JLabel("Database:")); fields.add(name);
        fields.add(new JLabel("Authentication:")); fields.add(windowsAuthentication);
        fields.add(new JLabel("SQL Server user:")); fields.add(user);
        fields.add(new JLabel("Password (this session):")); fields.add(password);
        while (JOptionPane.showConfirmDialog(this, fields, "Database connection", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            char[] secret = password.getPassword();
            try {
                database.configure(host.getText().trim(), port.getText().trim(), name.getText().trim(),
                        user.getText().trim(), new String(secret), windowsAuthentication.isSelected());
                model.setGames(java.util.Collections.<Game>emptyList());
                status.setText("Connection configured. Create the database/table or select Display / Refresh.");
                return;
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
            } finally {
                java.util.Arrays.fill(secret, '\0');
            }
        }
    }

    /** Run SQL off the Swing event thread so a connection timeout never freezes the UI. */
    private <T> void runTask(Callable<T> action, Consumer<T> success) {
        if (busy) return;
        busy = true;
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        add.setEnabled(false); delete.setEnabled(false); refresh.setEnabled(false);
        status.setText("Working...");
        new SwingWorker<T, Void>() {
            protected T doInBackground() throws Exception { return action.call(); }
            protected void done() {
                busy = false;
                setCursor(Cursor.getDefaultCursor());
                add.setEnabled(true); delete.setEnabled(true); refresh.setEnabled(true);
                try {
                    T value = get();
                    success.accept(value);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    status.setText("Operation interrupted.");
                } catch (ExecutionException ex) {
                    status.setText("Database operation failed.");
                    showError("Database operation failed. Check Database > Connection and SQL Server setup.\n\n"
                            + ex.getCause().getMessage());
                }
            }
        }.execute();
    }

    private void showError(String message) {
        JTextArea text = new JTextArea(message, 7, 58);
        text.setEditable(false);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        text.setCaretPosition(0);
        JOptionPane.showMessageDialog(this, new JScrollPane(text),
                "Game Collection", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
                new GameCollection(new GameDatabase()).setVisible(true);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null,
                        "Cannot start. Run from the project folder using run.bat.\n" + ex.getMessage(),
                        "Game Collection", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}

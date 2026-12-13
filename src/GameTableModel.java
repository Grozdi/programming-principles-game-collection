import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;

/** Read-only table: changes must go through the database operations. */
public class GameTableModel extends AbstractTableModel {
    private static final long serialVersionUID = 1L;
    private final String[] columns = {"ID", "Title", "Platform", "Genre", "Release year", "Price (EUR)"};
    private List<Game> games = new ArrayList<Game>();

    public void setGames(List<Game> games) {
        this.games = new ArrayList<Game>(games);
        fireTableDataChanged();
    }

    public Game getGame(int row) { return games.get(row); }
    public int getRowCount() { return games.size(); }
    public int getColumnCount() { return columns.length; }
    public String getColumnName(int column) { return columns[column]; }
    public boolean isCellEditable(int row, int column) { return false; }

    public Class<?> getColumnClass(int column) {
        if (column == 0 || column == 4) return Integer.class;
        if (column == 5) return BigDecimal.class;
        return String.class;
    }

    public Object getValueAt(int row, int column) {
        Game game = games.get(row);
        switch (column) {
            case 0: return game.id;
            case 1: return game.title;
            case 2: return game.platform;
            case 3: return game.genre;
            case 4: return game.releaseYear;
            case 5: return game.price;
            default: throw new IndexOutOfBoundsException("Unknown column");
        }
    }
}

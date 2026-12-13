import java.math.BigDecimal;
import java.math.RoundingMode;

/** One row of the games table. */
public class Game {
    final int id;
    final String title;
    final String platform;
    final String genre;
    final int releaseYear;
    final BigDecimal price;

    public Game(int id, String title, String platform, String genre,
                int releaseYear, BigDecimal price) {
        this.id = id;
        this.title = required(title, "Title", 150);
        this.platform = required(platform, "Platform", 50);
        this.genre = required(genre, "Genre", 50);
        if (releaseYear < 1970 || releaseYear > 2100) {
            throw new IllegalArgumentException("Release year must be between 1970 and 2100.");
        }
        this.releaseYear = releaseYear;
        if (price == null || price.signum() < 0 || price.compareTo(new BigDecimal("999999.99")) > 0) {
            throw new IllegalArgumentException("Price must be between 0 and 999999.99.");
        }
        try {
            this.price = price.setScale(2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException ex) {
            throw new IllegalArgumentException("Price must have at most two decimal places.");
        }
    }

    private static String required(String value, String label, int limit) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(label + " is required.");
        }
        value = value.trim();
        if (value.length() > limit) {
            throw new IllegalArgumentException(label + " must be at most " + limit + " characters.");
        }
        return value;
    }
}

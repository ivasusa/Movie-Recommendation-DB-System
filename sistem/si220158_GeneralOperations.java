package sistem;

import rs.ac.bg.etf.sab.operations.GeneralOperations;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class si220158_GeneralOperations implements GeneralOperations {
    @Override
    public void eraseAll() {
        try (Connection conn = DB.getInstance().getConnection();
             Statement stmt = conn.createStatement()) {

            conn.setAutoCommit(false);

            stmt.executeUpdate("DELETE FROM Ratings");
            stmt.executeUpdate("DELETE FROM WatchlistMovies");
            stmt.executeUpdate("DELETE FROM Watchlists");
            stmt.executeUpdate("DELETE FROM MovieTags");
            stmt.executeUpdate("DELETE FROM MovieGenres");
            stmt.executeUpdate("DELETE FROM Movies");
            stmt.executeUpdate("DELETE FROM Tags");
            stmt.executeUpdate("DELETE FROM Genres");
            stmt.executeUpdate("DELETE FROM Users");

            conn.commit();
        } catch (SQLException _) {
        }

    }
}

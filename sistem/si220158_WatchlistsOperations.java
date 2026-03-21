package sistem;

import rs.ac.bg.etf.sab.operations.WatchlistsOperations;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class si220158_WatchlistsOperations implements WatchlistsOperations {

    @Override
    public boolean addMovieToWatchlist(Integer userId, Integer movieId) {
        String selectWatchlist = "SELECT Id FROM Watchlists WHERE UserId = ?";
        String insertWatchlist = "INSERT INTO Watchlists (UserId, Name) VALUES (?, 'Default')";
        String checkMovie = "SELECT 1 FROM WatchlistMovies WHERE WatchlistId = ? AND MovieId = ?";
        String insertMovie = "INSERT INTO WatchlistMovies (WatchlistId, MovieId) VALUES (?, ?)";

        try (Connection conn = DB.getInstance().getConnection()) {
            conn.setAutoCommit(false);

            Integer watchlistId = null;
            try (PreparedStatement ps = conn.prepareStatement(selectWatchlist)) {
                ps.setInt(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        watchlistId = rs.getInt("Id");
                    }
                }
            }
            if (watchlistId == null) {
                try (PreparedStatement ps = conn.prepareStatement(insertWatchlist, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, userId);
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) watchlistId = rs.getInt(1);
                    }
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(checkMovie)) {
                ps.setInt(1, watchlistId);
                ps.setInt(2, movieId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) return false;
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(insertMovie)) {
                ps.setInt(1, watchlistId);
                ps.setInt(2, movieId);
                int affected = ps.executeUpdate();
                conn.commit();
                return affected > 0;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean removeMovieFromWatchlist(Integer userId, Integer movieId) {
        String sql = "DELETE wm FROM WatchlistMovies wm JOIN Watchlists w ON wm.WatchlistId = w.Id WHERE w.UserId = ? AND wm.MovieId = ?";
        try (Connection conn = DB.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, movieId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean isMovieInWatchlist(Integer userId, Integer movieId) {
        String sql = "SELECT 1 FROM WatchlistMovies wm JOIN Watchlists w ON wm.WatchlistId = w.Id WHERE w.UserId = ? AND wm.MovieId = ?";
        try (Connection conn = DB.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, movieId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public List<Integer> getMoviesInWatchlist(Integer userId) {
        String sql = "SELECT wm.MovieId FROM WatchlistMovies wm JOIN Watchlists w ON wm.WatchlistId = w.Id WHERE w.UserId = ?";
        List<Integer> movies = new ArrayList<>();
        try (Connection conn = DB.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    movies.add(rs.getInt("MovieId"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return movies;
    }

    @Override
    public List<Integer> getUsersWithMovieInWatchlist(Integer movieId) {
        String sql = "SELECT DISTINCT w.UserId FROM WatchlistMovies wm JOIN Watchlists w ON wm.WatchlistId = w.Id WHERE wm.MovieId = ?";
        List<Integer> users = new ArrayList<>();
        try (Connection conn = DB.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, movieId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    users.add(rs.getInt("UserId"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return users;
    }
}

package sistem;

import rs.ac.bg.etf.sab.operations.RatingsOperations;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class si220158_RatingsOperations implements RatingsOperations {

    @Override
    public boolean addRating(Integer userId, Integer movieId, Integer score) {
        String checkSql = "SELECT 1 FROM Ratings WHERE UserId = ? AND MovieId = ?";
        String insertSql = "INSERT INTO Ratings (UserId, MovieId, Rating) VALUES (?, ?, ?)";

        try (Connection conn = DB.getInstance().getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {

            checkStmt.setInt(1, userId);
            checkStmt.setInt(2, movieId);

            try (ResultSet rs = checkStmt.executeQuery()) {
                if (rs.next()) return false;
            }

            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                insertStmt.setInt(1, userId);
                insertStmt.setInt(2, movieId);
                insertStmt.setInt(3, score);
                int affected = insertStmt.executeUpdate();

                if (affected > 0) {
                    try (PreparedStatement rewardStmt = conn.prepareStatement(
                            "EXEC SP_REWARD_USER_ @UserId = ?, @MovieId = ?")) {
                        rewardStmt.setInt(1, userId);
                        rewardStmt.setInt(2, movieId);
                        rewardStmt.executeUpdate();
                    }
                }

                return affected > 0;
            }

        } catch (SQLException e) {
        }
        return false;
    }

    @Override
    public boolean updateRating(Integer userId, Integer movieId, Integer newScore) {
        String updateSql = "UPDATE Ratings SET Rating = ? WHERE UserId = ? AND MovieId = ?";

        try (Connection conn = DB.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(updateSql)) {

            stmt.setInt(1, newScore);
            stmt.setInt(2, userId);
            stmt.setInt(3, movieId);
            int affected = stmt.executeUpdate();

            if (affected > 0) {
                try (PreparedStatement rewardStmt = conn.prepareStatement(
                        "EXEC SP_REWARD_USER_ @UserId = ?, @MovieId = ?")) {
                    rewardStmt.setInt(1, userId);
                    rewardStmt.setInt(2, movieId);
                    rewardStmt.executeUpdate();
                }
            }

            return affected > 0;

        } catch (SQLException e) {
        }
        return false;
    }

    @Override
    public boolean removeRating(Integer userId, Integer movieId) {
        String deleteSql = "DELETE FROM Ratings WHERE UserId = ? AND MovieId = ?";

        try (Connection conn = DB.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(deleteSql)) {

            stmt.setInt(1, userId);
            stmt.setInt(2, movieId);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
        }
        return false;
    }

    @Override
    public Integer getRating(Integer userId, Integer movieId) {
        String sql = "SELECT Rating FROM Ratings WHERE UserId = ? AND MovieId = ?";

        try (Connection conn = DB.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            stmt.setInt(2, movieId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("Rating");
                }
            }

        } catch (SQLException e) {
        }
        return null;
    }

    @Override
    public List<Integer> getRatedMoviesByUser(Integer userId) {
        List<Integer> movies = new ArrayList<>();
        String sql = "SELECT MovieId FROM Ratings WHERE UserId = ?";

        try (Connection conn = DB.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    movies.add(rs.getInt("MovieId"));
                }
            }

        } catch (SQLException e) {
        }
        return movies;
    }

    @Override
    public List<Integer> getUsersWhoRatedMovie(Integer movieId) {
        List<Integer> users = new ArrayList<>();
        String sql = "SELECT UserId FROM Ratings WHERE MovieId = ?";

        try (Connection conn = DB.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, movieId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    users.add(rs.getInt("UserId"));
                }
            }

        } catch (SQLException e) {
        }
        return users;
    }
}

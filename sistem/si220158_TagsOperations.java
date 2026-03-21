package sistem;

import rs.ac.bg.etf.sab.operations.TagsOperations;

import java.sql.*;
import java.util.List;

public class si220158_TagsOperations implements TagsOperations {
    @Override
    public Integer addTag(Integer movieId, String tag) {
        if (movieId == null || tag == null || tag.isEmpty()) return null;


        String checkMovieSql = "SELECT Id FROM Movies WHERE Id = ?";
        String checkTagSql = "SELECT Id FROM Tags WHERE Name = ?";
        String insertTagSql = "INSERT INTO Tags (Name) VALUES (?)";
        String checkMovieTagSql = "SELECT * FROM MovieTags WHERE MovieId = ? AND TagId = ?";
        String insertMovieTagSql = "INSERT INTO MovieTags (MovieId, TagId) VALUES (?, ?)";

        try (Connection conn = DB.getInstance().getConnection()) {

            try (PreparedStatement checkMovieStmt = conn.prepareStatement(checkMovieSql)) {
                checkMovieStmt.setInt(1, movieId);
                try (ResultSet rs = checkMovieStmt.executeQuery()) {
                    if (!rs.next()) return null;
                }
            }

            int tagId;
            try (PreparedStatement checkTagStmt = conn.prepareStatement(checkTagSql)) {
                checkTagStmt.setString(1, tag);
                try (ResultSet rs = checkTagStmt.executeQuery()) {
                    if (rs.next()) {
                        tagId = rs.getInt("Id");
                    } else {
                        try (PreparedStatement insertTagStmt = conn.prepareStatement(insertTagSql, Statement.RETURN_GENERATED_KEYS)) {
                            insertTagStmt.setString(1, tag);
                            int affected = insertTagStmt.executeUpdate();
                            if (affected == 0) return null;
                            try (ResultSet keys = insertTagStmt.getGeneratedKeys()) {
                                if (keys.next()) {
                                    tagId = keys.getInt(1);
                                } else return null;
                            }
                        }
                    }
                }
            }

            try (PreparedStatement checkMovieTagStmt = conn.prepareStatement(checkMovieTagSql)) {
                checkMovieTagStmt.setInt(1, movieId);
                checkMovieTagStmt.setInt(2, tagId);
                try (ResultSet rs = checkMovieTagStmt.executeQuery()) {
                    if (rs.next()) return null;
                }
            }

            try (PreparedStatement insertMovieTagStmt = conn.prepareStatement(insertMovieTagSql)) {
                insertMovieTagStmt.setInt(1, movieId);
                insertMovieTagStmt.setInt(2, tagId);
                int affected = insertMovieTagStmt.executeUpdate();
                if (affected == 0) return null;
            }

            return movieId;

        } catch (SQLException e) {
        }

        return null;
    }


    @Override
    public Integer removeTag(Integer movieId, String tag) {
        if (movieId == null || tag == null || tag.isEmpty()) return null;

        String getTagSql = "SELECT Id FROM Tags WHERE Name = ?";
        String checkMovieTagSql = "SELECT * FROM MovieTags WHERE MovieId = ? AND TagId = ?";
        String deleteMovieTagSql = "DELETE FROM MovieTags WHERE MovieId = ? AND TagId = ?";

        try (Connection conn = DB.getInstance().getConnection()) {

            int tagId;
            try (PreparedStatement getTagStmt = conn.prepareStatement(getTagSql)) {
                getTagStmt.setString(1, tag);
                try (ResultSet rs = getTagStmt.executeQuery()) {
                    if (rs.next()) {
                        tagId = rs.getInt("Id");
                    } else {
                        return null;
                    }
                }
            }
            try (PreparedStatement checkMovieTagStmt = conn.prepareStatement(checkMovieTagSql)) {
                checkMovieTagStmt.setInt(1, movieId);
                checkMovieTagStmt.setInt(2, tagId);
                try (ResultSet rs = checkMovieTagStmt.executeQuery()) {
                    if (!rs.next()) return null;
                }
            }

            try (PreparedStatement deleteMovieTagStmt = conn.prepareStatement(deleteMovieTagSql)) {
                deleteMovieTagStmt.setInt(1, movieId);
                deleteMovieTagStmt.setInt(2, tagId);
                int affected = deleteMovieTagStmt.executeUpdate();
                if (affected == 0) return null;
            }

            return movieId;

        } catch (SQLException e) {
        }

        return null;
    }


    @Override
    public int removeAllTagsForMovie(Integer movieId) {
        if (movieId == null) return 0;

        String deleteSql = "DELETE FROM MovieTags WHERE MovieId = ?";

        try (Connection conn = DB.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(deleteSql)) {

            stmt.setInt(1, movieId);
            return stmt.executeUpdate();

        } catch (SQLException e) {
        }

        return 0;
    }


    @Override
    public boolean hasTag(Integer movieId, String tag) {
        if (movieId == null || tag == null || tag.isEmpty()) return false;

        String sql = "SELECT 1 FROM MovieTags mt " +
                "JOIN Tags t ON mt.TagId = t.Id " +
                "WHERE mt.MovieId = ? AND t.Name = ?";

        try (Connection conn = DB.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, movieId);
            stmt.setString(2, tag);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
        }

        return false;
    }


    @Override
    public List<String> getTagsForMovie(Integer movieId) {
        if (movieId == null) return List.of();

        String sql = "SELECT t.Name FROM Tags t " +
                "JOIN MovieTags mt ON t.Id = mt.TagId " +
                "WHERE mt.MovieId = ?";

        try (Connection conn = DB.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, movieId);

            try (ResultSet rs = stmt.executeQuery()) {
                List<String> tags = new java.util.ArrayList<>();
                while (rs.next()) {
                    tags.add(rs.getString("Name"));
                }
                return tags;
            }

        } catch (SQLException e) {
        }

        return List.of();
    }


    @Override
    public List<Integer> getMovieIdsByTag(String tag) {
        if (tag == null || tag.isEmpty()) return List.of();

        String sql = "SELECT mt.MovieId FROM MovieTags mt " +
                "JOIN Tags t ON mt.TagId = t.Id " +
                "WHERE t.Name = ?";

        try (Connection conn = DB.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, tag);

            try (ResultSet rs = stmt.executeQuery()) {
                List<Integer> movieIds = new java.util.ArrayList<>();
                while (rs.next()) {
                    movieIds.add(rs.getInt("MovieId"));
                }
                return movieIds;
            }

        } catch (SQLException e) {
        }

        return List.of();
    }


    @Override
    public List<String> getAllTags() {
        String sql = "SELECT DISTINCT Name FROM Tags";

        try (Connection conn = DB.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            List<String> tags = new java.util.ArrayList<>();
            while (rs.next()) {
                tags.add(rs.getString("Name"));
            }
            return tags;

        } catch (SQLException e) {
        }

        return List.of();
    }

}

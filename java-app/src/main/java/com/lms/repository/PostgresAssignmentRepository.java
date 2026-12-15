package com.lms.repository;

import com.lms.model.Assignment;

import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** PostgreSQL implementation using plain JDBC and prepared statements. */
public class PostgresAssignmentRepository implements AssignmentRepository {
    private final String url;
    private final String user;
    private final String password;

    public PostgresAssignmentRepository(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
        // Fail fast if the database is not reachable
        try (Connection ignored = connect()) {
            // connection test only
        } catch (SQLException e) {
            throw new RepositoryException("Cannot connect to PostgreSQL: " + e.getMessage(), e);
        }
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    @Override
    public Assignment save(Assignment a) {
        String sql = "INSERT INTO assignments (title, description, course, due_date, max_points) "
                   + "VALUES (?, ?, ?, ?, ?) RETURNING id";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, a.getTitle());
            ps.setString(2, a.getDescription());
            ps.setString(3, a.getCourse());
            ps.setDate(4, Date.valueOf(a.getDueDate()));
            ps.setInt(5, a.getMaxPoints());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                a.setId(String.valueOf(rs.getInt("id")));
            }
            return a;
        } catch (SQLException e) {
            throw new RepositoryException("Cannot save assignment: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Assignment> findById(String id) {
        Integer numericId = parseId(id);
        if (numericId == null) return Optional.empty();
        String sql = "SELECT * FROM assignments WHERE id = ?";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, numericId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RepositoryException("Cannot read assignment: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Assignment> findAll() {
        List<Assignment> result = new ArrayList<>();
        try (Connection c = connect(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM assignments ORDER BY id")) {
            while (rs.next()) result.add(map(rs));
            return result;
        } catch (SQLException e) {
            throw new RepositoryException("Cannot list assignments: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean update(Assignment a) {
        Integer numericId = parseId(a.getId());
        if (numericId == null) return false;
        String sql = "UPDATE assignments SET title = ?, description = ?, course = ?, due_date = ?, max_points = ? "
                   + "WHERE id = ?";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, a.getTitle());
            ps.setString(2, a.getDescription());
            ps.setString(3, a.getCourse());
            ps.setDate(4, Date.valueOf(a.getDueDate()));
            ps.setInt(5, a.getMaxPoints());
            ps.setInt(6, numericId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RepositoryException("Cannot update assignment: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deleteById(String id) {
        Integer numericId = parseId(id);
        if (numericId == null) return false;
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement("DELETE FROM assignments WHERE id = ?")) {
            ps.setInt(1, numericId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RepositoryException("Cannot delete assignment: " + e.getMessage(), e);
        }
    }

    @Override
    public String getStorageName() { return "PostgreSQL"; }

    /** Converts a database row into a domain object. */
    private Assignment map(ResultSet rs) throws SQLException {
        return new Assignment(
                String.valueOf(rs.getInt("id")),
                rs.getString("title"),
                rs.getString("description"),
                rs.getString("course"),
                rs.getDate("due_date").toLocalDate(),
                rs.getInt("max_points"));
    }

    private Integer parseId(String id) {
        try {
            return Integer.valueOf(id.trim());
        } catch (NumberFormatException | NullPointerException e) {
            return null;
        }
    }
}

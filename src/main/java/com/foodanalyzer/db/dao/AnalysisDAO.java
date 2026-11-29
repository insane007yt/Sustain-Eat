package com.foodanalyzer.db.dao;

import com.foodanalyzer.db.DBManager;
import com.foodanalyzer.model.Analysis;
import com.foodanalyzer.model.IngredientClassification;
import com.foodanalyzer.model.InputType;
import com.foodanalyzer.model.Verdict;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class AnalysisDAO {
    private final DBManager dbManager = DBManager.getInstance();
    private final Gson gson = new Gson();

    public Long save(Analysis analysis) {
        String sql = "INSERT INTO analyses (timestamp, input_type, product_name, raw_input, normalized_ingredients, classified_ingredients, harmful_count, moderate_count, safe_count, total_count, health_score, verdict, gemini_response, image_path, user_note) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = this.dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setTimestamp(1, Timestamp.valueOf(analysis.getTimestamp()));
            ps.setString(2, analysis.getInputType().getValue());
            ps.setString(3, analysis.getProductName());
            ps.setString(4, analysis.getRawInput());
            ps.setString(5, this.gson.toJson(analysis.getNormalizedIngredients()));
            ps.setString(6, this.gson.toJson(analysis.getClassifiedIngredients()));
            ps.setInt(7, analysis.getHarmfulCount());
            ps.setInt(8, analysis.getModerateCount());
            ps.setInt(9, analysis.getSafeCount());
            ps.setInt(10, analysis.getTotalCount());
            ps.setBigDecimal(11, analysis.getHealthScore());
            ps.setString(12, analysis.getVerdict().getValue());
            ps.setString(13, analysis.getGeminiResponse());
            ps.setString(14, analysis.getImagePath());
            ps.setString(15, analysis.getUserNote());
            if (ps.executeUpdate() == 0) {
                return null;
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    long id = keys.getLong(1);
                    analysis.setId(id);
                    return id;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error saving analysis: " + e.getMessage());
        }
        return null;
    }

    public Analysis findById(Long id) {
        String sql = "SELECT * FROM analyses WHERE id = ?";
        try (Connection conn = this.dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? this.mapResultSetToAnalysis(rs) : null;
            }
        } catch (SQLException e) {
            System.err.println("Error finding analysis by id: " + e.getMessage());
            return null;
        }
    }

    public List<Analysis> findAll(int limit) {
        String sql = "SELECT * FROM analyses ORDER BY timestamp DESC LIMIT ?";
        List<Analysis> analyses = new ArrayList<>();
        try (Connection conn = this.dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    analyses.add(this.mapResultSetToAnalysis(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding all analyses: " + e.getMessage());
        }
        return analyses;
    }

    public List<Analysis> findRecent(int days, int limit) {
        String sql = "SELECT * FROM analyses WHERE timestamp >= DATE_SUB(NOW(), INTERVAL ? DAY) ORDER BY timestamp DESC LIMIT ?";
        List<Analysis> analyses = new ArrayList<>();
        try (Connection conn = this.dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, days);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    analyses.add(this.mapResultSetToAnalysis(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding recent analyses: " + e.getMessage());
        }
        return analyses;
    }

    public List<Analysis> searchByProductName(String searchTerm, int limit) {
        String sql = "SELECT * FROM analyses WHERE product_name LIKE ? ORDER BY timestamp DESC LIMIT ?";
        List<Analysis> analyses = new ArrayList<>();
        try (Connection conn = this.dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + searchTerm + "%");
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    analyses.add(this.mapResultSetToAnalysis(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error searching analyses: " + e.getMessage());
        }
        return analyses;
    }

    public List<Analysis> findByVerdict(Verdict verdict, int limit) {
        String sql = "SELECT * FROM analyses WHERE verdict = ? ORDER BY timestamp DESC LIMIT ?";
        List<Analysis> analyses = new ArrayList<>();
        try (Connection conn = this.dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, verdict.getValue());
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    analyses.add(this.mapResultSetToAnalysis(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding analyses by verdict: " + e.getMessage());
        }
        return analyses;
    }

    public boolean update(Analysis analysis) {
        String sql = "UPDATE analyses SET product_name = ?, user_note = ? WHERE id = ?";
        try (Connection conn = this.dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, analysis.getProductName());
            ps.setString(2, analysis.getUserNote());
            ps.setLong(3, analysis.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating analysis: " + e.getMessage());
            return false;
        }
    }

    public boolean delete(Long id) {
        String sql = "DELETE FROM analyses WHERE id = ?";
        try (Connection conn = this.dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting analysis: " + e.getMessage());
            return false;
        }
    }

    public int getTotalCount() {
        String sql = "SELECT COUNT(*) FROM analyses";
        try (Connection conn = this.dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            System.err.println("Error getting total count: " + e.getMessage());
            return 0;
        }
    }

    private Analysis mapResultSetToAnalysis(ResultSet rs) throws SQLException {
        Analysis analysis = new Analysis();
        analysis.setId(rs.getLong("id"));
        Timestamp timestamp = rs.getTimestamp("timestamp");
        if (timestamp != null) {
            analysis.setTimestamp(timestamp.toLocalDateTime());
        }
        analysis.setInputType(InputType.fromString(rs.getString("input_type")));
        analysis.setProductName(rs.getString("product_name"));
        analysis.setRawInput(rs.getString("raw_input"));
        String normalizedJson = rs.getString("normalized_ingredients");
        if (normalizedJson != null) {
            List<String> normalized = this.gson.fromJson(normalizedJson, new TypeToken<List<String>>() {}.getType());
            analysis.setNormalizedIngredients(normalized);
        }
        String classifiedJson = rs.getString("classified_ingredients");
        if (classifiedJson != null) {
            List<IngredientClassification> classified = this.gson.fromJson(
                    classifiedJson, new TypeToken<List<IngredientClassification>>() {}.getType());
            analysis.setClassifiedIngredients(classified);
        }
        analysis.setHarmfulCount(rs.getInt("harmful_count"));
        analysis.setModerateCount(rs.getInt("moderate_count"));
        analysis.setSafeCount(rs.getInt("safe_count"));
        analysis.setTotalCount(rs.getInt("total_count"));
        analysis.setHealthScore(rs.getBigDecimal("health_score"));
        analysis.setVerdict(Verdict.fromString(rs.getString("verdict")));
        analysis.setGeminiResponse(rs.getString("gemini_response"));
        analysis.setImagePath(rs.getString("image_path"));
        analysis.setUserNote(rs.getString("user_note"));
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            analysis.setCreatedAt(createdAt.toLocalDateTime());
        }
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            analysis.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        return analysis;
    }
}

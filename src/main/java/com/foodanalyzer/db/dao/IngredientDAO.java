package com.foodanalyzer.db.dao;

import com.foodanalyzer.db.DBManager;
import com.foodanalyzer.model.Ingredient;
import com.foodanalyzer.model.RiskLevel;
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

public class IngredientDAO {
    private final DBManager dbManager = DBManager.getInstance();
    private final Gson gson = new Gson();

    public Ingredient findByName(String name) {
        String sql = "SELECT * FROM ingredients WHERE canonical_name = ? AND is_active = TRUE LIMIT 1";
        try (Connection conn = this.dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? this.mapResultSetToIngredient(rs) : null;
            }
        } catch (SQLException e) {
            System.err.println("Error finding ingredient by name: " + e.getMessage());
            return null;
        }
    }

    public Ingredient findBySynonym(String synonym) {
        String sql = "SELECT * FROM ingredients WHERE is_active = TRUE";
        try (Connection conn = this.dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Ingredient ingredient = this.mapResultSetToIngredient(rs);
                for (String candidate : ingredient.getSynonyms()) {
                    if (candidate != null && candidate.equalsIgnoreCase(synonym)) {
                        return ingredient;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding ingredient by synonym: " + e.getMessage());
        }
        return null;
    }

    public List<Ingredient> findAll() {
        String sql = "SELECT * FROM ingredients WHERE is_active = TRUE ORDER BY canonical_name";
        List<Ingredient> ingredients = new ArrayList<>();
        try (Connection conn = this.dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ingredients.add(this.mapResultSetToIngredient(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding all ingredients: " + e.getMessage());
        }
        return ingredients;
    }

    public List<Ingredient> findByRiskLevel(RiskLevel riskLevel) {
        String sql = "SELECT * FROM ingredients WHERE risk_level = ? AND is_active = TRUE ORDER BY canonical_name";
        List<Ingredient> ingredients = new ArrayList<>();
        try (Connection conn = this.dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, riskLevel.getValue());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ingredients.add(this.mapResultSetToIngredient(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding ingredients by risk level: " + e.getMessage());
        }
        return ingredients;
    }

    public Long insert(Ingredient ingredient) {
        String sql = "INSERT INTO ingredients (canonical_name, synonyms, risk_level, category, notes, scientific_name, common_uses, health_effects) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = this.dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, ingredient.getCanonicalName());
            ps.setString(2, this.gson.toJson(ingredient.getSynonyms()));
            ps.setString(3, ingredient.getRiskLevel().getValue());
            ps.setString(4, ingredient.getCategory());
            ps.setString(5, ingredient.getNotes());
            ps.setString(6, ingredient.getScientificName());
            ps.setString(7, ingredient.getCommonUses());
            ps.setString(8, ingredient.getHealthEffects());
            if (ps.executeUpdate() == 0) {
                return null;
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    long id = keys.getLong(1);
                    ingredient.setId(id);
                    return id;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error inserting ingredient: " + e.getMessage());
        }
        return null;
    }

    public boolean update(Ingredient ingredient) {
        String sql = "UPDATE ingredients SET canonical_name = ?, synonyms = ?, risk_level = ?, category = ?, notes = ?, scientific_name = ?, common_uses = ?, health_effects = ? WHERE id = ?";
        try (Connection conn = this.dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ingredient.getCanonicalName());
            ps.setString(2, this.gson.toJson(ingredient.getSynonyms()));
            ps.setString(3, ingredient.getRiskLevel().getValue());
            ps.setString(4, ingredient.getCategory());
            ps.setString(5, ingredient.getNotes());
            ps.setString(6, ingredient.getScientificName());
            ps.setString(7, ingredient.getCommonUses());
            ps.setString(8, ingredient.getHealthEffects());
            ps.setLong(9, ingredient.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating ingredient: " + e.getMessage());
            return false;
        }
    }

    public boolean deactivate(Long id) {
        String sql = "UPDATE ingredients SET is_active = FALSE WHERE id = ?";
        try (Connection conn = this.dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deactivating ingredient: " + e.getMessage());
            return false;
        }
    }

    private Ingredient mapResultSetToIngredient(ResultSet rs) throws SQLException {
        Ingredient ingredient = new Ingredient();
        ingredient.setId(rs.getLong("id"));
        ingredient.setCanonicalName(rs.getString("canonical_name"));
        String synonymsJson = rs.getString("synonyms");
        if (synonymsJson != null) {
            List<String> synonyms = this.gson.fromJson(synonymsJson, new TypeToken<List<String>>() {}.getType());
            ingredient.setSynonyms(synonyms);
        }
        ingredient.setRiskLevel(RiskLevel.fromString(rs.getString("risk_level")));
        ingredient.setCategory(rs.getString("category"));
        ingredient.setNotes(rs.getString("notes"));
        ingredient.setScientificName(rs.getString("scientific_name"));
        ingredient.setCommonUses(rs.getString("common_uses"));
        ingredient.setHealthEffects(rs.getString("health_effects"));
        ingredient.setActive(rs.getBoolean("is_active"));
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            ingredient.setCreatedAt(createdAt.toLocalDateTime());
        }
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            ingredient.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        return ingredient;
    }
}

package com.foodanalyzer.db.dao;

import com.foodanalyzer.db.DBManager;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class ConfigDAO {
    private final DBManager dbManager = DBManager.getInstance();

    public String getValue(String key, String defaultValue) {
        String sql = "SELECT config_value FROM app_config WHERE config_key = ?";
        try (Connection conn = this.dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, key);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("config_value") : defaultValue;
            }
        } catch (SQLException e) {
            System.err.println("Error getting config value: " + e.getMessage());
            return defaultValue;
        }
    }

    public boolean setValue(String key, String value) {
        String sql = "INSERT INTO app_config (config_key, config_value) VALUES (?, ?) ON DUPLICATE KEY UPDATE config_value = ?";
        try (Connection conn = this.dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, key);
            ps.setString(2, value);
            ps.setString(3, value);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error setting config value: " + e.getMessage());
            return false;
        }
    }

    public Map<String, String> getAll() {
        Map<String, String> config = new HashMap<>();
        String sql = "SELECT config_key, config_value FROM app_config";
        try (Connection conn = this.dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                config.put(rs.getString("config_key"), rs.getString("config_value"));
            }
        } catch (SQLException e) {
            System.err.println("Error getting all config: " + e.getMessage());
        }
        return config;
    }

    public double getDouble(String key, double defaultValue) {
        try {
            return Double.parseDouble(this.getValue(key, String.valueOf(defaultValue)));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public int getInt(String key, int defaultValue) {
        try {
            return Integer.parseInt(this.getValue(key, String.valueOf(defaultValue)));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public boolean getBoolean(String key, boolean defaultValue) {
        String value = this.getValue(key, String.valueOf(defaultValue));
        return Boolean.parseBoolean(value);
    }
}

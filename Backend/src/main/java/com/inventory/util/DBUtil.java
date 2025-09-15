package com.inventory.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

@Component
public class DBUtil {

    @Value("${spring.datasource.url}")
    private String dbUrl;

    @Value("${spring.datasource.username}")
    private String dbUsername;

    @Value("${spring.datasource.password}")
    private String dbPassword;

    @Value("${spring.datasource.driver-class-name}")
    private String driverClassName;

    public Connection getConnection() throws SQLException {
        try {
            Class.forName(driverClassName);
            return DriverManager.getConnection(dbUrl, dbUsername, dbPassword);
        } catch (ClassNotFoundException e) {
            throw new SQLException("Database driver not found", e);
        }
    }

    public void closeConnection(Connection connection) {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                System.err.println("Error closing connection: " + e.getMessage());
            }
        }
    }

    public void closeStatement(Statement statement) {
        if (statement != null) {
            try {
                statement.close();
            } catch (SQLException e) {
                System.err.println("Error closing statement: " + e.getMessage());
            }
        }
    }

    public void closeResultSet(ResultSet resultSet) {
        if (resultSet != null) {
            try {
                resultSet.close();
            } catch (SQLException e) {
                System.err.println("Error closing result set: " + e.getMessage());
            }
        }
    }

    public boolean testConnection() {
        Connection connection = null;
        try {
            connection = getConnection();
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            System.err.println("Database connection test failed: " + e.getMessage());
            return false;
        } finally {
            closeConnection(connection);
        }
    }

    public List<String> getTableNames() {
        List<String> tableNames = new ArrayList<>();
        Connection connection = null;
        ResultSet resultSet = null;
        
        try {
            connection = getConnection();
            resultSet = connection.getMetaData().getTables(null, null, "%", new String[]{"TABLE"});
            
            while (resultSet.next()) {
                tableNames.add(resultSet.getString("TABLE_NAME"));
            }
        } catch (SQLException e) {
            System.err.println("Error getting table names: " + e.getMessage());
        } finally {
            closeResultSet(resultSet);
            closeConnection(connection);
        }
        
        return tableNames;
    }

    public long getTableRowCount(String tableName) {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        
        try {
            connection = getConnection();
            String sql = "SELECT COUNT(*) FROM " + tableName;
            statement = connection.prepareStatement(sql);
            resultSet = statement.executeQuery();
            
            if (resultSet.next()) {
                return resultSet.getLong(1);
            }
        } catch (SQLException e) {
            System.err.println("Error getting row count for table " + tableName + ": " + e.getMessage());
        } finally {
            closeResultSet(resultSet);
            closeStatement(statement);
            closeConnection(connection);
        }
        
        return 0;
    }

    public boolean executeUpdate(String sql, Object... parameters) {
        Connection connection = null;
        PreparedStatement statement = null;
        
        try {
            connection = getConnection();
            statement = connection.prepareStatement(sql);
            
            for (int i = 0; i < parameters.length; i++) {
                statement.setObject(i + 1, parameters[i]);
            }
            
            int rowsAffected = statement.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error executing update: " + e.getMessage());
            return false;
        } finally {
            closeStatement(statement);
            closeConnection(connection);
        }
    }

    public ResultSet executeQuery(String sql, Object... parameters) throws SQLException {
        Connection connection = getConnection();
        PreparedStatement statement = connection.prepareStatement(sql);
        
        for (int i = 0; i < parameters.length; i++) {
            statement.setObject(i + 1, parameters[i]);
        }
        
        return statement.executeQuery();
    }

    public void executeBatch(List<String> sqlStatements) {
        Connection connection = null;
        Statement statement = null;
        
        try {
            connection = getConnection();
            connection.setAutoCommit(false);
            statement = connection.createStatement();
            
            for (String sql : sqlStatements) {
                statement.addBatch(sql);
            }
            
            statement.executeBatch();
            connection.commit();
        } catch (SQLException e) {
            try {
                if (connection != null) {
                    connection.rollback();
                }
            } catch (SQLException rollbackEx) {
                System.err.println("Error rolling back transaction: " + rollbackEx.getMessage());
            }
            System.err.println("Error executing batch: " + e.getMessage());
        } finally {
            try {
                if (connection != null) {
                    connection.setAutoCommit(true);
                }
            } catch (SQLException e) {
                System.err.println("Error resetting auto-commit: " + e.getMessage());
            }
            closeStatement(statement);
            closeConnection(connection);
        }
    }

    public void createDatabaseIfNotExists() {
        String originalUrl = dbUrl;
        String databaseName = extractDatabaseName(dbUrl);
        String serverUrl = dbUrl.substring(0, dbUrl.lastIndexOf('/'));
        
        Connection connection = null;
        Statement statement = null;
        
        try {
            // Connect to MySQL server without specifying database
            connection = DriverManager.getConnection(serverUrl, dbUsername, dbPassword);
            statement = connection.createStatement();
            
            // Create database if it doesn't exist
            String sql = "CREATE DATABASE IF NOT EXISTS " + databaseName;
            statement.executeUpdate(sql);
            
            System.out.println("Database " + databaseName + " created or already exists.");
        } catch (SQLException e) {
            System.err.println("Error creating database: " + e.getMessage());
        } finally {
            closeStatement(statement);
            closeConnection(connection);
        }
    }

    private String extractDatabaseName(String url) {
        int lastSlash = url.lastIndexOf('/');
        int questionMark = url.indexOf('?', lastSlash);
        
        if (questionMark > 0) {
            return url.substring(lastSlash + 1, questionMark);
        } else {
            return url.substring(lastSlash + 1);
        }
    }
}

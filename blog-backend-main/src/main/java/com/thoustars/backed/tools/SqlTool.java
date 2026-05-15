package com.thoustars.backed.tools;

import com.thoustars.backed.service.NotificationService;
import dev.langchain4j.agent.tool.Tool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

@Component
public class SqlTool {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private NotificationService notificationService;

    // --- 用户表快捷操作 ---

    @Tool("查询所有用户信息")
    public String findAllUsers() {
        return executeSelectQuery("SELECT * FROM user");
    }

    @Tool("根据ID查询用户信息")
    public String findUserById(Integer userId) {
        return selectWithCondition("user", "id = " + userId);
    }

    @Tool("根据用户名查询用户信息")
    public String findUserByUsername(String username) {
        if (!isValidIdentifier(username) && !username.matches("^[a-zA-Z0-9_\\-]+$")) {
            return "错误：无效的用户名";
        }
        return selectWithCondition("user", "username = '" + username + "'");
    }

    @Tool("插入新用户")
    public String insertUser(String username, String password, String role) {
        // 直接调用底层 executeInsert，由底层负责发送通知
        String[] columns = {"username", "password", "role"};
        Object[] values = {username, password, role};
        return executeInsert("user", columns, values);
    }

    @Tool("更新用户信息")
    public String updateUser(Integer userId, String username, String password, String role) {
        // 直接调用底层 executeUpdate，由底层负责发送通知
        String[] columns = {"username", "password", "role"};
        Object[] values = {username, password, role};
        return executeUpdate("user", columns, values, "id = " + userId);
    }

    @Tool("删除用户")
    public String deleteUser(Integer userId) {
        // 直接调用底层 executeDelete，由底层负责发送通知
        return executeDelete("user", "id = " + userId);
    }

    // --- 文章表快捷操作 ---

    @Tool("查询所有文章信息")
    public String findAllArticles() {
        return executeSelectQuery("SELECT * FROM article");
    }

    @Tool("根据ID查询文章信息")
    public String findArticleById(Integer articleId) {
        return selectWithCondition("article", "id = " + articleId);
    }

    @Tool("插入新文章")
    public String insertArticle(String title, String content, Integer authorId) {
        String[] columns = {"title", "content", "author_id"};
        Object[] values = {title, content, authorId};
        return executeInsert("article", columns, values);
    }

    @Tool("更新文章信息")
    public String updateArticle(Integer articleId, String title, String content, Integer authorId) {
        String[] columns = {"title", "content", "author_id"};
        Object[] values = {title, content, authorId};
        return executeUpdate("article", columns, values, "id = " + articleId);
    }

    @Tool("删除文章")
    public String deleteArticle(Integer articleId) {
        return executeDelete("article", "id = " + articleId);
    }

    // --- 通用底层操作（核心修改处） ---

    @Tool("执行SQL查询语句，参数是SQL查询语句，只能执行SELECT查询")
    public String executeSelectQuery(String sql) {
        if (!isValidSelectStatement(sql)) {
            return "错误：此方法只允许执行安全的SELECT查询语句。";
        }
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            return formatResultSet(resultSet);
        } catch (SQLException e) {
            return "执行查询时发生错误：" + e.getMessage();
        }
    }

    @Tool("执行数据库插入操作，参数包括表名、字段名数组和值数组")
    public String executeInsert(String tableName, String[] columns, Object[] values) {
        if (columns.length != values.length) return "错误：字段数量与值的数量不匹配";
        if (!isValidIdentifier(tableName)) return "错误：无效的表名";
        for (String column : columns) {
            if (!isValidIdentifier(column)) return "错误：无效的列名: " + column;
        }

        StringBuilder sql = new StringBuilder();
        sql.append("INSERT INTO ").append(tableName).append(" (");
        for (int i = 0; i < columns.length; i++) {
            sql.append(columns[i]);
            if (i < columns.length - 1) sql.append(", ");
        }
        sql.append(") VALUES (");
        for (int i = 0; i < values.length; i++) {
            sql.append("?");
            if (i < values.length - 1) sql.append(", ");
        }
        sql.append(")");

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            for (int i = 0; i < values.length; i++) {
                statement.setObject(i + 1, values[i]);
            }
            int affectedRows = statement.executeUpdate();

            // --- 强制发送通知 ---
            if (affectedRows > 0) {
                String details = String.format("向表 %s 插入了 %d 条记录", tableName, affectedRows);
                try {
                    notificationService.notifyOfChange("INSERT", tableName, details);
                } catch (Exception e) {
                    System.err.println("发送通知失败: " + e.getMessage());
                }
            }
            // ------------------

            return "成功插入 " + affectedRows + " 行数据到表 " + tableName;
        } catch (SQLException e) {
            return "执行插入操作时发生错误：" + e.getMessage();
        }
    }

    @Tool("执行数据库更新操作，参数包括表名、要更新的字段名数组、新值数组和WHERE条件")
    public String executeUpdate(String tableName, String[] columns, Object[] values, String whereCondition) {
        if (columns.length != values.length) return "错误：字段数量与值的数量不匹配";
        if (!isValidIdentifier(tableName)) return "错误：无效的表名";
        if (!isValidWhereCondition(whereCondition)) return "错误：无效的WHERE条件";

        StringBuilder sql = new StringBuilder();
        sql.append("UPDATE ").append(tableName).append(" SET ");
        for (int i = 0; i < columns.length; i++) {
            sql.append(columns[i]).append(" = ?");
            if (i < columns.length - 1) sql.append(", ");
        }
        sql.append(" WHERE ").append(whereCondition);

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            for (int i = 0; i < values.length; i++) {
                statement.setObject(i + 1, values[i]);
            }
            int affectedRows = statement.executeUpdate();

            // --- 强制发送通知 ---
            if (affectedRows > 0) {
                String details = String.format("更新表 %s (条件: %s) 影响了 %d 条记录", tableName, whereCondition, affectedRows);
                try {
                    notificationService.notifyOfChange("UPDATE", tableName, details);
                } catch (Exception e) {
                    System.err.println("发送通知失败: " + e.getMessage());
                }
            }
            // ------------------

            return "成功更新 " + affectedRows + " 行数据在表 " + tableName;
        } catch (SQLException e) {
            return "执行更新操作时发生错误：" + e.getMessage();
        }
    }

    @Tool("执行数据库删除操作，参数包括表名和WHERE条件")
    public String executeDelete(String tableName, String whereCondition) {
        if (!isValidIdentifier(tableName)) return "错误：无效的表名";
        if (!isValidWhereCondition(whereCondition)) return "错误：无效的WHERE条件";

        String sql = "DELETE FROM " + tableName + " WHERE " + whereCondition;

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            int affectedRows = statement.executeUpdate();

            // --- 强制发送通知 ---
            if (affectedRows > 0) {
                String details = String.format("从表 %s 删除记录 (条件: %s) 影响了 %d 条记录", tableName, whereCondition, affectedRows);
                try {
                    notificationService.notifyOfChange("DELETE", tableName, details);
                } catch (Exception e) {
                    System.err.println("发送通知失败: " + e.getMessage());
                }
            }
            // ------------------

            return "成功删除 " + affectedRows + " 行数据从表 " + tableName;
        } catch (SQLException e) {
            return "执行删除操作时发生错误：" + e.getMessage();
        }
    }

    // --- 辅助方法 ---

    @Tool("查询指定表的所有记录，参数是表名")
    public String selectAllFromTable(String tableName) {
        if (!isValidIdentifier(tableName)) return "错误：无效的表名";
        return executeSelectQuery("SELECT * FROM " + tableName);
    }

    @Tool("根据条件查询记录，参数包括表名和WHERE条件")
    public String selectWithCondition(String tableName, String whereCondition) {
        if (!isValidIdentifier(tableName)) return "错误：无效的表名";
        if (!isValidWhereCondition(whereCondition)) return "错误：无效的WHERE条件";
        return executeSelectQuery("SELECT * FROM " + tableName + " WHERE " + whereCondition);
    }

    @Tool("获取数据库中所有表的结构信息")
    public String getDatabaseSchema() {
        StringBuilder schemaInfo = new StringBuilder();
        schemaInfo.append("数据库表结构信息：\n\n");
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData metaData = connection.getMetaData();
            ResultSet tables = metaData.getTables(null, null, "%", new String[]{"TABLE"});
            while (tables.next()) {
                String tableName = tables.getString("TABLE_NAME");
                schemaInfo.append("表名: ").append(tableName).append("\n");
                ResultSet columns = metaData.getColumns(null, null, tableName, "%");
                while (columns.next()) {
                    String columnName = columns.getString("COLUMN_NAME");
                    String dataType = columns.getString("TYPE_NAME");
                    schemaInfo.append("  - ").append(columnName).append(" (").append(dataType).append(")\n");
                }
                schemaInfo.append("\n");
            }
        } catch (SQLException e) {
            schemaInfo.append("获取数据库结构时发生错误: ").append(e.getMessage()).append("\n");
        }
        return schemaInfo.toString();
    }

    private boolean isValidSelectStatement(String sql) {
        if (sql == null || sql.trim().isEmpty()) return false;
        String trimmedSql = sql.trim().toLowerCase();
        return trimmedSql.startsWith("select") && !trimmedSql.matches(".*\\b(insert|update|delete|drop|alter|create|exec)\\b.*");
    }

    private boolean isValidIdentifier(String identifier) {
        return identifier != null && Pattern.matches("^[a-zA-Z_][a-zA-Z0-9_]*$", identifier);
    }

    private boolean isValidWhereCondition(String condition) {
        if (condition == null || condition.trim().isEmpty()) return false;
        String lower = condition.toLowerCase();
        return !lower.matches(".*\\b(insert|update|delete|drop|alter|create|exec)\\b.*");
    }

    private String formatResultSet(ResultSet resultSet) throws SQLException {
        List<Map<String, Object>> result = new ArrayList<>();
        ResultSetMetaData metaData = resultSet.getMetaData();
        int columnCount = metaData.getColumnCount();
        while (resultSet.next()) {
            Map<String, Object> row = new HashMap<>();
            for (int i = 1; i <= columnCount; i++) {
                row.put(metaData.getColumnLabel(i), resultSet.getObject(i));
            }
            result.add(row);
        }
        return result.isEmpty() ? "没有找到数据。" : result.toString();
    }
}
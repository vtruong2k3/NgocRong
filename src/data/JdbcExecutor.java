package data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/** Executes a parameterized update using a caller-owned connection. */
public final class JdbcExecutor {

    private JdbcExecutor() {
    }

    /**
     * Executes an update without closing, committing, or changing the supplied connection.
     * The prepared statement is always closed.
     */
    public static int executeUpdate(Connection connection, String query, Object... parameters) throws SQLException {
        if (connection == null) {
            throw new IllegalArgumentException("connection is required");
        }
        if (query == null) {
            throw new IllegalArgumentException("query is required");
        }
        if (parameters == null) {
            throw new IllegalArgumentException("parameters are required");
        }

        String preparedQuery = expandInsertValues(query, parameters.length);
        try (PreparedStatement statement = connection.prepareStatement(preparedQuery)) {
            for (int i = 0; i < parameters.length; i++) {
                statement.setObject(i + 1, parameters[i]);
            }
            return statement.executeUpdate();
        }
    }

    private static String expandInsertValues(String query, int parameterCount) {
        if (!query.startsWith("insert") || query.lastIndexOf("()") != query.length() - 2) {
            return query;
        }
        StringBuilder placeholders = new StringBuilder("(");
        for (int i = 0; i < parameterCount; i++) {
            if (i > 0) {
                placeholders.append(',');
            }
            placeholders.append('?');
        }
        placeholders.append(')');
        return query.replace("()", placeholders.toString());
    }
}

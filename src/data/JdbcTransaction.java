package data;

import java.sql.Connection;
import java.sql.SQLException;

/** Runs one owned transaction on a caller-owned JDBC connection. */
public final class JdbcTransaction {

    @FunctionalInterface
    public interface Work<T> {
        T execute(Connection connection) throws Exception;
    }

    private JdbcTransaction() {
    }

    /** Starts and commits a transaction, or rolls it back if the work fails. Does not close the connection. */
    public static <T> T execute(Connection connection, Work<T> work) throws Exception {
        if (connection == null || work == null) {
            throw new IllegalArgumentException("connection and transaction work are required");
        }
        if (!connection.getAutoCommit()) {
            throw new SQLException("connection already has an active transaction");
        }

        connection.setAutoCommit(false);
        Throwable failure = null;
        boolean restoreAutoCommit = true;
        try {
            T result = work.execute(connection);
            connection.commit();
            return result;
        } catch (Throwable thrown) {
            failure = thrown;
            try {
                connection.rollback();
            } catch (SQLException rollbackError) {
                thrown.addSuppressed(rollbackError);
                restoreAutoCommit = false;
            }
            if (thrown instanceof Exception exception) {
                throw exception;
            }
            throw (Error) thrown;
        } finally {
            if (restoreAutoCommit) {
                try {
                    connection.setAutoCommit(true);
                } catch (SQLException restoreError) {
                    if (failure != null) {
                        failure.addSuppressed(restoreError);
                    } else {
                        throw restoreError;
                    }
                }
            }
        }
    }
}

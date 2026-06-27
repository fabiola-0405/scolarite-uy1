package cm.uy1.scolarite.dao;

import java.sql.SQLException;

public class DAOException extends Exception {
    private final int sqlErrorCode;

    public DAOException(String message, SQLException cause) {
        super(message, cause);
        this.sqlErrorCode = cause.getErrorCode();
    }

    public DAOException(String message) {
        super(message);
        this.sqlErrorCode = 0;
    }

    public int getSqlErrorCode() { return sqlErrorCode; }

    public boolean isDuplicateKey() { return sqlErrorCode == 1062; }
}

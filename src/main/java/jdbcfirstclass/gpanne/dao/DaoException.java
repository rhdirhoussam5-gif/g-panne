package jdbcfirstclass.gpanne.dao;

/** Exception non verifiee qui enveloppe les SQLException de la couche DAO. */
public class DaoException extends RuntimeException {
    public DaoException(String message, Throwable cause) { super(message, cause); }
}

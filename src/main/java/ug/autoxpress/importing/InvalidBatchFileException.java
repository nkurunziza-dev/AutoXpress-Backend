package ug.autoxpress.importing;

/**
 * DAY 5 - a CHECKED exception (extends Exception).
 * The caller MUST handle it or declare it: a missing or malformed file is something
 * a well-written program is expected to recover from (e.g. ask for another file).
 */
public class InvalidBatchFileException extends Exception {

    public InvalidBatchFileException(String message) {
        super(message);
    }

    /** Keep the original cause so the stack trace shows the real problem ("Caused by: ..."). */
    public InvalidBatchFileException(String message, Throwable cause) {
        super(message, cause);
    }
}

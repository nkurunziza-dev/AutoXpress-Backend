package ug.autoxpress.service;

/** Thrown when a customer may not buy on deferred terms, or would exceed the credit limit. */
public class CreditNotAllowedException extends RuntimeException {
    public CreditNotAllowedException(String message) {
        super(message);
    }
}

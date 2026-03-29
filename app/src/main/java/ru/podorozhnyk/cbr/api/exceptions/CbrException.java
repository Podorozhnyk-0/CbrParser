package ru.podorozhnyk.cbr.api.exceptions;

public class CbrException extends Exception {
    public CbrException(String message) {
        super(message);
    }
    public CbrException(String message, Throwable cause) {
        super(message, cause);
    }
    public CbrException(Throwable cause) {
        super(cause);
    }
}

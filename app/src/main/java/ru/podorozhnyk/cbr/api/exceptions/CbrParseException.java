package ru.podorozhnyk.cbr.api.exceptions;

public class CbrParseException extends CbrException {
    public CbrParseException(String message) {
        super(message);
    }
    public CbrParseException(String message, Throwable cause) {
        super(message, cause);
    }
    public CbrParseException(Throwable cause) {
        super(cause);
    }
}

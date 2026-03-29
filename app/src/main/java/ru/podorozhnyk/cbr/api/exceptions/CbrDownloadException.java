package ru.podorozhnyk.cbr.api.exceptions;

public class CbrDownloadException extends CbrException {
    public CbrDownloadException(String message) {
        super(message);
    }
    public CbrDownloadException(String message, Throwable cause) {
        super(message, cause);
    }
    public CbrDownloadException(Throwable cause) {
        super(cause);
    }
}

package cz.muni.fi.pa165.icehockeymanager.common.exception;

public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}

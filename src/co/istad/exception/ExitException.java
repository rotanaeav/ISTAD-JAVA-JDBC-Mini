package co.istad.exception;

public class ExitException extends RuntimeException {
    public ExitException() {
        super("Exit to main Menu...");
    }
}

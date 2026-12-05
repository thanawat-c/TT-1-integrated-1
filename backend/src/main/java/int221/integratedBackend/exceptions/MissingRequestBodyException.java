package int221.integratedBackend.exceptions;

public class MissingRequestBodyException extends RuntimeException{
    public MissingRequestBodyException(String message) {
        super(message);
    }
}

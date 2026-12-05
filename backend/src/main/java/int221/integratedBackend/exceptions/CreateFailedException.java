package int221.integratedBackend.exceptions;

public class CreateFailedException extends RuntimeException{
    public CreateFailedException(String message) {
        super(message);
    }
}

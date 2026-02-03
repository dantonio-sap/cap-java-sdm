package sample.cap.java.sdm.handlers;

public class SdmServiceException extends RuntimeException {
    private static final long serialVersionUID = 8014036110738521430L;

    public SdmServiceException(String message) {
        super(message);
    }

    public SdmServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
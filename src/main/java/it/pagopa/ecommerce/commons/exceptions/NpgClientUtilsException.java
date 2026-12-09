package it.pagopa.ecommerce.commons.exceptions;

/**
 * Exception thrown when an error occurs using NpgClientUtils class
 */
public class NpgClientUtilsException extends RuntimeException {

    /**
     * Constructor
     *
     * @param reason the error reason
     * @param cause  the throwable error cause, if any
     */
    public NpgClientUtilsException(
            String reason,
            Throwable cause
    ) {
        super(reason, cause);
    }
}

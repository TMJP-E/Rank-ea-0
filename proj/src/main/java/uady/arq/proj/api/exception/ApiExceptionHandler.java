
package uady.arq.proj.api.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.Map;

/**
 * Centralizes exception handling for REST API controllers.
 *
 * <p>
 * The handler translates application, domain, and request-processing
 * exceptions into appropriate HTTP responses. Error responses contain
 * a JSON object with a message describing the failure.
 * </p>
 *
 * <p>
 * Unexpected exceptions are logged and returned as internal server
 * errors without exposing implementation details to API clients.
 * </p>
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    /**
     * Handles invalid arguments raised by the application or domain layers.
     *
     * @param exception the exception containing the validation error message
     * @return a {@link ResponseEntity} with HTTP 400 BAD REQUEST and the error
     *         message
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleIllegalArgument(
            IllegalArgumentException exception) {

        return error(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    /**
     * Handles illegal application or domain states that prevent an operation
     * from being completed.
     *
     * @param exception the exception containing the description of the conflict
     * @return a {@link ResponseEntity} with HTTP 409 CONFLICT and the error message
     */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, String>> handleIllegalState(
            IllegalStateException exception) {

        return error(HttpStatus.CONFLICT, exception.getMessage());
    }

    /**
     * Handles malformed request bodies and invalid request parameter types.
     *
     * <p>
     * Both exceptions are translated into a generic error message to avoid
     * exposing framework-specific parsing details.
     * </p>
     *
     * @param exception the request-processing exception
     * @return a {@link ResponseEntity} with HTTP 400 BAD REQUEST and a
     *         generic validation error message
     */
    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class
    })
    public ResponseEntity<Map<String, String>> handleBadRequest(
            Exception exception) {

        return error(HttpStatus.BAD_REQUEST, "La solicitud contiene datos inválidos.");
    }

    private static final Logger logger = LoggerFactory.getLogger(ApiExceptionHandler.class);

    /**
     * Handles unexpected exceptions that are not covered by other handlers.
     *
     * <p>
     * The exception is logged with its stack trace, while the response
     * provides a generic message without exposing internal server details.
     * </p>
     *
     * @param exception the unexpected exception
     * @return a {@link ResponseEntity} with HTTP 500 INTERNAL SERVER ERROR
     *         and a generic error message
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleUnexpected(
            Exception exception) {
        logger.error("Error interno al procesar la solicitud", exception);
        return error(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Ocurrió un error interno del servidor.");
    }

    /**
     * Constructs a standardized error response containing the specified
     * HTTP status and message.
     *
     * <p>
     * If the supplied message is null, a default error message is used.
     * </p>
     *
     * @param status  the HTTP status to return
     * @param message the error message to include in the response body
     * @return a {@link ResponseEntity} containing the HTTP status and a
     *         JSON-compatible map with the error message
     */
    private ResponseEntity<Map<String, String>> error(
            HttpStatus status, String message) {

        return ResponseEntity.status(status)
                .body(Map.of("message",
                        message != null ? message : "Error en la solicitud."));
    }
}

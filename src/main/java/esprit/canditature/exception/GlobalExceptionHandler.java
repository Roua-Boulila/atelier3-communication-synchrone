package esprit.canditature.exception;

import feign.FeignException;
import feign.codec.DecodeException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Règles 1 et 2 : candidat, job ou candidature introuvable -> 404
    @ExceptionHandler({NotFoundException.class, FeignException.NotFound.class})
    public ResponseEntity<ProblemDetail> notFound(Exception e) {
        String detail = (e instanceof NotFoundException)
                ? e.getMessage()
                : "Resource not found in a remote microservice";
        return problem(HttpStatus.NOT_FOUND, "Resource not found", detail);
    }

    // Règles 3 et 4 : job fermé, candidature en double -> 409
    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ProblemDetail> conflict(ConflictException e) {
        return problem(HttpStatus.CONFLICT, "Conflict", e.getMessage());
    }

    // Règle 5 : date dans le futur -> 400
    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ProblemDetail> badRequest(BadRequestException e) {
        return problem(HttpStatus.BAD_REQUEST, "Bad request", e.getMessage());
    }

    // Champ manquant ou invalide dans le corps -> 400
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> validation(MethodArgumentNotValidException e) {
        Map<String, String> errors = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors()
                .forEach(f -> errors.put(f.getField(), f.getDefaultMessage()));
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "One or more fields are invalid");
        pd.setTitle("Validation failed");
        pd.setProperty("errors", errors);
        return ResponseEntity.badRequest().body(pd);
    }

    // JSON mal formé -> 400
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ProblemDetail> malformed(HttpMessageNotReadableException e) {
        return problem(HttpStatus.BAD_REQUEST, "Malformed request",
                "Request body is missing or is not valid JSON");
    }

    // Réponse distante illisible pour le DTO -> 502
    @ExceptionHandler(DecodeException.class)
    public ResponseEntity<ProblemDetail> unreadable(DecodeException e) {
        return problem(HttpStatus.BAD_GATEWAY, "Bad gateway",
                "A remote microservice returned a response that cannot be read");
    }

    // Service arrêté ou absent d'Eureka -> 503
    @ExceptionHandler(FeignException.class)
    public ResponseEntity<ProblemDetail> unavailable(FeignException e) {
        return problem(HttpStatus.SERVICE_UNAVAILABLE, "Service unavailable",
                "A required microservice is unavailable, try again later");
    }

    private ResponseEntity<ProblemDetail> problem(HttpStatus status, String title, String detail) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, detail);
        pd.setTitle(title);
        return ResponseEntity.status(status).body(pd);
    }
}
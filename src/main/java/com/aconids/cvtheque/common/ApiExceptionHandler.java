package com.aconids.cvtheque.common;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

@RestControllerAdvice
@RequiredArgsConstructor
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ApiExceptionHandler {

    private final MessageSource messages;

    /** Exceptions métier avec clé i18n (messages.properties) */
    @ExceptionHandler(DomainException.class)
    public ResponseEntity<ProblemDetail> onDomain(DomainException ex, Locale locale) {
        HttpStatus status = mapStatus(ex.getMessageKey());
        String detail = messages.getMessage(ex.getMessageKey(), ex.getArgs(), locale);
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, detail);
        pd.setTitle(ex.getMessageKey());
        pd.setProperty("timestamp", OffsetDateTime.now());
        return ResponseEntity.status(status).body(pd);
    }

    /** Fallback JPA not found (si jamais levée directement) */
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ProblemDetail> onEntityNotFound(EntityNotFoundException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        pd.setTitle("entity.notFound");
        pd.setProperty("timestamp", OffsetDateTime.now());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(pd);
    }

    /** Erreurs Bean Validation sur @RequestBody (@Valid) */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> onValidation(MethodArgumentNotValidException ex, Locale locale) {
        ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        pd.setTitle("validation.error");
        pd.setDetail("Validation failed");

        List<Map<String, Object>> fields = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("field", fe.getField());
                    m.put("rejectedValue", fe.getRejectedValue());         // peut être null → OK
                    m.put("message", resolveFieldMessage(fe, locale));
                    return m;
                })
                .toList();

        pd.setProperty("errors", fields);
        pd.setProperty("timestamp", OffsetDateTime.now());
        return ResponseEntity.badRequest().body(pd);
    }

    /** Erreurs de validation sur @RequestParam/@PathVariable */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ProblemDetail> onConstraint(ConstraintViolationException ex, Locale locale) {
        ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        pd.setTitle("validation.error");
        pd.setDetail("Constraint violation");

        List<Map<String, Object>> violations = ex.getConstraintViolations().stream()
                .map(v -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("property", v.getPropertyPath().toString());
                    m.put("invalidValue", v.getInvalidValue());            // peut être null → OK
                    m.put("message", v.getMessage());
                    return m;
                })
                .toList();

        pd.setProperty("violations", violations);
        pd.setProperty("timestamp", OffsetDateTime.now());
        return ResponseEntity.badRequest().body(pd);
    }

    /** JSON mal formé / type incorrect */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ProblemDetail> onUnreadable(HttpMessageNotReadableException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Malformed JSON request");
        pd.setTitle("request.malformed");
        pd.setProperty("timestamp", OffsetDateTime.now());
        return ResponseEntity.badRequest().body(pd);
    }

    /** Fallback général */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> onAny(Exception ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected error");
        pd.setTitle("unexpected.error");
        pd.setProperty("timestamp", OffsetDateTime.now());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(pd);
    }

    private HttpStatus mapStatus(String key) {
        if (key == null) return HttpStatus.BAD_REQUEST;
        if (key.endsWith("notFound"))  return HttpStatus.NOT_FOUND;   // 404
        if (key.endsWith("duplicate")) return HttpStatus.CONFLICT;    // 409
        if (key.endsWith("invalid"))   return HttpStatus.BAD_REQUEST; // 400
        return HttpStatus.BAD_REQUEST;
    }

    private String resolveFieldMessage(FieldError fe, Locale locale) {
        try {
            return messages.getMessage(Objects.requireNonNullElse(fe.getCode(), fe.getDefaultMessage()),
                    fe.getArguments(), locale);
        } catch (Exception e) {
            return fe.getDefaultMessage();
        }
    }
}
//..

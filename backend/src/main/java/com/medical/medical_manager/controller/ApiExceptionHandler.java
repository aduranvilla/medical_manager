package com.medical.medical_manager.controller;

import com.medical.medical_manager.exception.ResourceNotFoundException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.StringJoiner;

@RestControllerAdvice(assignableTypes = PortalApiController.class)
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<Map<String, Object>> handleNotFound(ResourceNotFoundException exception) {
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
				"timestamp", Instant.now().toString(),
				"error", "NOT_FOUND",
				"message", exception.getMessage()
		));
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<Map<String, Object>> handleDataIntegrityViolation(DataIntegrityViolationException exception) {
		return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
				"timestamp", Instant.now().toString(),
				"error", "DATA_INTEGRITY_ERROR",
				"message", "No se pudo guardar la cita porque la base de datos rechazó los datos."
		));
	}

	@ExceptionHandler(ResponseStatusException.class)
	public ResponseEntity<Map<String, Object>> handleResponseStatusException(ResponseStatusException exception) {
		HttpStatusCode statusCode = exception.getStatusCode();
		String message = exception.getReason() != null ? exception.getReason() : "La solicitud no se pudo procesar";

		return ResponseEntity.status(statusCode).body(Map.of(
				"timestamp", Instant.now().toString(),
				"error", statusCode.toString(),
				"message", message
		));
	}

	@Override
	protected ResponseEntity<Object> handleMethodArgumentNotValid(
			MethodArgumentNotValidException exception,
			HttpHeaders headers,
			HttpStatusCode status,
			WebRequest request
	) {
		Map<String, String> fieldErrors = new LinkedHashMap<>();
		StringJoiner message = new StringJoiner(". ");
		for (FieldError fieldError : exception.getBindingResult().getFieldErrors()) {
			fieldErrors.put(fieldError.getField(), fieldError.getDefaultMessage());
			message.add(fieldError.getDefaultMessage());
		}

		return ResponseEntity.badRequest().body(Map.of(
				"timestamp", Instant.now().toString(),
				"error", "VALIDATION_ERROR",
				"message", message.toString(),
				"fields", fieldErrors
		));
	}
}

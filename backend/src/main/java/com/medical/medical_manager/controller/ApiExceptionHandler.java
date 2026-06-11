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
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice(assignableTypes = ApiController.class)
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<Map<String, Object>> handleNotFound(ResourceNotFoundException exception) {
		Map<String, Object> response = new HashMap<>();
		response.put("timestamp", Instant.now().toString());
		response.put("error", "NOT_FOUND");
		response.put("message", exception.getMessage());
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<Map<String, Object>> handleDataIntegrityViolation(DataIntegrityViolationException exception) {
		Map<String, Object> response = new HashMap<>();
		response.put("timestamp", Instant.now().toString());
		response.put("error", "DATA_INTEGRITY_ERROR");
		response.put("message", "No se pudieron guardar los datos porque la base de datos rechazó la operación.");
		return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
	}

	@ExceptionHandler(ResponseStatusException.class)
	public ResponseEntity<Map<String, Object>> handleResponseStatusException(ResponseStatusException exception) {
		HttpStatusCode statusCode = exception.getStatusCode();
		String message;
		if (exception.getReason() != null) {
			message = exception.getReason();
		} else {
			message = "La solicitud no se pudo procesar";
		}

		Map<String, Object> response = new HashMap<>();
		response.put("timestamp", Instant.now().toString());
		response.put("error", statusCode.toString());
		response.put("message", message);
		return ResponseEntity.status(statusCode).body(response);
	}

	@Override
	protected ResponseEntity<Object> handleMaxUploadSizeExceededException(
		MaxUploadSizeExceededException exception,
		HttpHeaders headers,
		HttpStatusCode status,
		WebRequest request
	) {
		Map<String, Object> response = new HashMap<>();
		response.put("timestamp", Instant.now().toString());
		response.put("error", "MAX_UPLOAD_SIZE_EXCEEDED");
		response.put("message", "El PDF no puede superar 10 MB");
		return ResponseEntity.badRequest().body(response);
	}

	@Override
	protected ResponseEntity<Object> handleMethodArgumentNotValid(
		MethodArgumentNotValidException exception,
		HttpHeaders headers,
		HttpStatusCode status,
		WebRequest request
	) {
		Map<String, String> fieldErrors = new HashMap<>();
		StringBuilder message = new StringBuilder();
		for (FieldError fieldError : exception.getBindingResult().getFieldErrors()) {
			fieldErrors.put(fieldError.getField(), fieldError.getDefaultMessage());
			if (!message.isEmpty()) {
				message.append(". ");
			}
			message.append(fieldError.getDefaultMessage());
		}

		Map<String, Object> response = new HashMap<>();
		response.put("timestamp", Instant.now().toString());
		response.put("error", "VALIDATION_ERROR");
		response.put("message", message.toString());
		response.put("fields", fieldErrors);
		return ResponseEntity.badRequest().body(response);
	}
}

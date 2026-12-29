package com.rith.java.developer.rith_computershope.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@ControllerAdvice
public class GlobalExceptionHandler {
	@ExceptionHandler(ApiException.class)
	public ResponseEntity<?> handleApiException(ApiException e) {
		ErrorResponse errorResponse = new ErrorResponse(e.getStatus(), e.getMessage());
		return ResponseEntity
				.status(e.getStatus())
				.body(errorResponse);
	}

	@ExceptionHandler(BadCredentialsException.class)
	public ResponseEntity<ErrorResponse> handleBadCredentialsException(BadCredentialsException e) {
		ErrorResponse errorResponse = new ErrorResponse(HttpStatus.UNAUTHORIZED, "Invalid username or password");
		return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
	}

	@ExceptionHandler(AuthenticationException.class)
	public ResponseEntity<ErrorResponse> handleAuthenticationException(AuthenticationException e) {
		ErrorResponse errorResponse = new ErrorResponse(HttpStatus.UNAUTHORIZED, "Authentication failed");
		return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
	}

	@ExceptionHandler(AccessDeniedException.class)
	public ResponseEntity<ErrorResponse> handleAccessDeniedException(AccessDeniedException e) {
		ErrorResponse errorResponse = new ErrorResponse(HttpStatus.FORBIDDEN,
				"You do not have permission to access this resource");
		return ResponseEntity.status(HttpStatus.FORBIDDEN).body(errorResponse);
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ErrorResponse> handleHttpMessageNotReadableException(HttpMessageNotReadableException e) {
		String causeMessage = String.valueOf(e.getMessage());
		Throwable rootCause = e.getMostSpecificCause();
		if (rootCause != null && rootCause.getMessage() != null) {
			causeMessage = causeMessage + " " + rootCause.getMessage();
		}
		String message = causeMessage.contains("Role") || causeMessage.contains("enum")
				? "Invalid request body. Role must be one of: ADMIN, STAFF, SALER"
				: "Invalid request body. Please send valid JSON with the expected fields and types.";
		ErrorResponse errorResponse = new ErrorResponse(HttpStatus.BAD_REQUEST, message);
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
	}

	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ResponseEntity<ErrorResponse> handleMethodArgumentTypeMismatchException(
			MethodArgumentTypeMismatchException e) {
		String expectedType = e.getRequiredType() != null ? e.getRequiredType().getSimpleName() : "expected type";
		ErrorResponse errorResponse = new ErrorResponse(HttpStatus.BAD_REQUEST,
				"Invalid value '" + e.getValue() + "' for parameter '" + e.getName() + "'. Expected " + expectedType + ".");
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
	}
}

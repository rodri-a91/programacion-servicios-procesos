package ceu.dam.psp.padel.configuration;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;

import ceu.dam.psp.padel.exceptions.PadelInvalidDataException;
import ceu.dam.psp.padel.exceptions.PadelNotFoundException;
import lombok.extern.log4j.Log4j2;

@Component
@Log4j2
public class GlobalExceptionHandler {

	@ExceptionHandler(exception = PadelInvalidDataException.class)
	public ResponseEntity<String> handle(PadelInvalidDataException e) {

		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());

	}

	@ExceptionHandler(exception = PadelNotFoundException.class)
	public ResponseEntity<String> handle(PadelNotFoundException e) {

		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());

	}

	@ExceptionHandler(exception = MethodArgumentNotValidException.class)
	public ResponseEntity<String> handle(MethodArgumentNotValidException e) {

		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Error de validación de "
				+ e.getFieldError().getField() + " - " + e.getFieldError().getDefaultMessage());
	}

	@ExceptionHandler(exception = Exception.class)
	public ResponseEntity<String> handle(Exception e) {
		log.error("Error inesperado" + e.getMessage(), e);
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
	}

}

package org.pileka.birdwatching_exception_commons.handler;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.pileka.birdwatching_exception_commons.exception.EntityDoesntExistException;
import org.pileka.birdwatching_exception_commons.exception.ReferredEntityDoesntExistException;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class CommonAdvice {

    private static final Log logger = LogFactory.getLog(CommonAdvice.class);

    @ExceptionHandler(EntityDoesntExistException.class)
    @ResponseStatus(code = HttpStatus.NOT_FOUND)
    public ErrorResponse handleEntityDoesntExist(EntityDoesntExistException e) {
        logger.warn("Not found: " + e.getMessage());
        return ErrorResponse.create(e, HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(ReferredEntityDoesntExistException.class)
    @ResponseStatus(code = HttpStatus.UNPROCESSABLE_CONTENT)
    public ErrorResponse handleReferredEntityDoesntExist(ReferredEntityDoesntExistException e) {
        logger.warn("Referred entity missing: " + e.getMessage());
        return ErrorResponse.create(e, HttpStatus.UNPROCESSABLE_CONTENT, e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(code = HttpStatus.BAD_REQUEST)
    public ErrorResponse handleMethodArgumentNotValid(MethodArgumentNotValidException e) {
        Map<String, String> errorInfo = new HashMap<>();

        e.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String message = error.getDefaultMessage();

            errorInfo.put(fieldName, message);
        });
        String msg = errorInfo.toString();

        logger.warn("Validation failed: " + msg);
        return ErrorResponse.create(e, HttpStatus.BAD_REQUEST, errorInfo.toString());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(code = HttpStatus.BAD_REQUEST)
    public ErrorResponse handleGenericBadRequest(RuntimeException e) {
        logger.warn("Error parsing request: " + e.getMessage());
        return ErrorResponse.create(e, HttpStatus.BAD_REQUEST, "Bad request: " + e.getMessage());
    }

    @ExceptionHandler(DataAccessException.class)
    @ResponseStatus(code = HttpStatus.INTERNAL_SERVER_ERROR)
    public ErrorResponse handleDataAccess(DataAccessException e) {
        logger.error("Data access exception: " + e.getMessage(), e);
        return ErrorResponse.create(e, HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong while accessing the database:" + e.getMessage());
    }

    @ExceptionHandler(RuntimeException.class)
    @ResponseStatus(code= HttpStatus.INTERNAL_SERVER_ERROR)
    public ErrorResponse handleGenericInternalError(RuntimeException e) {
        logger.error("Unexpected error: " + e.getMessage(), e);
        return ErrorResponse.create(e, HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error happened: " + e.getMessage());
    }
}

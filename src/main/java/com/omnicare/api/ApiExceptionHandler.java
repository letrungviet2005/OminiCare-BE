package com.omnicare.api;

import com.omnicare.api.ApiModels.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<ErrorResponse> status(ResponseStatusException ex,HttpServletRequest request){
        HttpStatus s=HttpStatus.valueOf(ex.getStatusCode().value()); return body(s,"API_ERROR",ex.getReason()==null?s.getReasonPhrase():ex.getReason(),null);
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ErrorResponse> validation(MethodArgumentNotValidException ex,HttpServletRequest request){
        Map<String,String> fields=new LinkedHashMap<>();ex.getBindingResult().getFieldErrors().forEach(e->fields.put(e.getField(),e.getDefaultMessage()));return body(HttpStatus.BAD_REQUEST,"VALIDATION_ERROR","Request validation failed",fields);
    }
    @ExceptionHandler(ConstraintViolationException.class)
    ResponseEntity<ErrorResponse> constraint(ConstraintViolationException ex,HttpServletRequest request){return body(HttpStatus.BAD_REQUEST,"VALIDATION_ERROR",ex.getMessage(),null);}
    @ExceptionHandler(Exception.class)
    ResponseEntity<ErrorResponse> unexpected(Exception ex,HttpServletRequest request){return body(HttpStatus.INTERNAL_SERVER_ERROR,"INTERNAL_ERROR","Unexpected server error",null);}
    private ResponseEntity<ErrorResponse> body(HttpStatus status,String code,String message,Object fields){return ResponseEntity.status(status).body(new ErrorResponse(Instant.now(),status.value(),code,message,fields,UUID.randomUUID().toString()));}
}

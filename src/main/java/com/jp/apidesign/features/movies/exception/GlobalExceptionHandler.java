package com.jp.apidesign.features.movies.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<Map<String,Object>> handleBadRequest(BadRequestException ex){
        Map<String,Object> body = new HashMap<>();
        body.put("type", "https://example.com/probs/bad-request");
        body.put("title", "Bad Request");
        body.put("status", 400);
        body.put("detail", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String,Object>> handleValidation(MethodArgumentNotValidException ex){
        Map<String,Object> body = new HashMap<>();
        body.put("type","https://example.com/probs/validation-error");
        body.put("title","Validation Error");
        body.put("status",422);
        body.put("detail","Invalid input");
        return ResponseEntity.status(422).body(body);
    }
}

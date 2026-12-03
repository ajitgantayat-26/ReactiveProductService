package com.example.ReactiveProductService.controller;

import com.example.ReactiveProductService.exception.UsernameAlreadyExistsException;
import com.example.ReactiveProductService.exception.ErrorMessage;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(UsernameAlreadyExistsException.class)
    public ResponseEntity<ErrorMessage> handleDuplicateKeyException(UsernameAlreadyExistsException  e){
        ErrorMessage error= new ErrorMessage(e.getMessage(),"Username is already registered",HttpStatus.CONFLICT.value());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

}

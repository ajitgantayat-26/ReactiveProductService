package com.example.ReactiveProductService.exception;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ErrorMessage {
    private final String message;
    private final String description;
    private final int status;

    public ErrorMessage(String message,String description,int status){
        this.message=message;
        this.description=description;
        this.status=status;
    }
}

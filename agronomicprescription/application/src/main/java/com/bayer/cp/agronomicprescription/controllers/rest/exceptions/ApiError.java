package com.bayer.cp.agronomicprescription.controllers.rest.exceptions;

import org.springframework.http.HttpStatus;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.List;
import java.util.ArrayList;

@Getter
@Setter
@NoArgsConstructor
public class ApiError {
    private HttpStatus httpStatus;
    private String message;
    private List<String> errors;

    public ApiError(HttpStatus status, String message, List<String> errors){
           this.httpStatus = status;
           this.message = message;
           this.errors = errors;
    }

    public ApiError(HttpStatus status, String message, String error){
           this.httpStatus = status;
           this.message = message;
           List<String> list = new ArrayList<>();
           list.add(error);
           this.errors = list;
    }
}

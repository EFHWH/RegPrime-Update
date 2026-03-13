package com.bayer.cp.agronomicprescription.services.exception;


public class PayloadProcessException extends Exception {

    /**
     *
     */
    private static final long serialVersionUID = 1581288743234105344L;
    private Integer statusCode;
    public PayloadProcessException( Integer code, String message ) { 
         super(message) ;
         statusCode = code;
    }
    public Integer getStatusCode() {
         return statusCode;
    }
}

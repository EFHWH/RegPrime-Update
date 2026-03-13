package com.bayer.cp.agronomicprescription.external.regprime;

import org.apache.http.HttpResponse;

public class RegprimeException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private HttpResponse response;
    private Exception exception;

    public RegprimeException(HttpResponse response, Exception exception) {
        this.response = response;
        this.exception = exception;
    }

    public boolean hasException() {
        return exception != null;
    }

    public boolean hasResponse() {
        return response != null;
    }

    public HttpResponse getResponse() {
        return response;
    }

    public Exception getException() {
        return exception;
    }

}

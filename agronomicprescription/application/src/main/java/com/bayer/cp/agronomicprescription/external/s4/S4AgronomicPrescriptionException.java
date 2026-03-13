package com.bayer.cp.agronomicprescription.external.s4;

public class S4AgronomicPrescriptionException extends RuntimeException{

    private static final long serialVersionUID = 1L;

    private int statuscode;

    public S4AgronomicPrescriptionException(int statuscode){
        super();
        this.statuscode = statuscode;
    }

    public int getStatuscode(){
        return statuscode;
    }

}

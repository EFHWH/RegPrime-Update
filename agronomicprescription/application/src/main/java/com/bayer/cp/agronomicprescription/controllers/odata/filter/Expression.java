package com.bayer.cp.agronomicprescription.controllers.odata.filter;


public interface Expression {
    void accept(ExpressionVisitor visitor, Class<?> clazz);
}


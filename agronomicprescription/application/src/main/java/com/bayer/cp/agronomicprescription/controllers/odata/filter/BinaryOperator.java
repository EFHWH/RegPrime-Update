package com.bayer.cp.agronomicprescription.controllers.odata.filter;

import lombok.Getter;
import lombok.Setter;
@Getter
@Setter
public class BinaryOperator implements Expression {

    String content;
    String leftPart;
    String rightPart;

    public BinaryOperator(String content){
        this.content = content;
    }

    @Override
    public void accept(ExpressionVisitor visitor, Class<?> clazz) {
        visitor.visitOperator(this);
    }
}

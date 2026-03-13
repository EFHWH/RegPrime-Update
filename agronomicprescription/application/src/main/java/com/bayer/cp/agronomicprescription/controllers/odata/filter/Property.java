package com.bayer.cp.agronomicprescription.controllers.odata.filter;


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Property implements Expression {
    String content;

    public Property(String content){
        this.content = content;
    }

    @Override
    public void accept(ExpressionVisitor visitor, Class<?> clazz) {
         visitor.visitProperty(this, clazz);
    }

}

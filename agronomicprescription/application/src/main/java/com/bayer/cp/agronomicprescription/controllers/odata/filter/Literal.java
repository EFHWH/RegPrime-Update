package com.bayer.cp.agronomicprescription.controllers.odata.filter;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Literal implements Expression {
    Object content;
    LiteralType type;

    public Literal(Object content){
        this.content = content;
        type = LiteralType.DEFAULT;
    }

    @Override
    public void accept(ExpressionVisitor visitor, Class<?> clazz) {
        visitor.visitLiteral(this);
    }

}

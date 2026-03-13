package com.bayer.cp.agronomicprescription.controllers.odata.filter;

import com.sap.cloud.sdk.service.prov.api.filter.impl.FunctionNodeImpl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Component
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class FuntionFilterExpression implements Expression{

    private FunctionNodeImpl expression;

    @Override
    public void accept(ExpressionVisitor visitor, Class<?> clazz) {
        visitor.visitFunction(expression, clazz);
    }
}

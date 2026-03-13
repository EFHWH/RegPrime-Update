package com.bayer.cp.agronomicprescription.controllers.odata.filter;

import com.sap.cloud.sdk.service.prov.api.filter.impl.BinaryExpressionNodeImpl;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class FilterExpression implements Expression {

    private BinaryExpressionNodeImpl expression;
    @Override
    public void accept(ExpressionVisitor visitor, Class<?> clazz) {
        visitor.visitBinaryExpressionNode(expression, clazz);
    }
}

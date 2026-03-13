package com.bayer.cp.agronomicprescription.controllers.odata.filter;
import java.util.Map;

import com.sap.cloud.sdk.service.prov.api.filter.impl.BinaryExpressionNodeImpl;
import com.sap.cloud.sdk.service.prov.api.filter.impl.FunctionNodeImpl;

public interface ExpressionVisitor{

    public void visitProperty(Property property, Class<?> clazz);
    public void visitLiteral(Literal literal);
    public void visitOperator(BinaryOperator operator);
    public String getTableNameInQuery(String entityName);
    public void visitBinaryExpressionNode(BinaryExpressionNodeImpl binary, Class<?> clazz);
    public void visitFunction(FunctionNodeImpl function, Class<?> clazz);
    public <T extends Object> T getResult();
    public Map<String, String> getPropsToFormat();
}


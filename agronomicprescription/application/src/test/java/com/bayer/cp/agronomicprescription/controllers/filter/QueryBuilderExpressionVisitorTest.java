package com.bayer.cp.agronomicprescription.controllers.filter;

import com.bayer.cp.agronomicprescription.controllers.odata.filter.FilterExpression;
import com.bayer.cp.agronomicprescription.controllers.odata.filter.QueryBuilderExpressionVisitor;
import com.bayer.cp.agronomicprescription.repositories.entities.RegPrimeData;
import com.sap.cloud.sdk.service.prov.api.filter.Expression;
import com.sap.cloud.sdk.service.prov.api.filter.ExpressionOperatorTypes;
import com.sap.cloud.sdk.service.prov.api.filter.exception.FilterOptionException;
import com.sap.cloud.sdk.service.prov.api.filter.impl.*;
import org.hamcrest.MatcherAssert;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.Matchers.*;

@SpringBootTest
@ActiveProfiles("local")
@Disabled
public class QueryBuilderExpressionVisitorTest {
    
    private FilterExpression filterExpression;

    @Test
    public void givenExpression_thenReturnQuery() throws FilterOptionException {
        ExpressionBuilderImpl expressionBuilder = new ExpressionBuilderImpl();
        Expression expression = expressionBuilder.createExpression("id", ExpressionOperatorTypes.BINARY_OPERATOR.valueOf("EQ"), 1);
        filterExpression = new FilterExpression((BinaryExpressionNodeImpl) expression);

        MatcherAssert.assertThat(getQueryResult(filterExpression), is("select * from regprime_data re  where id = 1"));
    }

    @Test
    public void givenLogicalExpression_thenReturnQuery() throws FilterOptionException {
        ExpressionBuilderImpl expressionBuilder = new ExpressionBuilderImpl();
        Expression firstExpression = expressionBuilder.createExpression("id", ExpressionOperatorTypes.BINARY_OPERATOR.valueOf("EQ"), BigInteger.valueOf(1));
        Expression secondExpression = expressionBuilder.createExpression("reguvp", ExpressionOperatorTypes.BINARY_OPERATOR.valueOf("EQ"), "03187229");
        Expression logicalExpression = expressionBuilder.createExpression(firstExpression ,ExpressionOperatorTypes.BINARY_OPERATOR.valueOf("AND"), secondExpression);
        filterExpression = new FilterExpression((BinaryExpressionNodeImpl) logicalExpression);

        MatcherAssert.assertThat(getQueryResult(filterExpression), is("select * from regprime_data re  where (id = 1) and (reguvp = '03187229')"));
    }
    
    @Test
    public void givenThreeExpressions_thenReturnQuery() throws FilterOptionException {
        ExpressionBuilderImpl expressionBuilder = new ExpressionBuilderImpl();
        Expression firstSubExpression = expressionBuilder.createExpression("id", ExpressionOperatorTypes.BINARY_OPERATOR.valueOf("LE"), BigInteger.valueOf(5));
        Expression secondSubExpression = expressionBuilder.createExpression("crpcode", ExpressionOperatorTypes.BINARY_OPERATOR.valueOf("EQ"), "332220018");
        Expression firstExpression = expressionBuilder.createExpression(firstSubExpression ,ExpressionOperatorTypes.BINARY_OPERATOR.valueOf("AND"), secondSubExpression);
        Expression secondExpression = expressionBuilder.createExpression("id", ExpressionOperatorTypes.BINARY_OPERATOR.EQ, BigInteger.valueOf(7));
        Expression logicalExpression = expressionBuilder.createExpression(firstExpression ,ExpressionOperatorTypes.BINARY_OPERATOR.OR, secondExpression);
        filterExpression = new FilterExpression((BinaryExpressionNodeImpl) logicalExpression);

        MatcherAssert.assertThat(getQueryResult(filterExpression), is("select * from regprime_data re  where ((id <= 5) and (crpcode = '332220018')) or (id = 7)"));
    }

    @Test
    public void givenFunction_thenReturnQuery() throws FilterOptionException {
        filterExpression = new FilterExpression(getFunctionBinaryExpressionNode("SUBSTRINGOF"));
        MatcherAssert.assertThat(getQueryResult(filterExpression), is("select * from regprime_data re  where crpcode LIKE '%332%'"));

        filterExpression = new FilterExpression(getFunctionBinaryExpressionNode("STARTSWITH"));
        MatcherAssert.assertThat(getQueryResult(filterExpression), is("select * from regprime_data re  where crpcode LIKE '332%'"));

        filterExpression = new FilterExpression(getFunctionBinaryExpressionNode_endswith("ENDSWITH"));
        MatcherAssert.assertThat(getQueryResult(filterExpression), is("select * from regprime_data re  where crpcode LIKE '%20018'"));
    }

    private BinaryExpressionNodeImpl getFunctionBinaryExpressionNode(String function){
        NodeInfoImpl propertyNodeInfo = new NodeInfoImpl("propertyNode", ExpressionOperatorTypes.NODE_KIND.PROPERTY);
        FilterNodeInternal propertyNode = new PropertyNodeImpl("crpcode", propertyNodeInfo);

        NodeInfoImpl literalNodeInfo = new NodeInfoImpl("literalNode", ExpressionOperatorTypes.NODE_KIND.LITERAL);
        FilterNodeInternal literalNode = new LiteralNodeImpl("332", literalNodeInfo);

        List<FilterNodeInternal> parameters = new ArrayList<>();
        parameters.add(propertyNode);
        parameters.add(literalNode);
        NodeInfoImpl functionNodeInfo = new NodeInfoImpl(function, ExpressionOperatorTypes.NODE_KIND.FUNCTION);
        FunctionNodeImpl functionNode = new FunctionNodeImpl(function, parameters, functionNodeInfo);
        return new BinaryExpressionNodeImpl(functionNode, literalNode, functionNodeInfo);
    }

        
    private BinaryExpressionNodeImpl getFunctionBinaryExpressionNode_endswith(String function){
        NodeInfoImpl propertyNodeInfo = new NodeInfoImpl("propertyNode", ExpressionOperatorTypes.NODE_KIND.PROPERTY);
        FilterNodeInternal propertyNode = new PropertyNodeImpl("crpcode", propertyNodeInfo);

        NodeInfoImpl literalNodeInfo = new NodeInfoImpl("literalNode", ExpressionOperatorTypes.NODE_KIND.LITERAL);
        FilterNodeInternal literalNode = new LiteralNodeImpl("20018", literalNodeInfo);

        List<FilterNodeInternal> parameters = new ArrayList<>();
        parameters.add(propertyNode);
        parameters.add(literalNode);
        NodeInfoImpl functionNodeInfo = new NodeInfoImpl(function, ExpressionOperatorTypes.NODE_KIND.FUNCTION);
        FunctionNodeImpl functionNode = new FunctionNodeImpl(function, parameters, functionNodeInfo);
        return new BinaryExpressionNodeImpl(functionNode, literalNode, functionNodeInfo);
    }
    
    private String getQueryResult(FilterExpression filterExpression){
        QueryBuilderExpressionVisitor expressionVisitor = new QueryBuilderExpressionVisitor();
        filterExpression.accept(expressionVisitor, RegPrimeData.class);
        String newResultQuery="select "+ expressionVisitor.getTableNameInQuery("regPrimeData")+ " where " + expressionVisitor.getResult();            
        return newResultQuery;
    }
}

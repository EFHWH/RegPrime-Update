package com.bayer.cp.agronomicprescription.controllers.odata.filter;


import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import java.util.stream.Collector;
import java.util.stream.Collectors;

import com.bayer.cp.agronomicprescription.controllers.odata.config.ApplicationContextInstanceProvider;
import com.sap.cloud.sdk.service.prov.api.filter.ExpressionNode;
import com.sap.cloud.sdk.service.prov.api.filter.impl.BinaryExpressionNodeImpl;
import com.sap.cloud.sdk.service.prov.api.filter.impl.FunctionNodeImpl;
import com.sap.cloud.sdk.service.prov.api.filter.impl.LiteralNodeImpl;
import com.sap.cloud.sdk.service.prov.api.filter.impl.PropertyNodeImpl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class QueryBuilderExpressionVisitor implements ExpressionVisitor {

    private final Logger logger = LoggerFactory.getLogger(QueryBuilderExpressionVisitor.class);
    private StringBuilder stringBuilder = new StringBuilder();
    
    @Autowired
    private QueryProperties queryProperties= ApplicationContextInstanceProvider.getInstanceTyped(QueryProperties.class);

    @Override
    public String getTableNameInQuery(String entityName) {
        String tableName = "";
        try {
            tableName = queryProperties.getEntities().get(entityName);
        } catch (IllegalArgumentException e){
            logger.error("{}", e.toString());
        }
        return tableName;
    }

    @Override
    public void visitBinaryExpressionNode(BinaryExpressionNodeImpl binary, Class<?> clazz) {
	
        if (binary.getOperator().equals("AND") || binary.getOperator().equals("OR") ){
		
            stringBuilder.append("(");

				if(binary.getFirstChild() instanceof BinaryExpressionNodeImpl){    
					BinaryExpressionNodeImpl binaryFirstChild = (BinaryExpressionNodeImpl) binary.getFirstChild();
					visitBinaryExpressionNode(binaryFirstChild, clazz);
					stringBuilder.append(")");
				}else{
					FunctionNodeImpl binaryFirstChild = (FunctionNodeImpl) binary.getFirstChild();
					visitFunction(binaryFirstChild, clazz);
					stringBuilder.append(")");
				}
				
            BinaryOperator binaryOperator = new BinaryOperator(binary.getOperator());
            visitOperator(binaryOperator);
            stringBuilder.append("(");

				if(binary.getSecondChild() instanceof BinaryExpressionNodeImpl){    
					BinaryExpressionNodeImpl binarySecondChild = (BinaryExpressionNodeImpl) binary.getSecondChild();
					visitBinaryExpressionNode(binarySecondChild, clazz);

				}else{
					FunctionNodeImpl binarySecondChild = (FunctionNodeImpl) binary.getSecondChild();
					visitFunction(binarySecondChild, clazz);
				}

            stringBuilder.append(")");
			
        }else{
		
            List<ExpressionNode> functionNodeList = binary.getChildren().stream().filter(c -> c.getKind().toString().equals("FUNCTION")).collect(Collectors.toList());

            if(functionNodeList.size() > 0){
                visitFunction((FunctionNodeImpl) functionNodeList.get(0), clazz);
            }else{
                PropertyNodeImpl propNode = (PropertyNodeImpl) binary.getChildren().stream().filter(ExpressionNode::isPropertyNode).collect(toSingleton());
                Property property = new Property(propNode.getPath());
                visitProperty(property, clazz);
                BinaryOperator binaryOperator = new BinaryOperator(binary.getOperator());
                visitOperator(binaryOperator);
                LiteralNodeImpl litNode = (LiteralNodeImpl) binary.getChildren().stream().filter(ExpressionNode::isLiteralNode).collect(toSingleton());
                Literal literal = new Literal(litNode.getValue());
                visitLiteral(literal);                
            }
        }
    }

    @Override
    public void visitFunction(FunctionNodeImpl function, Class<?> clazz) {

        PropertyNodeImpl propNode = (PropertyNodeImpl) function.getChildren().stream()
                .filter(ExpressionNode::isPropertyNode).findAny().orElse(null);
        Property property = new Property(propNode.getPath());
        visitProperty(property, clazz);

        BinaryOperator binaryOperator = new BinaryOperator(function.getOperator());
        visitOperator(binaryOperator);

        LiteralNodeImpl litNode = (LiteralNodeImpl) function.getChildren().stream()
                .filter(ExpressionNode::isLiteralNode).findAny().orElse(null);
        Literal literal = new Literal(litNode.getValue());
        literal.setType(LiteralType.valueOf(binaryOperator.getContent()));
        visitLiteral(literal);
    }

    @Override
    public void visitProperty(Property property, Class<?> clazz) {
        String propertyName = queryProperties.getProperties().getOrDefault(property.getContent(),
                property.getContent());   

        boolean isString = isStringType(clazz, propertyName); 
        Map<String, String> propsToFormat = getPropsToFormat();
        if(propsToFormat.containsKey(propertyName)){
            propertyName = propsToFormat.get(propertyName);
        }

        if(isString ) {  
            stringBuilder.append("UPPER(").append(propertyName).append(")");
        } else {
            stringBuilder.append(propertyName);
        }
    }

    @Override
    public Map<String, String>  getPropsToFormat(){
        return queryProperties.getFormatprops();
    }
    

    private boolean isStringType(Class<?> clazz, String propertyName) {
        boolean isString = false;
        try {   
            Field field = clazz.getDeclaredField(propertyName);
            if (field.getType().equals(String.class)) {
                isString = true;
            }
        } catch (NoSuchFieldException | SecurityException e) {
            logger.error("#003 propertyName does not exist for the entity {}", e.getMessage());
        }
        return isString;
    }

    @Override
    public void visitLiteral(Literal literal) {    
        
        String filterText = String.valueOf(literal.getContent());

        if (literal.getContent() instanceof String) {

            String upperCaseText = filterText.toUpperCase();

            switch (literal.getType()) {
            case SUBSTRINGOF:
                stringBuilder.append("'%" + upperCaseText + "%'");
                break;
            case STARTSWITH:
                stringBuilder.append("'" + upperCaseText + "%'");
                break;
            case ENDSWITH:
                stringBuilder.append("'%" + upperCaseText + "'");
                break;
            case DEFAULT:
                stringBuilder.append("'" + upperCaseText + "'");
            }
        } else {
            stringBuilder.append("" + filterText + "");
        }
    }

    @Override
    public void visitOperator(BinaryOperator binary) {
        String operator = queryProperties.getOperators().get(binary.getContent());
        stringBuilder.append(" " + operator + " ");
    }

    @Override
    public String getResult(){
        String result = stringBuilder.toString();
        stringBuilder.setLength(0);
        logger.info(result);
        return result;
    }

    public static <T> Collector<T, ?, T> toSingleton() {
        return Collectors.collectingAndThen(
                Collectors.toList(),
                list -> {
                    if (list.size() != 1) {
                        throw new IllegalStateException();
                    }
                    return list.get(0);
                }
        );
    }
}


package com.bayer.cp.agronomicprescription.controllers.odata;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.bayer.cp.agronomicprescription.controllers.odata.config.ApplicationContextInstanceProvider;
import com.bayer.cp.agronomicprescription.controllers.odata.filter.Expression;
import com.bayer.cp.agronomicprescription.controllers.odata.filter.ExpressionVisitor;
import com.bayer.cp.agronomicprescription.controllers.odata.filter.FilterExpression;
import com.bayer.cp.agronomicprescription.controllers.odata.filter.FuntionFilterExpression;
import com.bayer.cp.agronomicprescription.controllers.odata.filter.QueryBuilderExpressionVisitor;
import com.bayer.cp.agronomicprescription.controllers.odata.model.CropCodeResponseDto;
import com.bayer.cp.agronomicprescription.controllers.odata.model.MaterialGrp3CodeToDesc;
import com.bayer.cp.agronomicprescription.controllers.odata.model.MaterialGrp4CodeToDesc;
import com.bayer.cp.agronomicprescription.controllers.odata.model.MaterialNumAndDesc;
import com.bayer.cp.agronomicprescription.controllers.odata.model.TargetCodeResponseDto;
import com.bayer.cp.agronomicprescription.controllers.odata.model.UploadExcel;
import com.bayer.cp.agronomicprescription.external.s4.AgronomicPrescriptionAdapter;
import com.bayer.cp.agronomicprescription.models.AccessRightsResult;
import com.bayer.cp.agronomicprescription.repositories.entities.CropCodeByMaterialGrp3;
import com.bayer.cp.agronomicprescription.repositories.entities.MaterialCodeByMaterialGrp3Grp4;
import com.bayer.cp.agronomicprescription.repositories.entities.NumberByMaterial;
import com.bayer.cp.agronomicprescription.repositories.entities.RegPrimeData;
import com.bayer.cp.agronomicprescription.repositories.entities.RegPrimeManualData;
import com.bayer.cp.agronomicprescription.repositories.entities.TargetCodeByMaterialGrp4;
import com.bayer.cp.agronomicprescription.services.CropCodeByMaterialGrp3Service;
import com.bayer.cp.agronomicprescription.services.MaterialCodeByMaterialGrp3Grp4Service;
import com.bayer.cp.agronomicprescription.services.NumberByMaterialService;
import com.bayer.cp.agronomicprescription.services.RegprimeDataService;
import com.bayer.cp.agronomicprescription.services.RegprimeManualDataService;
import com.bayer.cp.agronomicprescription.services.TargetCodeByMaterialGrp4Service;
import com.bayer.cp.agronomicprescription.services.exception.PayloadProcessException;
import com.sap.cloud.sdk.service.prov.api.EntityData;
import com.sap.cloud.sdk.service.prov.api.annotations.Function;
import com.sap.cloud.sdk.service.prov.api.filter.impl.BinaryExpressionNodeImpl;
import com.sap.cloud.sdk.service.prov.api.filter.impl.FunctionNodeImpl;
import com.sap.cloud.sdk.service.prov.api.operations.Create;
import com.sap.cloud.sdk.service.prov.api.operations.Delete;
import com.sap.cloud.sdk.service.prov.api.operations.Query;
import com.sap.cloud.sdk.service.prov.api.operations.Read;
import com.sap.cloud.sdk.service.prov.api.operations.Update;
import com.sap.cloud.sdk.service.prov.api.request.CreateRequest;
import com.sap.cloud.sdk.service.prov.api.request.DeleteRequest;
import com.sap.cloud.sdk.service.prov.api.request.OrderByExpression;
import com.sap.cloud.sdk.service.prov.api.request.QueryRequest;
import com.sap.cloud.sdk.service.prov.api.request.ReadRequest;
import com.sap.cloud.sdk.service.prov.api.request.UpdateRequest;
import com.sap.cloud.sdk.service.prov.api.response.CreateResponse;
import com.sap.cloud.sdk.service.prov.api.response.DeleteResponse;
import com.sap.cloud.sdk.service.prov.api.response.ErrorResponse;
import com.sap.cloud.sdk.service.prov.api.response.QueryResponse;
import com.sap.cloud.sdk.service.prov.api.response.ReadResponse;
import com.sap.cloud.sdk.service.prov.api.response.UpdateResponse;

import com.sap.cloud.sdk.service.prov.api.response.OperationResponse;
import com.sap.cloud.sdk.service.prov.api.request.OperationRequest;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

//@TODO Class needs refactoring
public class AgronomicPrescriptionOdataService {

    private static final String ODATA_SRV_NAME = "agronomicprescription";
    private static final String ENTITY_REGPRIME = "regPrimeData";
    private static final String ENTITY_REGPRIME_MANUAL = "regPrimeManualData";
    private static final String ENTITY_MATGRP3GRP4 = "materialGrp3Grp4";
    private static final String ENTITY_NUMBERBYMAT = "numberbyMaterials";
    private static final String ENTITY_GROPCODEBYGRP3 = "cropCodeByMaterialGrp3";
    private static final String ENTITY_TARGETCODEBYGRP4 = "targetCodeByMaterialGrp4";
    // TODO: BAD NAMES FOR ENTITIES: Should be renamed without get...
    private static final String ENTITY_MATDESC = "getMaterialDesc";
    private static final String ENTITY_MATGRP3DESC = "getGrp3MaterialDesc";
    private static final String ENTITY_MATGRP4DESC = "getGrp4MaterialDesc";
    private static final String UPLOAD_EXCEL_SHEET = "uploadExcel";

    private final Logger logger = LoggerFactory.getLogger(getClass());
    static ObjectMapper mapper = new ObjectMapper();
    private RegprimeDataService regprimeDataService = ApplicationContextInstanceProvider
            .getInstanceTyped(RegprimeDataService.class);
    private RegprimeManualDataService regprimeManualDataService = ApplicationContextInstanceProvider
            .getInstanceTyped(RegprimeManualDataService.class);
    private NumberByMaterialService numberByMaterialService = ApplicationContextInstanceProvider
            .getInstanceTyped(NumberByMaterialService.class);
    private CropCodeByMaterialGrp3Service cropCodeByMaterialGrp3Service = ApplicationContextInstanceProvider
            .getInstanceTyped(CropCodeByMaterialGrp3Service.class);
    private TargetCodeByMaterialGrp4Service targetCodeByMaterialGrp4Service = ApplicationContextInstanceProvider
            .getInstanceTyped(TargetCodeByMaterialGrp4Service.class);
    private MaterialCodeByMaterialGrp3Grp4Service materialCodeByMaterialGrp3Grp4Service = ApplicationContextInstanceProvider
            .getInstanceTyped(MaterialCodeByMaterialGrp3Grp4Service.class);
    private AgronomicPrescriptionAdapter s4HanaService = ApplicationContextInstanceProvider
            .getInstanceTyped(AgronomicPrescriptionAdapter.class);

    private final ErrorResponse clientErrorResponse = ErrorResponse.getBuilder()
            .setMessage("Entry not found in Database").setStatusCode(404).response();

    private ReadResponse handleReadResponse(Object object) {
        return object == null ? ReadResponse.setError(clientErrorResponse)
                : ReadResponse.setSuccess().setData(object).response();
    }

    private UpdateResponse handleUpdateResponse(boolean isUpdateAllowed) {
        return isUpdateAllowed ? UpdateResponse.setSuccess().response() : UpdateResponse.setError(clientErrorResponse);
    }

    //////////////////////////// regPrimeManualData Operation
    //////////////////////////// Method//////////////////////////////////////////////

    @Query(serviceName = ODATA_SRV_NAME, entity = ENTITY_REGPRIME_MANUAL)
    public QueryResponse getRegPrimeManualData(QueryRequest request) {
        List<RegPrimeManualData> regPrimeDataList = null;
        if (request.getQueryExpression() != null || CollectionUtils.isNotEmpty(request.getOrderByProperties())) {
            logger.info("#111 order by properties {}", request.getOrderByProperties().toString());

            String result = ""; // Binary Implementation
            result = expressionNodeImpl(request, RegPrimeManualData.class);

            regPrimeDataList = regprimeManualDataService.findByVisitorFilter(result);
            return QueryResponse.setSuccess().setData(regPrimeDataList).response();

        } else { // Fetch all Data
            regPrimeDataList = regprimeManualDataService.findAll();
            return QueryResponse.setSuccess().setData(regPrimeDataList).response();
        }
    }

    @Read(serviceName = ODATA_SRV_NAME, entity = ENTITY_REGPRIME)
    public ReadResponse getRegPrimeManualDataById(ReadRequest request) {
        Long id = (Long) request.getKeys().get("id");
        RegPrimeManualData regPrimeManualData = regprimeManualDataService.findById(id);
        return handleReadResponse(regPrimeManualData);
    }

    /**
     * Generic method to upload data to a table by using entityName
     */
    @Create(serviceName = ODATA_SRV_NAME, entity = UPLOAD_EXCEL_SHEET)
    public CreateResponse createMultiRegManualData(CreateRequest request) {
        UploadExcel uploadExcel = request.getDataAs(UploadExcel.class);
        String payload = uploadExcel.getPayload();
        String entityName = uploadExcel.getEntityName();
        Map<String, List<String>> responseMessage = new HashMap<>();
        try {
            if (StringUtils.isEmpty(payload)) {
                ErrorResponse errorResponse = ErrorResponse.getBuilder().setMessage("Please upload some data")
                        .setStatusCode(404).response();
                return CreateResponse.setError(errorResponse);
            }
            if (entityName.equals("RegPrimeManualData")) {
                List<RegPrimeManualData> data = regprimeManualDataService.mapExcelDataToEntity(payload);
                responseMessage = regprimeManualDataService.validateAndSaveEntities(data);
            }
        } catch (PayloadProcessException e) {
            ErrorResponse errorResponse = ErrorResponse.getBuilder().setMessage(e.getLocalizedMessage())
                    .setStatusCode(404).response();
            return CreateResponse.setError(errorResponse);
        }
        /**
         * Apache Onlingo CreateRepsone body, requires response of that ENTITY TYPE, i.e
         * here "UploadExcel" only.  We can send custom information in the headers only
         * when the POST  request is success with status code, 201 created .
         */
        uploadExcel.setPayload(" ");
        return CreateResponse.setSuccess().setData(uploadExcel).addHeaders(responseMessage).response();
    }

    //////////////////////////// regPrimeData Operation
    //////////////////////////// Method//////////////////////////////////////////////

    @Query(serviceName = ODATA_SRV_NAME, entity = ENTITY_REGPRIME)
    public QueryResponse getRegPrimeData(QueryRequest request) {
        List<RegPrimeData> regPrimeDataList = null;
        if (request.getQueryExpression() != null || CollectionUtils.isNotEmpty(request.getOrderByProperties())) { // $filter
                                                                                                                  // regnum
                                                                                                                  // eq
                                                                                                                  // 123parameter
                                                                                                                  // implementation
            logger.info("#111 order by properties {}", request.getOrderByProperties().toString());

            String result = ""; // Binary Implementation
            result = expressionNodeImpl(request, RegPrimeData.class);
            // order by cropCODE asc
            regPrimeDataList = regprimeDataService.findByVisitorFilter(result);
            return QueryResponse.setSuccess().setData(regPrimeDataList).response();

        } else { // Fetch all Data
            regPrimeDataList = regprimeDataService.findAll();
            return QueryResponse.setSuccess().setData(regPrimeDataList).response();
        }
    }

    @Read(serviceName = ODATA_SRV_NAME, entity = ENTITY_REGPRIME)
    public ReadResponse getRegPrimeDataById(ReadRequest request) {
        Long id = (Long) request.getKeys().get("id");
        RegPrimeData regPrimeData = regprimeDataService.findById(id);
        return handleReadResponse(regPrimeData);
    }

    ////////////////////////// regPrimeData Operation Method
    ////////////////////////// End//////////////////////////////

    ////////////////////////// Result table MaterialCodeByGrp3Grp4 Operation Method
    ////////////////////////// Start//////////////////////////////

    @Query(serviceName = ODATA_SRV_NAME, entity = ENTITY_MATGRP3GRP4)
    public QueryResponse getMaterialCodeByGrp3Grp4(QueryRequest request) {
        List<MaterialCodeByMaterialGrp3Grp4> materialCodeByMaterialGrp3Grp4 = null;

        if (request.getQueryExpression() != null || CollectionUtils.isNotEmpty(request.getOrderByProperties())) { // $filter
                                                                                                                  // parameter
                                                                                                                  // implementation
            String result = ""; // Binary Implementation
            result = expressionNodeImpl(request, MaterialCodeByMaterialGrp3Grp4.class);
            materialCodeByMaterialGrp3Grp4 = materialCodeByMaterialGrp3Grp4Service.findByVisitorFilter(result);
            return QueryResponse.setSuccess().setData(materialCodeByMaterialGrp3Grp4).response();

        } else { // Fetch all Data
            materialCodeByMaterialGrp3Grp4 = materialCodeByMaterialGrp3Grp4Service.findAllIncludingRemoved();
            return QueryResponse.setSuccess().setData(materialCodeByMaterialGrp3Grp4).response();
        }
    }

    @Read(serviceName = ODATA_SRV_NAME, entity = ENTITY_MATGRP3GRP4)
    public ReadResponse getMaterialCodeByGrp3Grp4ById(ReadRequest request) {
        Long id = (Long) request.getKeys().get("id");
        MaterialCodeByMaterialGrp3Grp4 materialCodeByMaterialGrp3Grp4 = materialCodeByMaterialGrp3Grp4Service
                .findById(id);
        return handleReadResponse(materialCodeByMaterialGrp3Grp4);
    }

    @Update(serviceName = ODATA_SRV_NAME, entity = ENTITY_MATGRP3GRP4)
    public UpdateResponse updateMaterialCodeByGrp3Grp4ById(UpdateRequest request) {
        Long id = (Long) request.getKeys().get("id");
        // retrieve from request: the data to modify
        EntityData entityDataFromRequest = request.getData();
        // convert EntityData to POJO
        MaterialCodeByMaterialGrp3Grp4 materialCodeByMaterialGrp3Grp4FromRequest = entityDataFromRequest
                .as(MaterialCodeByMaterialGrp3Grp4.class);
        // retrieve from database: the MaterialCodeByMaterialGrp3Grp4 to modify
        boolean isUpdateAllowed = materialCodeByMaterialGrp3Grp4Service
                .updateMaterialCodeByMaterialGrp3Grp4(materialCodeByMaterialGrp3Grp4FromRequest, id);
        return handleUpdateResponse(isUpdateAllowed);
    }

    @Create(serviceName = ODATA_SRV_NAME, entity = ENTITY_MATGRP3GRP4)
    public CreateResponse createMaterialCodeByGrp3Grp4ById(CreateRequest request) {
        MaterialCodeByMaterialGrp3Grp4 materialCodeByMaterialGrp3Grp4ToCreate = request
                .getDataAs(MaterialCodeByMaterialGrp3Grp4.class);
        MaterialCodeByMaterialGrp3Grp4 materialCodeByMaterialGrp3Grp4Created = materialCodeByMaterialGrp3Grp4Service
                .saveMaterialCodeByMaterialGrp3Grp4Manual(materialCodeByMaterialGrp3Grp4ToCreate);
        return CreateResponse.setSuccess().setData(materialCodeByMaterialGrp3Grp4Created).response();
    }

    @Delete(serviceName = ODATA_SRV_NAME, entity = ENTITY_MATGRP3GRP4)
    public DeleteResponse deleteMaterialCodeByGrp3Grp4ById(DeleteRequest request) {
        Long id = (Long) request.getKeys().get("id");
        materialCodeByMaterialGrp3Grp4Service.deleteById(id);
        return DeleteResponse.setSuccess().response();
    }

    ////////////////////////// Result Table MaterialCodeByGrp3Grp4 Operation Method
    ////////////////////////// End//////////////////////////////

    ////////////////////////// numberbyMaterials Operation Method
    ////////////////////////// //////////////////////////////

    @Query(serviceName = ODATA_SRV_NAME, entity = ENTITY_NUMBERBYMAT)
    public QueryResponse getNumberBymaterialCode(QueryRequest request) {
        List<NumberByMaterial> numberBymaterial = null;
        if (request.getQueryExpression() != null || CollectionUtils.isNotEmpty(request.getOrderByProperties())) { // $filter
                                                                                                                  // parameter
                                                                                                                  // implementation
            String result = ""; // Binary Implementation
            result = expressionNodeImpl(request, NumberByMaterial.class);
            numberBymaterial = numberByMaterialService.findByVisitorFilter(result);
            return QueryResponse.setSuccess().setData(numberBymaterial).response();

        } else { // Fetch all Data

            numberBymaterial = numberByMaterialService.findAll();
            return QueryResponse.setSuccess().setData(numberBymaterial).response();
        }
    }

    @Read(serviceName = ODATA_SRV_NAME, entity = ENTITY_NUMBERBYMAT)
    public ReadResponse getNumberBymaterialCodeById(ReadRequest request) {
        Long id = (Long) request.getKeys().get("id");
        NumberByMaterial numberByMaterial = numberByMaterialService.findById(id);
        return handleReadResponse(numberByMaterial);
    }

    @Update(serviceName = ODATA_SRV_NAME, entity = ENTITY_NUMBERBYMAT)
    public UpdateResponse updateNumberBymaterialCode(UpdateRequest request) {
        Long id = (Long) request.getKeys().get("id");
        // retrieve from request: the data to modify
        EntityData entityDataFromRequest = request.getData();
        // convert EntityData to POJO
        NumberByMaterial numberByMaterialRequest = entityDataFromRequest.as(NumberByMaterial.class);
        // retrieve from database: the NumberByMaterial to modify
        boolean isUpdateAllowed = numberByMaterialService.updateNumberBymaterialCode(numberByMaterialRequest, id);
        return handleUpdateResponse(isUpdateAllowed);
    }

    ////////////////////////// numberbyMaterials Operation Method
    ////////////////////////// End//////////////////////////////

    ////////////////////////// CropCodeByMaterialGrp3 Operation Method
    ////////////////////////// //////////////////////////////

    @Query(serviceName = ODATA_SRV_NAME, entity = ENTITY_GROPCODEBYGRP3)
    public QueryResponse getCropCodeByMaterialGrp3(QueryRequest request) {
        List<CropCodeByMaterialGrp3> cropCodeByMaterialGrp3 = null;
        if (request.getQueryExpression() != null || CollectionUtils.isNotEmpty(request.getOrderByProperties())) { // $filter
                                                                                                                  // parameter
                                                                                                                  // implementation
            String result = ""; // Binary Implementation
            result = expressionNodeImpl(request, CropCodeByMaterialGrp3.class);
            cropCodeByMaterialGrp3 = cropCodeByMaterialGrp3Service.findByVisitorFilter(result);
            return QueryResponse.setSuccess().setData(cropCodeByMaterialGrp3).response();

        } else { // Fetch all Data

            cropCodeByMaterialGrp3 = cropCodeByMaterialGrp3Service.findAll();
            return QueryResponse.setSuccess().setData(cropCodeByMaterialGrp3).response();
        }

    }

    @Read(serviceName = ODATA_SRV_NAME, entity = ENTITY_GROPCODEBYGRP3)
    public ReadResponse getCropCodeByMaterialGrp3ById(ReadRequest request) {
        Long id = (Long) request.getKeys().get("id");
        CropCodeByMaterialGrp3 cropCodeByMaterialGrp3 = cropCodeByMaterialGrp3Service.findById(id);
        return handleReadResponse(cropCodeByMaterialGrp3);
    }

    @Update(serviceName = ODATA_SRV_NAME, entity = ENTITY_GROPCODEBYGRP3)
    public UpdateResponse updateCropCodeByMaterialGrp3(UpdateRequest request) {
        Long id = (Long) request.getKeys().get("id");
        // retrieve from request: the data to modify
        EntityData entityDataFromRequest = request.getData();
        // convert EntityData to POJO
        CropCodeByMaterialGrp3 cropCodeByMaterialGrp3FromRequest = entityDataFromRequest
                .as(CropCodeByMaterialGrp3.class);
        // retrieve from database: the CropCodeByMaterialGrp3 to modify
        boolean isUpdateAllowed = cropCodeByMaterialGrp3Service
                .updateCropCodeByMaterialGrp3(cropCodeByMaterialGrp3FromRequest, id);
        return handleUpdateResponse(isUpdateAllowed);
    }

    @Create(serviceName = ODATA_SRV_NAME, entity = ENTITY_GROPCODEBYGRP3)
    public CreateResponse createCropCodeByMaterialGrp3(CreateRequest request) {
        CropCodeByMaterialGrp3 cropCodeByMaterialGrp3ToCreate = request.getDataAs(CropCodeByMaterialGrp3.class);
        CropCodeResponseDto cropCodeResponseDto = cropCodeByMaterialGrp3Service
                .saveCropCodeByMaterialGrp3Manual(cropCodeByMaterialGrp3ToCreate);
        List<String> errors = cropCodeResponseDto.getErrorMessage();
        if (CollectionUtils.isNotEmpty(errors)) {
            ErrorResponse errorResponse = ErrorResponse.getBuilder().setMessage(String.join(";  ", errors))
                    .setStatusCode(404).response();
            return CreateResponse.setError(errorResponse);
        }      

        return CreateResponse.setSuccess().setData(cropCodeResponseDto.getCropCode()).response();
    }

    @Delete(serviceName = ODATA_SRV_NAME, entity = ENTITY_GROPCODEBYGRP3)
    public DeleteResponse deleteCropCodeByMaterialGrp3ById(DeleteRequest request) {
        Long id = (Long) request.getKeys().get("id");
        cropCodeByMaterialGrp3Service.deleteById(id);
        return DeleteResponse.setSuccess().response();
    }

    /////////////////////////////// CropCodeByMaterialGrp3 operation method
    /////////////////////////////// End//////////////////////////////////////

    ////////////////////////// TargetCodeByMaterialGrp4 Operation Method
    ////////////////////////// //////////////////////////////

    @Query(serviceName = ODATA_SRV_NAME, entity = ENTITY_TARGETCODEBYGRP4)
    public QueryResponse getTargetCodeByMaterialGrp4(QueryRequest request) {

        List<TargetCodeByMaterialGrp4> targetCodeByMaterialGrp4 = null;

        if (request.getQueryExpression() != null || CollectionUtils.isNotEmpty(request.getOrderByProperties())) { // $filter
                                                                                                                  // parameter
                                                                                                                  // implementation
            String result = ""; // Binary Implementation
            result = expressionNodeImpl(request, TargetCodeByMaterialGrp4.class);
            targetCodeByMaterialGrp4 = targetCodeByMaterialGrp4Service.findByVisitorFilter(result);
            return QueryResponse.setSuccess().setData(targetCodeByMaterialGrp4).response();

        } else { // Fetch all Data

            targetCodeByMaterialGrp4 = targetCodeByMaterialGrp4Service.findAll();
            return QueryResponse.setSuccess().setData(targetCodeByMaterialGrp4).response();
        }

    }

    @Read(serviceName = ODATA_SRV_NAME, entity = ENTITY_TARGETCODEBYGRP4)
    public ReadResponse getTargetCodeByMaterialGrp4ById(ReadRequest request) {
        Long id = (Long) request.getKeys().get("id");
        TargetCodeByMaterialGrp4 targetCodeByMaterialGrp4 = targetCodeByMaterialGrp4Service.findById(id);
        return handleReadResponse(targetCodeByMaterialGrp4);
    }

    @Update(serviceName = ODATA_SRV_NAME, entity = ENTITY_TARGETCODEBYGRP4)
    public UpdateResponse updateTargetCodeByMaterialGrp4(UpdateRequest request) {
        Long id = (Long) request.getKeys().get("id");
        // retrieve from request: the data to modify
        EntityData entityDataFromRequest = request.getData();
        // convert EntityData to POJO
        TargetCodeByMaterialGrp4 targetCodeByMaterialGrp4FromRequest = entityDataFromRequest
                .as(TargetCodeByMaterialGrp4.class);
        // retrieve from database: the TargetCodeByMaterialGrp4 to modify
        boolean isUpdateAllowed = targetCodeByMaterialGrp4Service
                .updateTargetCodeByMaterialGrp4(targetCodeByMaterialGrp4FromRequest, id);
        return handleUpdateResponse(isUpdateAllowed);
    }

    @Create(serviceName = ODATA_SRV_NAME, entity = ENTITY_TARGETCODEBYGRP4)
    public CreateResponse createTargetCodeByMaterialGrp4(CreateRequest request) {
        TargetCodeByMaterialGrp4 targetCodeByMaterialGrp4ToCreate = request.getDataAs(TargetCodeByMaterialGrp4.class);
        TargetCodeResponseDto targetCodeResponseDto = targetCodeByMaterialGrp4Service
                .saveTargetCodeByMaterialGrp4Manual(targetCodeByMaterialGrp4ToCreate);
        List<String> errors = targetCodeResponseDto.getErrorMessage();
        if (CollectionUtils.isNotEmpty(errors)) {
            ErrorResponse errorResponse = ErrorResponse.getBuilder().setMessage(String.join(";  ", errors))
                    .setStatusCode(404).response();
            return CreateResponse.setError(errorResponse);
        }
        return CreateResponse.setSuccess().setData(targetCodeResponseDto.getTargetCode()).response();
    }

    @Delete(serviceName = ODATA_SRV_NAME, entity = ENTITY_TARGETCODEBYGRP4)
    public DeleteResponse deleteTargetCodeByMaterialGrp4ById(DeleteRequest request) {
        Long id = (Long) request.getKeys().get("id");
        targetCodeByMaterialGrp4Service.deleteById(id);
        return DeleteResponse.setSuccess().response();
    }

    /////////////////////////////// TargetCodeByMaterialGrp4 operation method
    /////////////////////////////// End//////////////////////////////////////

    private String expressionNodeImpl(QueryRequest request, Class<?> clazz) { // check instance of FunctionNodeImpl and
        // BinaryExpressionNodeImpl and then result output query
        Expression expression = null;
        String entityName = request.getEntityName();

        ExpressionVisitor queryVisitor = new QueryBuilderExpressionVisitor();
        String tableNameQuery = queryVisitor.getTableNameInQuery(entityName); // * from tableName t
        String sqlQuery = "";

        if (request.getQueryExpression() != null) {
            if (request.getQueryExpression() instanceof FunctionNodeImpl) { // Funtion Implementation
                FunctionNodeImpl topfunctionNode = (FunctionNodeImpl) request.getQueryExpression();
                expression = new FuntionFilterExpression(topfunctionNode);

            } else { // Binary Implementation
                BinaryExpressionNodeImpl topBinaryNode = (BinaryExpressionNodeImpl) request.getQueryExpression();
                expression = new FilterExpression(topBinaryNode);
                if (expression != null) {
                    expression.accept(queryVisitor, clazz);
                    sqlQuery = " WHERE " + queryVisitor.getResult();
                }
            }
        }

        if (CollectionUtils.isNotEmpty(request.getOrderByProperties())) {
            List<OrderByExpression> orderbyProps = request.getOrderByProperties();
            List<String> props = new ArrayList<>(); // [crpName ASC, mvr3 DESC]

            for (OrderByExpression orderByProp : orderbyProps) {
                String orderType = orderByProp.isDescending() ? " DESC" : " ASC";
                String propName = orderByProp.getOrderByProperty();
                Map<String, String> formatProps = queryVisitor.getPropsToFormat();
                if (formatProps.containsKey(propName)) {
                    propName = formatProps.get(propName);
                }
                String prop = propName.concat(orderType);
                props.add(prop);
            }
            sqlQuery = sqlQuery.concat(" ORDER BY ").concat(String.join(", ", props));
        }
        logger.info("#444 sql query is{}", tableNameQuery + sqlQuery);
        return tableNameQuery + sqlQuery;
    }

    /////// get Materail Description by MaterailNumber from s4hana system for
    /////// validation ////

    @Read(serviceName = ODATA_SRV_NAME, entity = ENTITY_MATDESC)
    public ReadResponse getMaterialDescriptionByMaterailNumber(ReadRequest request) {
        String matNr = (String) request.getKeys().get("matNr");
        String materialDesc = s4HanaService.getMakTxForMaterialNumber(matNr);
        MaterialNumAndDesc.builder().matNr(matNr).makTx(materialDesc).build();
        return ReadResponse.setSuccess().setData(MaterialNumAndDesc.builder().matNr(matNr).makTx(materialDesc).build())
                .response();
    }

    /////// get Group Materail Description by groupMaterailNumber from s4hana system
    /////// for validation ////

    @Read(serviceName = ODATA_SRV_NAME, entity = ENTITY_MATGRP3DESC)
    public ReadResponse getGrp3MaterialDescriptionByGrp3MaterailNumber(ReadRequest request) {
        String mvGr3 = (String) request.getKeys().get("mvGr3");
        logger.info("#123 mvGr3 Number : {}", mvGr3);
        MaterialGrp3CodeToDesc grp3Material = s4HanaService.getDescription3ForMvGr3(mvGr3);
        logger.info("#124  grp3MaterialDesc: {} ", grp3Material);
        if (grp3Material == null) {
            return ReadResponse.setError(ErrorResponse.getBuilder()
                    .setMessage("Mvgr3 is not valid as it does not exist in S4").setStatusCode(400).response());
        }

        return ReadResponse.setSuccess().setData(grp3Material).response();
    }

    @Query(serviceName = ODATA_SRV_NAME, entity = ENTITY_MATGRP3DESC)
    public QueryResponse getAllS4Mvgr3(QueryRequest request) {

        List<MaterialGrp3CodeToDesc> mvgr3s = s4HanaService.getAllMvgr3();
        return QueryResponse.setSuccess().setData(mvgr3s).response();
    }

    @Read(serviceName = ODATA_SRV_NAME, entity = ENTITY_MATGRP4DESC)
    public ReadResponse getGrp4MaterialDescriptionByGrp4MaterailNumber(ReadRequest request) {
        String mvGr4 = (String) request.getKeys().get("mvGr4");
        MaterialGrp4CodeToDesc grp4Material = s4HanaService.getDescription4ForMvGr4(mvGr4);
        logger.info(" grp4materialDesc: {}", grp4Material);
        if (grp4Material == null) {
            return ReadResponse.setError(ErrorResponse.getBuilder()
                    .setMessage("Mvgr4 is not valid as it does not exist in S4").setStatusCode(400).response());
        }
        return ReadResponse.setSuccess().setData(grp4Material).response();
    }

    @Query(serviceName = ODATA_SRV_NAME, entity = ENTITY_MATGRP4DESC)
    public QueryResponse getAllS4Mvgr4(QueryRequest request) {

        List<MaterialGrp4CodeToDesc> mvgr4s = s4HanaService.getAllMvgr4();
        return QueryResponse.setSuccess().setData(mvgr4s).response();
    }

    @Function(serviceName = ODATA_SRV_NAME, Name = "getAccessSetting")
    public OperationResponse getAccessSetting(OperationRequest request) {
        AccessRightsResult accessRightsResult = new AccessRightsResult();
        Collection<? extends GrantedAuthority> authorities =  SecurityContextHolder.getContext().getAuthentication().getAuthorities();
        logger.info("Number of authorities: {}", authorities.size());
        final boolean hasChangeAccess;
        final boolean hasUploadAccess;
        hasChangeAccess = authorities.stream()
            .anyMatch(item -> item.getAuthority().contains("Create") || item.getAuthority().contains("Edit"));
        
        hasUploadAccess = authorities.stream()
            .anyMatch(item -> item.getAuthority().contains("UploadExcel"));    
        
        if (hasChangeAccess) {
            accessRightsResult.setHasChangeAccess(true);

        } else {
            accessRightsResult.setHasChangeAccess(false);
        }

        if (hasUploadAccess) {
            accessRightsResult.setHasUploadAccess(true);

        } else {
            accessRightsResult.setHasUploadAccess(false);
        }

        @SuppressWarnings("unchecked")
        Map<String, Object> complex = mapper.convertValue(accessRightsResult, Map.class);
        return OperationResponse.setSuccess().setComplexData(Collections.singletonList(complex)).response();

    }
}

package com.bayer.cp.agronomicprescription.controllers.rest;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;

import com.bayer.cp.agronomicprescription.controllers.odata.model.MaterialGrp3CodeToDesc;
import com.bayer.cp.agronomicprescription.controllers.odata.model.MaterialGrp4CodeToDesc;
import com.bayer.cp.agronomicprescription.controllers.rest.exceptions.ApiError;
import com.bayer.cp.agronomicprescription.external.s4.AgronomicPrescriptionAdapter;
import com.bayer.cp.agronomicprescription.external.s4.S4AgronomicPrescriptionException;
import com.bayer.cp.agronomicprescription.repositories.entities.MaterialCodeByMaterialGrp3Grp4;
import com.bayer.cp.agronomicprescription.services.MaterialCodeByMaterialGrp3Grp4Service;
import com.bayer.cp.agronomicprescription.services.RegprimeDataService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/rest/s4")
public class S4HanaController {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Inject
    private AgronomicPrescriptionAdapter s4HanaService;

    @Inject
    private MaterialCodeByMaterialGrp3Grp4Service materialCodeByMaterialGrp3Grp4Service;

    @Inject
    private RegprimeDataService regprimeDataService;

    @PostMapping("regulatory")
    public ResponseEntity<?> pushMaterialCodeByMaterialGrp3Grp4ToS4() {
        ResponseEntity<?> response = ResponseEntity.status(HttpStatus.CREATED).build();
        ApiError apiError = new ApiError(HttpStatus.INTERNAL_SERVER_ERROR, "Error pushing data to s4",
                new ArrayList<String>());
        
        try {
            List<MaterialCodeByMaterialGrp3Grp4> regulatoryTable = materialCodeByMaterialGrp3Grp4Service.findAll(false);
            logger.info("{} entries found to push to s4", regulatoryTable.size());
            Long insertedEntries = s4HanaService.pushMaterialCodeByMaterialGrp3Grp4(regulatoryTable);
            logger.info("{} entries pushed to s4", insertedEntries);
        } catch (S4AgronomicPrescriptionException ex) {
            logger.error("Error while pushing data to s4", ex);
            apiError.getErrors().add("Httpstatus: " + ex.getStatuscode());
            apiError.getErrors().add(ex.getLocalizedMessage());
        } catch (Throwable t) {
            logger.error("Error while pushing data to s4", t);
            apiError.getErrors().add(t.getLocalizedMessage());
        } 

        //in case of errors, change response entity to error
        if(!apiError.getErrors().isEmpty()){
            response = ResponseEntity.status(apiError.getHttpStatus()).body(apiError);
        }
        
        return response;
    }

    @PostMapping("material")
    public ResponseEntity<?> fetchMaterials() {
        ResponseEntity<?> response = ResponseEntity.status(HttpStatus.CREATED).build();
        ApiError apiError = new ApiError(HttpStatus.INTERNAL_SERVER_ERROR, "Error fetching materials from s4",
                new ArrayList<String>());
        
        try {
            regprimeDataService.updateMaterials();
        } catch (S4AgronomicPrescriptionException ex) {
            logger.error("Error while fetching material from s4", ex);
            apiError.getErrors().add("Httpstatus: " + ex.getStatuscode());
            apiError.getErrors().add(ex.getLocalizedMessage());
        } catch (Throwable t) {
            logger.error("Error while fetching material from s4", t);
            apiError.getErrors().add(t.getLocalizedMessage());
        } 

        //in case of errors, change response entity to error
        if(!apiError.getErrors().isEmpty()){
            response = ResponseEntity.status(apiError.getHttpStatus()).body(apiError);
        }
        
        return response;
    }

    @GetMapping("/mvgr3")
    public ResponseEntity<Object> getMvgr3FromS4() {
        List<MaterialGrp3CodeToDesc> response =  s4HanaService.getAllMvgr3();
        return ResponseEntity.ok().body(response);
    }

    @GetMapping("/mvgr4")
    public ResponseEntity<Object> getMvgr4FromS4() {
        List<MaterialGrp4CodeToDesc> response =  s4HanaService.getAllMvgr4();     
        return ResponseEntity.ok().body(response);
    }
}

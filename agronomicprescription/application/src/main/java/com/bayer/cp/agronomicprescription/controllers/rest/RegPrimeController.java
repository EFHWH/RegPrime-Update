package com.bayer.cp.agronomicprescription.controllers.rest;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;

import com.bayer.cp.agronomicprescription.controllers.rest.exceptions.ApiError;
import com.bayer.cp.agronomicprescription.external.regprime.RegprimeAdapter;
import com.bayer.cp.agronomicprescription.external.regprime.RegprimeException;
import com.bayer.cp.agronomicprescription.repositories.entities.RegPrimeData;
import com.bayer.cp.agronomicprescription.repositories.entities.RegPrimeManualData;
import com.bayer.cp.agronomicprescription.services.RegprimeDataService;
import com.bayer.cp.agronomicprescription.services.RegprimeManualDataService;
import com.bayer.cp.agronomicprescription.services.exception.PayloadProcessException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.bayer.cp.agronomicprescription.controllers.odata.model.UploadResponseDto;

@RestController
@RequestMapping("/api/rest/regprime")
public class RegPrimeController {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Inject
    private RegprimeDataService regprimeDataService;

    @Inject
    private RegprimeManualDataService regprimeManualDataService;

    @Inject
    private RegprimeAdapter regprimeAdapter;

    @PostMapping("/update")
    public ResponseEntity<?> executeRegPrimeScheduledJobToFetchData() {
        logger.info("Regprime Data will be fetched");

        ResponseEntity<?> response = ResponseEntity.status(HttpStatus.CREATED).build();
        ApiError apiError = new ApiError(HttpStatus.INTERNAL_SERVER_ERROR,
                "Error while fetching and processing regprime data", new ArrayList<String>());

        try {
            List<RegPrimeData> regPrimeData = regprimeAdapter.getRegprimeData();
            logger.info("{} records fetched from regrpime", regPrimeData.size());

            if (regPrimeData.isEmpty()) {
                logger.error("Regprimedata is empty. Do not save regprime data and keep old data");
                apiError.getErrors().add("Regprime data is empty");
            } else {
                regprimeDataService.saveRegprimeData(regPrimeData);
            }

        } catch (RegprimeException ex) {
            logger.error("Error fetching regprime data", ex);
            if (ex.hasException()) {
                apiError.getErrors().add(ex.getException().getLocalizedMessage());
            }
            if (ex.hasResponse()) {
                apiError.getErrors().add("Regprime HttpStatus: " + ex.getResponse().toString());
            }
        } catch (Throwable t) {
            logger.error("Error fetching regprime data", t);
            apiError.getErrors().add(t.getLocalizedMessage());
        }

        // in case of errors, change response entity to error
        if (!apiError.getErrors().isEmpty()) {
            StringBuffer sb = new StringBuffer("Regprime fetching and processing contains errors - ");
            for (String s : apiError.getErrors()) {
                sb.append("Error : ").append(s);
            }
            logger.error(sb.toString());
            response = ResponseEntity.status(apiError.getHttpStatus()).body(apiError);
        }

        return response;
    }

    @PostMapping("/upload")
    public ResponseEntity<?> uploadManualData(@RequestBody UploadResponseDto dto)  throws PayloadProcessException{
        List<RegPrimeManualData> data = regprimeManualDataService.mapExcelDataToEntity(dto.getData());
        Map<String, List<String>> responseMessage = regprimeManualDataService.validateAndSaveEntities(data);
        return ResponseEntity.created(null).body(responseMessage);
    }

}
package com.bayer.cp.agronomicprescription.controllers.rest;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;
import javax.validation.Valid;

import com.bayer.cp.agronomicprescription.repositories.entities.MaterialCodeByMaterialGrp3Grp4;
import com.bayer.cp.agronomicprescription.services.MaterialCodeByMaterialGrp3Grp4Service;
import com.bayer.cp.agronomicprescription.controllers.rest.exceptions.ApiError;
import com.bayer.cp.agronomicprescription.models.MaterialCodeResponse;
import com.bayer.cp.agronomicprescription.models.PageMetaData;
import com.bayer.cp.agronomicprescription.controllers.rest.mappingtablehelper.LocalDateBuilder;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api/rest/regulatory")
public class MappingTableRestController {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    private static final String DEFAULT_OFFSET = "0";

    private static final String DEFAULT_LIMIT = "1000";

    private static final String DEFAULT_START_DATE = "1070-01-01";

    private static final String DEFAULT_END_DATE = "2999-12-31";

    @Inject
    private MaterialCodeByMaterialGrp3Grp4Service materialCodeService;

    @GetMapping("/materialCodeWithGrp3Grp4")
    public ResponseEntity<Object> getAllMaterialCodeByMaterialGrp3Grp4(
            @Valid @RequestParam(value = "offset", defaultValue = DEFAULT_OFFSET, required = false) Integer offset,
            @Valid @RequestParam(value = "limit", defaultValue = DEFAULT_LIMIT, required = false) Integer limit,
            @RequestParam(value = "start", defaultValue = DEFAULT_START_DATE, required = false) String start,
            @RequestParam(value = "end", defaultValue = DEFAULT_END_DATE, required = false) String end,
            @RequestParam(value = "expired", required = false) Boolean expired) {

        logger.info("fetching material code data");
        ResponseEntity<Object> response = ResponseEntity.status(HttpStatus.OK).build();
        ApiError apiError = handleErrors(offset, limit, start, end);

        // in case of errors, change response entity to error
        if (!apiError.getErrors().isEmpty()) {
            StringBuffer sb = new StringBuffer("material code data fetching contains errors - ");
            for (String s : apiError.getErrors()) {
                sb.append("Error : ").append(s);
            }
            logger.error(sb.toString());
            response = ResponseEntity.status(apiError.getHttpStatus()).body(apiError);
        } else {
            List<MaterialCodeByMaterialGrp3Grp4> materialCodeByMaterialGrp3Grp4s = new ArrayList<>();

            // Compare start and end date with updat of MaterialCodeByMaterialGrp3Grp4
            // entity
            LocalDate startDate = new LocalDateBuilder().buildLocalDate(start).getLocalDate();
            LocalDate endDate = new LocalDateBuilder().buildLocalDate(end).getLocalDate();
            Long total = materialCodeService.totalRecords(startDate, endDate);

            if (expired != null) {
                materialCodeByMaterialGrp3Grp4s = materialCodeService.findAllByStartAndEndDateAndExpired(startDate, endDate,
                        limit, offset, expired);
            } else {
                materialCodeByMaterialGrp3Grp4s = materialCodeService.findAllByStartAndEndDate(startDate, endDate,
                        limit, offset);   
            }
            response = ResponseEntity.ok().body(new MaterialCodeResponse(materialCodeByMaterialGrp3Grp4s,
            new PageMetaData(offset, limit, total)));
        }
        return response;
    }

    private ApiError handleErrors(Integer offset, Integer limit, String start, String end) {
        ApiError apiError = new ApiError(HttpStatus.BAD_REQUEST, "Error while fetching material code data",
                new ArrayList<String>());
        List<String> pageValidationErrors = handlePaginationErrors(offset, limit);
        if (!CollectionUtils.isEmpty(pageValidationErrors)) {
            apiError.getErrors().addAll(pageValidationErrors);
        }

        List<String> dateValidationErrors = handleDateValidation(start, end);
        if (!CollectionUtils.isEmpty(dateValidationErrors)) {
            apiError.getErrors().addAll(dateValidationErrors);
        }
        return apiError;
    }

    private List<String> handlePaginationErrors(Integer offset, Integer limit) {
        List<String> pageValidationErros = new ArrayList<>();
        if (offset < 0) {
            pageValidationErros.add("Offset must not be less than zero!");
        }
        if (limit < 1) {
            pageValidationErros.add("Limit must not be less than one!");
        }
        return pageValidationErros;
    }

    private List<String> handleDateValidation(String start, String end) {
        // "" or "invalid date" or "invalid date format"
        List<String> dateValidationErros = new ArrayList<>();
        validateDate(start, dateValidationErros, "Start");
        validateDate(end, dateValidationErros, "End");
        return dateValidationErros;
    }

    private void validateDate(String date, List<String> dateValidationErros, String message) {
        LocalDateBuilder localDateBuilder = new LocalDateBuilder();
        if (date.equals(DEFAULT_START_DATE) || date.equals(DEFAULT_END_DATE)) {
            return;
        }
        localDateBuilder = localDateBuilder.buildLocalDate(date);
        if (localDateBuilder.getLocalDate() == null) {
            dateValidationErros.add(message.concat(" date is not a valid date or not in the date format yyyy-mm-dd"));
        }
    }
}

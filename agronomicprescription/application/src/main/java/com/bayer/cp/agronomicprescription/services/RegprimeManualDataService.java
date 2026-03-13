package com.bayer.cp.agronomicprescription.services;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.annotation.PostConstruct;
import javax.inject.Inject;
import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;

import com.bayer.cp.agronomicprescription.repositories.RegPrimeManualDataRepository;
import com.bayer.cp.agronomicprescription.repositories.entities.RegPrimeManualData;
import com.bayer.cp.agronomicprescription.services.commons.CommonOperationsService;
import com.bayer.cp.agronomicprescription.services.exception.PayloadProcessException;

import org.apache.commons.codec.binary.Base64;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegprimeManualDataService extends CommonOperationsService<RegPrimeManualData, Long> {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    private final ValidatorFactory factory = Validation.buildDefaultValidatorFactory();

    @Inject
    private RegPrimeManualDataRepository regPrimeManualDataRepository;

    @PostConstruct
    public void init() {
        super.repo = regPrimeManualDataRepository;
    }

    public List<RegPrimeManualData> findByVisitorFilter(String result) {
        String newResultQuery = "SELECT " + result;
        return regPrimeManualDataRepository.findByVisitorFilter(newResultQuery);
    }

    public List<RegPrimeManualData> findAll() {
        return regPrimeManualDataRepository.findAll();
    }

    public RegPrimeManualData findById(Long id) {
        return regPrimeManualDataRepository.findById(id).orElse(null);
    }

    public List<RegPrimeManualData> mapExcelDataToEntity(String payload) throws PayloadProcessException {
        List<RegPrimeManualData> regPrimeManualDataList = new ArrayList<>();
        byte[] binaryData = Base64.decodeBase64(payload);
        if (binaryData != null && binaryData.length == 0) {
            logger.error(" excel conversion error while decoding base64 payload");
            throw new PayloadProcessException(400, "Error while processing excel sheet");
        }
        try {
            InputStream stream = new ByteArrayInputStream(binaryData);
            Workbook workbook = new XSSFWorkbook(stream);
            Sheet sheet = workbook.getSheetAt(0);
            // Considering Header fieds from Fiori table: Regnum  RegUVP  Crop Code   
            // Crop Name  Target Code  Target Name  Created On   regnumOrg  thirdParty
            List<String> expectedHeaderFields = Arrays.asList("Regnum", "RegUVP", "Crop Code", "Crop Name",
                    "Target Code", "Target Name", "Created On", "regnumOrg", "thirdParty");
            List<String> excelSheetHeaderFields = new ArrayList<>();
            DataFormatter formatter = new DataFormatter();
            LocalDate today = LocalDate.now();

            // Decide which rows to process
            int rowStart = Math.min(1, sheet.getFirstRowNum());
            int rowEnd = Math.max(1, sheet.getLastRowNum() + 1); // define max rows t process??
            for (int rowNum = rowStart; rowNum < rowEnd; rowNum++) {
                Row r = sheet.getRow(rowNum);
                if (r == null) {
                    continue;
                }
                RegPrimeManualData regManualData = new RegPrimeManualData();
                int lastColumn = Math.max(r.getLastCellNum(), 7); // expected header fields.size()
                for (int cn = 0; cn < lastColumn; cn++) {
                    String cellValue = getCellValue(formatter, r, cn);
                    if (rowNum == 0) {
                        compareHeaders(cellValue, expectedHeaderFields);
                        excelSheetHeaderFields.add(cellValue);
                    } else {
                        String headerField = excelSheetHeaderFields.get(cn);
                        setRegManualData(today, regManualData, cellValue, headerField);
                    }
                }
                if (rowNum > 0) {
                    regPrimeManualDataList.add(regManualData);
                }
            }
            workbook.close();
        } catch (IOException e) {
            logger.error("#333 IO Exception occurred while transforming payload to excel sheet: {}",
                    e.getLocalizedMessage());
            throw new PayloadProcessException(400, "IO Exception occurred while transforming payload to excel sheet: "
                    .concat(e.getLocalizedMessage()));
        } catch (Exception e) {
            logger.error("#777 excel conversion error {}", e.getLocalizedMessage());
            throw new PayloadProcessException(400,
                    "Error while processing excel sheet: ".concat(e.getLocalizedMessage()));
        }
        return regPrimeManualDataList;
    }

    private String getCellValue(DataFormatter formatter, Row r, int cn) {
        Cell cell = r.getCell(cn, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
        // get the text that appears in the cell by getting the cell value and applying
        // any data formats (Date, 0.00, 1.23e9, $1.23, etc)
        String cellValue = null;
        if (cell == null) {
            // The spreadsheet is empty in this cell
            cellValue = "";
        } else {
            cellValue = formatter.formatCellValue(cell);
        }
        return cellValue;
    }

    private void setRegManualData(LocalDate today, RegPrimeManualData regManualData, String cellValue,
            String headerField) {
        switch (headerField) {
        case "RegUVP":
            regManualData.setRegUvp(cellValue);
            break;
        case "Regnum":
            regManualData.setRegNum(cellValue);
            break;
        case "Crop Code":
            regManualData.setCrpCode(cellValue);
            break;
        case "Crop Name":
            regManualData.setCrpName(cellValue);
            break;
        case "Target Code":
            regManualData.setTrgtCode(cellValue);
            break;
        case "Target Name":
            regManualData.setTrgtName(cellValue);
            break;
        case "thirdParty":
            regManualData.setThirdParty(cellValue);
            break;
        case "Created On":
            regManualData.setErDat(today);
            break;
        case "regnumOrg":
            regManualData.setRegnumOrg(cellValue);
            break;
        default:
            break;
        }
    }

    private void compareHeaders(String excelSheetHeader, List<String> expectedHeaderFields)
            throws PayloadProcessException {
        if (!expectedHeaderFields.contains(excelSheetHeader)) {
            logger.error("header value not present");
            throw new PayloadProcessException(400,
                    "Header fields in excel sheet must match with template column names : "
                            .concat(String.join(", ", expectedHeaderFields)));
        }
    }

    @Transactional
    @Modifying
    public Map<String, List<String>> validateAndSaveEntities(List<RegPrimeManualData> data) {
        Set<RegPrimeManualData> validRegPrime = new HashSet<>();
        List<RegPrimeManualData> invalidRegPrime = new LinkedList<>();
        List<RegPrimeManualData> duplicateRegPrime = new LinkedList<>();
        String infoMessage = "";
        Map<String, List<String>> responseMessage = new HashMap<>();
        long countBefore = regPrimeManualDataRepository.count();
        if (!data.isEmpty()) {
            regPrimeManualDataRepository.deleteAllInBatch();

            for (RegPrimeManualData regPrimeData : data) {
                boolean isValidRegPrimeData = validateRegPrimeManualData(regPrimeData);
                if (isValidRegPrimeData) {
                    if (!validRegPrime.contains(regPrimeData)) {
                        validRegPrime.add(regPrimeData);
                    } else {
                        duplicateRegPrime.add(regPrimeData);
                    }
                } else {
                    invalidRegPrime.add(regPrimeData);
                }
            }
            int invalidRecords = invalidRegPrime.size();
            List<RegPrimeManualData> regPrimeManualData = regPrimeManualDataRepository.saveAllAndFlush(validRegPrime);
            logger.info("#111 regPrimeManualData size {} , invalid size {}, duplicate size {}",
                    regPrimeManualData != null ? regPrimeManualData.size() : "0", invalidRecords,
                    duplicateRegPrime.size());

            int totalRecords = invalidRegPrime.size() + duplicateRegPrime.size() + regPrimeManualData.size();
            String message = createResponseMessage(regPrimeManualData, totalRecords);
            responseMessage.put("messages", Arrays.asList(message));
            responseMessage.put("success", Arrays.asList("Number of Inserted records: " + regPrimeManualData.size()));
            responseMessage.put("info", Arrays.asList("Number of Duplicate records: " + duplicateRegPrime.size(),
                    "Number of Constraint violated records: " + invalidRecords));
            /**
             * to log fiori user cwid in the loggers, to inspect who is uploading the file
             */
            String user = getUserCWID();
            logger.info(
                    "User with CWID: {}, inserting into RegManual table at time {},  records before insertion {}, records after insertion {}",
                    user, LocalDateTime.now(), countBefore, regPrimeManualData.size());
        } else {
            infoMessage = "Data from excel sheet for the RegPrimeManual table is empty";
            responseMessage.put("error", Arrays.asList(infoMessage));
        }
        return responseMessage;
    }

    private String createResponseMessage(List<RegPrimeManualData> regPrimeManualData, int totalRecords) {
        String message = null;
        if (totalRecords == 0) {
            message = "No Data to Upload";
        } else if (totalRecords == regPrimeManualData.size()) {
            message = "Fully Uploaded";
        } else if (regPrimeManualData.isEmpty()) {
            message = "None Uploaded";
        } else {
            message = "Partially Uploaded";
        }
        return message;
    }

    private boolean validateRegPrimeManualData(RegPrimeManualData target) {
        Validator validator = factory.getValidator();
        Set<ConstraintViolation<RegPrimeManualData>> constraints = null;
        boolean isValidRegPrimeData = true;
        if (target != null) {
            constraints = validator.validate(target);
        }

        if (target == null || !constraints.isEmpty()) {
            isValidRegPrimeData = false;
            logger.info("RegPrime Data is not vaild, constraints are  {}", constraints);
        }
        return isValidRegPrimeData;
    }

}

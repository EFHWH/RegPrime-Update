package com.bayer.cp.agronomicprescription.services;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import javax.annotation.PostConstruct;
import javax.inject.Inject;

import com.bayer.cp.agronomicprescription.controllers.odata.model.CropCodeResponseDto;
import com.bayer.cp.agronomicprescription.controllers.odata.model.MaterialGrp3CodeToDesc;
import com.bayer.cp.agronomicprescription.external.s4.AgronomicPrescriptionAdapter;
import com.bayer.cp.agronomicprescription.repositories.CropCodeByMaterialGrp3Repository;
import com.bayer.cp.agronomicprescription.repositories.RegPrimeDataRepository;
import com.bayer.cp.agronomicprescription.repositories.RegPrimeManualDataRepository;
import com.bayer.cp.agronomicprescription.repositories.dto.CropDtoFromRegPrime;
import com.bayer.cp.agronomicprescription.repositories.entities.CropCodeByMaterialGrp3;
import com.bayer.cp.agronomicprescription.services.commons.CommonOperationsService;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CropCodeByMaterialGrp3Service extends CommonOperationsService<CropCodeByMaterialGrp3, Long> {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    private static final LocalDate VALID_TO_DEFAULT_DATE = LocalDate.parse("9999-12-31");

    @Inject
    private AgronomicPrescriptionAdapter agronomicPrescriptionService;

    @Inject
    private CropCodeByMaterialGrp3Repository cropCodeByMaterialGrp3Repository;

    @Inject
    private RegPrimeDataRepository regPrimeDataRepository;

    @Inject
    private RegPrimeManualDataRepository regPrimeManualDataRepository;

    @PostConstruct
    public void init() {
        super.repo = cropCodeByMaterialGrp3Repository;
    }

    public CropCodeByMaterialGrp3 findCropCodeByMaterialGrp3ByCrpcodeAndMvgr3ByMaterialGrp3(String crpcode,
            String mvgr3) {
        logger.info("Mvgr3: " + mvgr3);
        if (crpcode == null || mvgr3 == null || crpcode.trim().isEmpty() || mvgr3.trim().isEmpty()) {
            return null;
        }
        return cropCodeByMaterialGrp3Repository.findCropCodeByCrpcodeAndMvgr3(crpcode, mvgr3).orElse(null);
    }

    @Transactional
    @Modifying
    public CropCodeResponseDto saveCropCodeByMaterialGrp3Manual(CropCodeByMaterialGrp3 cropCodeByMaterialGrp3) {
        cropCodeByMaterialGrp3.setErDat(LocalDate.now());
        String user = getUserCWID();
        // to set valid_from or valid_to on BTP ?
        return saveCropCodeData(cropCodeByMaterialGrp3, user);
    }

    @Transactional
    public CropCodeByMaterialGrp3 saveCropCodeByMaterialGrp3Manual(CropCodeByMaterialGrp3 cropCodeByMaterialGrp3,
            String username) {
        cropCodeByMaterialGrp3.setErDat(LocalDate.now());
        cropCodeByMaterialGrp3.setErNam(username);
        return save(cropCodeByMaterialGrp3);
    }

    @Transactional
    public boolean updateCropCodeByMaterialGrp3(CropCodeByMaterialGrp3 cropCodeByMaterialGrp3, Long id) {
        boolean isUpdateAllow = isUpdateAllowed(id, cropCodeByMaterialGrp3);
        if (!isUpdateAllow) {
            return isUpdateAllow;
        }

        String crpcode = cropCodeByMaterialGrp3.getCrpCode();
        String mvgr3 = cropCodeByMaterialGrp3.getMvGr3();
        LocalDate validfrom = cropCodeByMaterialGrp3.getValidFrom();
        LocalDate validto = cropCodeByMaterialGrp3.getValidTo();

        String userCWID = getUserCWID();
        cropCodeByMaterialGrp3Repository.updateCropCodeByMaterialGrp3(crpcode, mvgr3, LocalDate.now(), userCWID,
                validfrom, validto, id);
        return isUpdateAllow;
    }

    public CropCodeResponseDto saveCropCodeData(CropCodeByMaterialGrp3 cropCodeMvgr3, String user) {

        List<CropCodeByMaterialGrp3> updateCropCodes = new ArrayList<>();
        CropCodeByMaterialGrp3 newCropCode = null;
        List<String> errorMessage = new ArrayList<>();
        LocalDate today = LocalDate.now();
        String crpCodeFromFiori = cropCodeMvgr3.getCrpCode();
        String mvgr3FromFiori = cropCodeMvgr3.getMvGr3();

        List<String> errors = validateManadatoryFields(crpCodeFromFiori, mvgr3FromFiori, errorMessage);

        if (CollectionUtils.isNotEmpty(errors)) {
            return CropCodeResponseDto.builder().cropCode(null).errorMessage(errors).build();
        }

        List<CropCodeByMaterialGrp3> managedCropCodes = cropCodeByMaterialGrp3Repository
                .cropCodeByValidDate(crpCodeFromFiori, mvgr3FromFiori, today);
        if (CollectionUtils.isNotEmpty(managedCropCodes)) {
            errorMessage.add("Composite key(CropCode, Mvgr3) already exists in the table");
            return CropCodeResponseDto.builder().cropCode(null).errorMessage(errorMessage).build();
        }

        Set<CropDtoFromRegPrime> cropCodesFromRegPrime = regPrimeDataRepository.getDisinctCropCodes().orElse(null);
        List<MaterialGrp3CodeToDesc> mvgr3S4Data = agronomicPrescriptionService.getAllMvgr3();

        Set<CropDtoFromRegPrime> cropCodesFromRegPrimeManual = regPrimeManualDataRepository.getDisinctCropCodes()
                .orElse(null);

        CropDtoFromRegPrime cropCodeDto = CollectionUtils.isNotEmpty(cropCodesFromRegPrime)
                ? cropCodesFromRegPrime.stream().filter(c -> c.getCrpCode().equals(crpCodeFromFiori)).findAny()
                        .orElse(null)
                : null;
        CropDtoFromRegPrime cropCodeManualDto = CollectionUtils.isNotEmpty(cropCodesFromRegPrimeManual)
                ? cropCodesFromRegPrimeManual.stream().filter(c -> c.getCrpCode().equals(crpCodeFromFiori)).findAny()
                        .orElse(null)
                : null;

        MaterialGrp3CodeToDesc mvgr3S4 = CollectionUtils.isNotEmpty(mvgr3S4Data)
                ? mvgr3S4Data.stream().filter(mvgr -> mvgr.getMvGr3().equals(mvgr3FromFiori)).findAny().orElse(null)
                : null;

        if ((cropCodeDto == null) && (cropCodeManualDto == null)) {
            errorMessage.add("Crop code is Invalid as it does not exist in Regprime and Regprime Manual data: "
                    + crpCodeFromFiori);
        }
        if (mvgr3S4 == null) {
            errorMessage.add("mvgr3 is Invalid as it does not exist in S4 data: " + mvgr3FromFiori);
        }

        if (CollectionUtils.isNotEmpty(errorMessage)) {
            return CropCodeResponseDto.builder().cropCode(null).errorMessage(errorMessage).build();
        }

        boolean found_valid = false;
        
        List<CropCodeByMaterialGrp3> persistCropCodes = cropCodeByMaterialGrp3Repository
                .cropCodeByValidDate(crpCodeFromFiori, mvgr3FromFiori, LocalDate.now());

        if (CollectionUtils.isNotEmpty(persistCropCodes)) {
            for (CropCodeByMaterialGrp3 managedCrop : persistCropCodes) {
                if (managedCrop.getDesc3().toUpperCase().equals(mvgr3S4.getDesc3En().toUpperCase())) {
                    found_valid = true;
                    managedCrop.setUpDat(today);
                } else {
                    managedCrop.setUpDat(today);
                    managedCrop.setUpdName(user);
                    managedCrop.setManual("X");
                    managedCrop.setValidTo(today.minusDays(1));
                    if (managedCrop.getValidFrom().isEqual(today) || managedCrop.getValidFrom().isAfter(today)) {
                        managedCrop.setValidFrom(today.minusDays(1));
                    }
                }
            }
            updateCropCodes.addAll(persistCropCodes);
        }

        if (!found_valid) {
            // create new crop code data
            newCropCode = CropCodeByMaterialGrp3.builder().crpCode(crpCodeFromFiori).mvGr3(mvgr3FromFiori)
                    .desc3(mvgr3S4.getDesc3En()).erDat(today).upDat(today).validFrom(today).manual("X").erNam(user)
                    .validTo(VALID_TO_DEFAULT_DATE).build();
            updateCropCodes.add(newCropCode);
        }

        saveAllAndFlush(updateCropCodes);
        List<CropCodeByMaterialGrp3> cropCodes = cropCodeByMaterialGrp3Repository.cropCodeByValidDate(crpCodeFromFiori,
                mvgr3FromFiori, LocalDate.now());

        logger.info("#444 cropCodes size {}", cropCodes.size());
        return CropCodeResponseDto.builder().cropCode(cropCodes.get(0)).errorMessage(errorMessage).build();
    }

    private List<String> validateManadatoryFields(String crpCodeFromFiori, String mvgr3FromFiori,
            List<String> errorMessage) {
        if (StringUtils.isEmpty(crpCodeFromFiori)) {
            errorMessage.add("Crop code field is mandatory ");
        }
        if (StringUtils.isEmpty(mvgr3FromFiori)) {
            errorMessage.add("mvgr3 field is mandatory ");
        }
        return errorMessage;
    }

    // Convenience method to add new crop codes to table to maintain.
    public void saveCropCodeDataFromRegPrime(Set<String> cropCodesFromRegPrime) {
        /*
         * Perform the number check of each CrpCode entries in RegPrimeData - this is
         * question how many new entries we have to create in mapping tables (in case if
         * they are not deleted).
         */
        logger.trace("Crop Code ====================");
        List<CropCodeByMaterialGrp3> cropCodeByMaterialGrp3sList = findAll();
        List<CropCodeByMaterialGrp3> newCropCodeByMaterialGrp3s = new ArrayList<>();
        Set<String> newCropCodesFromRegPrime = new HashSet<>();

        if (CollectionUtils.isEmpty(cropCodeByMaterialGrp3sList)) {
            newCropCodesFromRegPrime = cropCodesFromRegPrime;
        } else {
            Set<String> cropCodesFromCropCodeByMaterialGrp3 = cropCodeByMaterialGrp3sList.stream()
                    .map(c -> c.getCrpCode()).collect(Collectors.toSet());

            newCropCodesFromRegPrime = cropCodesFromRegPrime.stream()
                    .filter(c -> !cropCodesFromCropCodeByMaterialGrp3.contains(c)).collect(Collectors.toSet());
        }

        logger.info("distict crop codes are {}", newCropCodesFromRegPrime);
        LocalDate localDate = LocalDate.now();
        for (String cropCode : newCropCodesFromRegPrime) {
            CropCodeByMaterialGrp3 cropCodeByMaterialGrp3 = CropCodeByMaterialGrp3.builder().crpCode(cropCode)
                    .erDat(localDate).upDat(localDate).build();
            newCropCodeByMaterialGrp3s.add(cropCodeByMaterialGrp3);
        }
        saveAll(newCropCodeByMaterialGrp3s);
    }

    public List<CropCodeByMaterialGrp3> findByVisitorFilter(String resultQuery) {
        String newResultQuery = "SELECT " + resultQuery;
        return cropCodeByMaterialGrp3Repository.findByVisitorFilter(newResultQuery);
    }

}

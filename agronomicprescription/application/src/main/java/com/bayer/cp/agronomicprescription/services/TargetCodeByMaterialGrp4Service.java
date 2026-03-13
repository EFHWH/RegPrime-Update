package com.bayer.cp.agronomicprescription.services;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import javax.annotation.PostConstruct;
import javax.inject.Inject;

import com.bayer.cp.agronomicprescription.controllers.odata.model.MaterialGrp4CodeToDesc;
import com.bayer.cp.agronomicprescription.controllers.odata.model.TargetCodeResponseDto;
import com.bayer.cp.agronomicprescription.external.s4.AgronomicPrescriptionAdapter;
import com.bayer.cp.agronomicprescription.repositories.RegPrimeDataRepository;
import com.bayer.cp.agronomicprescription.repositories.RegPrimeManualDataRepository;
import com.bayer.cp.agronomicprescription.repositories.TargetCodeByMaterialGrp4Repository;
import com.bayer.cp.agronomicprescription.repositories.dto.TargetDtoFromRegPrime;
import com.bayer.cp.agronomicprescription.repositories.entities.TargetCodeByMaterialGrp4;
import com.bayer.cp.agronomicprescription.services.commons.CommonOperationsService;
import com.google.common.collect.Lists;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TargetCodeByMaterialGrp4Service extends CommonOperationsService<TargetCodeByMaterialGrp4, Long> {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    private static final LocalDate VALID_TO_DEFAULT_DATE = LocalDate.parse("9999-12-31");

    @Inject
    private AgronomicPrescriptionAdapter agronomicPrescriptionService;

    @Inject
    private TargetCodeByMaterialGrp4Repository targetCodeByMaterialGrp4Repository;

    @Inject
    private RegPrimeDataRepository regPrimeDataRepository;

    @Inject
    private RegPrimeManualDataRepository regPrimeManualDataRepository;

    @PostConstruct
    public void init() {
        super.repo = targetCodeByMaterialGrp4Repository;
    }

    public List<TargetCodeByMaterialGrp4> findAllTargetCodeByMaterialGrp4(int skip, int top) {
        // MD: offset = skip, limit = top - skip;
        int limit;
        if (top > skip) {
            limit = top - skip;
        } else {
            limit = 0;
        }
        List<TargetCodeByMaterialGrp4> resultList = Lists
                .newArrayList(targetCodeByMaterialGrp4Repository.findAllTargetCodeByMaterialGrp4(limit, skip));
        return resultList;
    }

    public TargetCodeByMaterialGrp4 findTargetCodeByMaterialGrp4ByTrgtcodeAndMvgr4(String trgtcode, String mvgr4) {

        if (trgtcode == null || mvgr4 == null || trgtcode.trim().isEmpty() || mvgr4.trim().isEmpty()) {
            return null;
        }

        return targetCodeByMaterialGrp4Repository.findTargetCodeByTrgtcodeAndMvGr4(trgtcode, mvgr4).orElse(null);
    }

    @Transactional
    @Modifying
    public TargetCodeResponseDto saveTargetCodeByMaterialGrp4Manual(TargetCodeByMaterialGrp4 targetCodeByMaterialGrp4) {
        String user = getUserCWID();
        targetCodeByMaterialGrp4.setErDat(LocalDate.now());
        return saveTargetCodeData(targetCodeByMaterialGrp4, user);
    }

    @Transactional
    public boolean updateTargetCodeByMaterialGrp4(TargetCodeByMaterialGrp4 targetCodeByMaterialGrp4, Long id) {
        boolean isUpdateAllow = isUpdateAllowed(id, targetCodeByMaterialGrp4);
        if (!isUpdateAllow) {
            return isUpdateAllow;
        }
        String trgtcode = targetCodeByMaterialGrp4.getTrgtCode();
        String mvgr4 = targetCodeByMaterialGrp4.getMvGr4();
        LocalDate validfrom = targetCodeByMaterialGrp4.getValidFrom();
        LocalDate validto = targetCodeByMaterialGrp4.getValidTo();

        String userCWID = getUserCWID();
        targetCodeByMaterialGrp4Repository.updateTargetCodeByMaterialGrp4(trgtcode, mvgr4, LocalDate.now(), userCWID,
                validfrom, validto, id);
        return isUpdateAllow;
    }

    public TargetCodeResponseDto saveTargetCodeData(TargetCodeByMaterialGrp4 targetCodeMvgr4, String user) {

        List<TargetCodeByMaterialGrp4> updateTargetCodes = new ArrayList<>();
        TargetCodeByMaterialGrp4 newTargetCode = null;
        List<String> errorMessage = new ArrayList<>();
        LocalDate today = LocalDate.now();
        String trgtCodeFromFiori = targetCodeMvgr4.getTrgtCode();
        String mvgr4FromFiori = targetCodeMvgr4.getMvGr4();

        List<String> errors = validateManadatoryFields(trgtCodeFromFiori, mvgr4FromFiori, errorMessage);

        if (CollectionUtils.isNotEmpty(errors)) {
            return TargetCodeResponseDto.builder().targetCode(null).errorMessage(errors).build();
        }

        List<TargetCodeByMaterialGrp4> managedTrgtCodes = targetCodeByMaterialGrp4Repository
                .trgtCodeByValidDate(trgtCodeFromFiori, mvgr4FromFiori, today);
        if (CollectionUtils.isNotEmpty(managedTrgtCodes)) {
            errorMessage.add("Composite key(TargetCode, Mvgr4) already exists in the table");
            return TargetCodeResponseDto.builder().targetCode(null).errorMessage(errorMessage).build();
        }

        Set<TargetDtoFromRegPrime> targetCodesFromRegPrime = regPrimeDataRepository.getDisinctTargetCodes()
                .orElse(null);
        Set<TargetDtoFromRegPrime> targetCodesFromRegPrimeManual = regPrimeManualDataRepository
                .getDisinctTargetCodes().orElse(null);
        List<MaterialGrp4CodeToDesc> mvgr4S4Data = agronomicPrescriptionService.getAllMvgr4();

        TargetDtoFromRegPrime targetCodeDto = CollectionUtils.isNotEmpty(targetCodesFromRegPrime)
                ? targetCodesFromRegPrime.stream().filter(c -> c.getTrgtCode().equals(trgtCodeFromFiori)).findAny()
                        .orElse(null)
                : null;
        TargetDtoFromRegPrime targetCodeManualDto = CollectionUtils.isNotEmpty(targetCodesFromRegPrimeManual)
                ? targetCodesFromRegPrimeManual.stream().filter(c -> c.getTrgtCode().equals(trgtCodeFromFiori))
                        .findAny().orElse(null)
                : null;

        MaterialGrp4CodeToDesc mvgr4S4 = CollectionUtils.isNotEmpty(mvgr4S4Data)
                ? mvgr4S4Data.stream().filter(mvgr -> mvgr.getMvGr4().equals(mvgr4FromFiori)).findAny().orElse(null)
                : null;

        if ((targetCodeDto == null) && (targetCodeManualDto == null)) {
            errorMessage.add("Target code is Invalid as it does not exist in Regprime and RegPrime Manual data: "
                    + trgtCodeFromFiori);
        }
        if (mvgr4S4 == null) {
            errorMessage.add("mvgr4 is Invalid as it does not exist in S4 data: " + mvgr4FromFiori);
        }

        if (CollectionUtils.isNotEmpty(errorMessage)) {
            return TargetCodeResponseDto.builder().targetCode(null).errorMessage(errorMessage).build();
        }

        boolean found_valid = false;
        List<TargetCodeByMaterialGrp4> managedTargetCodes = targetCodeByMaterialGrp4Repository
                .trgtCodeByValidDate(trgtCodeFromFiori, mvgr4FromFiori, LocalDate.now());

        if (CollectionUtils.isNotEmpty(managedTargetCodes)) {
            for (TargetCodeByMaterialGrp4 managedTarget : managedTargetCodes) {
                if (managedTarget.getDesc4().toUpperCase().equals(mvgr4S4.getDesc4En().toUpperCase())) {
                    found_valid = true;
                    managedTarget.setUpDat(today);
                } else {
                    managedTarget.setUpDat(today);
                    managedTarget.setUpdName(user);
                    managedTarget.setManual("X");
                    managedTarget.setValidTo(today.minusDays(1));
                    if (managedTarget.getValidFrom().isEqual(today) || managedTarget.getValidFrom().isAfter(today)) {
                        managedTarget.setValidFrom(today.minusDays(1));
                    }
                }
            }
            updateTargetCodes.addAll(managedTargetCodes);
        }

        if (!found_valid) {
            // create new target code data
            newTargetCode = TargetCodeByMaterialGrp4.builder().trgtCode(trgtCodeFromFiori)
                    .mvGr4(mvgr4FromFiori).desc4(mvgr4S4.getDesc4En()).erDat(today).upDat(today).validFrom(today)
                    .erNam(user).manual("X").validTo(VALID_TO_DEFAULT_DATE).build();
            updateTargetCodes.add(newTargetCode);
        }
        saveAllAndFlush(updateTargetCodes);
        List<TargetCodeByMaterialGrp4> targetCodes = targetCodeByMaterialGrp4Repository
                .trgtCodeByValidDate(trgtCodeFromFiori, mvgr4FromFiori, LocalDate.now());
        return TargetCodeResponseDto.builder().targetCode(targetCodes.get(0)).errorMessage(errorMessage).build();
    }

    private List<String> validateManadatoryFields(String trgtCodeFromFiori, String mvgr4FromFiori,
            List<String> errorMessage) {
        if (StringUtils.isEmpty(trgtCodeFromFiori)) {
            errorMessage.add("Target code field is mandatory ");
        }
        if (StringUtils.isEmpty(mvgr4FromFiori)) {
            errorMessage.add("mvgr4 field is mandatory ");
        }
        return errorMessage;
    }

    // Convenience method to add new target codes to table to maintain.
    public void saveTargetCodeDataFromRegPrime(Set<String> trgtCodesSet, List<MaterialGrp4CodeToDesc> mvgr4s4Data) {
        /*
         * Receives a set of all trgtCodes from the fetched Regprime Data for RegUvp and
         * RegNum present in NumberByMaterial Table. A filtered set is next generated
         * that contains the TrpCodes not present in the TargetCodeByMaterialGrp4 table.
         * For each filtered code, create a new TargetCodeByMaterialGrp4 Entity and set
         * Er_Date and Up_Date as the current date. Finally, save all to the Database.
         */
        // Target Code
        logger.trace("Target Code ====================");
        logger.info("Received all distinct target codes from RegPrime Data {}", trgtCodesSet);

        List<TargetCodeByMaterialGrp4> targetCodeByMaterialGrp4s = findAll();
        Set<String> filteredTrgtCodesSet = new HashSet<>();

        if (!targetCodeByMaterialGrp4s.isEmpty()) {
            Set<String> allTargetCodeByMaterialGrp4 = targetCodeByMaterialGrp4s.stream().map(c -> c.getTrgtCode())
                    .collect(Collectors.toSet());

            filteredTrgtCodesSet = trgtCodesSet.stream().filter(t -> !allTargetCodeByMaterialGrp4.contains(t))
                    .collect(Collectors.toSet());
        } else {
            filteredTrgtCodesSet = trgtCodesSet;
        }

        logger.info("Distinct target codes to be added to the Database {}", filteredTrgtCodesSet);

        List<TargetCodeByMaterialGrp4> targetCodeByMaterialGrp4EntitiesList = new ArrayList<>();
        LocalDate localDate = LocalDate.now();
        for (String trgtCode : filteredTrgtCodesSet) {
            TargetCodeByMaterialGrp4 targetCodeByMaterialGrp4Entity = TargetCodeByMaterialGrp4.builder()
                    .trgtCode(trgtCode).erDat(localDate).upDat(localDate).build();
            targetCodeByMaterialGrp4EntitiesList.add(targetCodeByMaterialGrp4Entity);
        }

        saveAll(targetCodeByMaterialGrp4EntitiesList);
    }

    public List<TargetCodeByMaterialGrp4> findByVisitorFilter(String resultQuery) {
        String newResultQuery = "SELECT " + resultQuery;
        return targetCodeByMaterialGrp4Repository.findByVisitorFilter(newResultQuery);
    }

}

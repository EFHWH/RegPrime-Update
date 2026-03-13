package com.bayer.cp.agronomicprescription.services;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import javax.annotation.PostConstruct;
import javax.inject.Inject;

import com.bayer.cp.agronomicprescription.external.s4.AgronomicPrescriptionAdapter;
import com.bayer.cp.agronomicprescription.repositories.NumberByMaterialRepository;
import com.bayer.cp.agronomicprescription.repositories.entities.NumberByMaterial;
import com.bayer.cp.agronomicprescription.repositories.entities.RegPrimeData;
import com.bayer.cp.agronomicprescription.services.commons.CommonOperationsService;

import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Service
public class NumberByMaterialService extends CommonOperationsService<NumberByMaterial, Long> {

    private static final LocalDate VALID_TO_DEFAULT_DATE = LocalDate.parse("9999-12-31");

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Inject
    private NumberByMaterialRepository numberByMaterialRepository;

    @Inject
    private AgronomicPrescriptionAdapter agronomicPrescriptionService;

    @PostConstruct
    public void init() {
        super.repo = numberByMaterialRepository;
    }

    public NumberByMaterial findNumberByMaterialByReguvpAndRegnumAndMatnr(String reguvp, String regnum, String matnr) {

        if (reguvp == null || regnum == null || matnr == null || reguvp.isEmpty() || regnum.isEmpty()
                || matnr.isEmpty()) {
            return null;
        }
        return numberByMaterialRepository.findNumberByMaterialByReguvpAndRegnumAndMatnr(reguvp, regnum, matnr);
    }

    @Transactional
    @Modifying
    public void saveNumberByMaterialData(List<NumberByMaterial> numByMaterialList) {
        LocalDate today = LocalDate.now();
        List<NumberByMaterial> updateMaterials = new LinkedList<NumberByMaterial>();
        List<NumberByMaterial> newMaterials = new LinkedList<NumberByMaterial>();

        for (NumberByMaterial material : numByMaterialList) {
            List<NumberByMaterial> numberByMaterialsFromDb = numberByMaterialRepository
                    .findMaterialByReguvpAndRegnumAndMatnrAndValidDate(material.getRegUvp(), material.getRegNum(),
                            material.getMatNr(), today);
            logger.info("#111 exisitng matr in db size {}", numberByMaterialsFromDb.size());

            if (CollectionUtils.isEmpty(numberByMaterialsFromDb)) {
                newMaterials.add(createNewNumberByMaterialRecord(today, material));
            } else {
                boolean found_valid = false;
                for (NumberByMaterial existingMat : numberByMaterialsFromDb) { 
                    // Has the description changed?

                    logger.info("#112 exisitng matr in db is {}", existingMat.toString());

                    if (existingMat.getMakTx().toUpperCase().equals(material.getMakTx().toUpperCase())) { // old1, desc
                        //atleast one valid entry with correct maktx, no need to insert new one
                        found_valid = true; 
                        existingMat.setUpDat(today);
                    } else {
                        existingMat.setUpDat(today);
                        existingMat.setValidTo(today.minusDays(1));
                        if (existingMat.getValidFrom().isEqual(today)) {
                            existingMat.setValidFrom(today.minusDays(1));
                        }
                    }
                    logger.info("found_valid for  {}, matr desc {}", found_valid, material.getMakTx());
                    updateMaterials.add(existingMat);
                }
                if (!found_valid) {
                    NumberByMaterial newMatr = NumberByMaterial.builder().regUvp(material.getRegUvp())
                            .regNum(material.getRegNum()).matNr(material.getMatNr()).makTx(material.getMakTx())
                            .erDat(today).upDat(today).validFrom(today).validTo(VALID_TO_DEFAULT_DATE).build();
                    newMaterials.add(newMatr);
                }
            }
        }
        logger.info("update Material from S4 size: {}", updateMaterials.size());
        logger.info("new Materials size: " + newMaterials.size());
        updateMaterials.addAll(newMaterials);
        saveAllAndFlush(updateMaterials);

        List<NumberByMaterial> numMatrsToBeInvalid = numberByMaterialRepository.findInvalidRecords(today);
        if (CollectionUtils.isNotEmpty(numMatrsToBeInvalid)) {
            numMatrsToBeInvalid.forEach(num -> {
                num.setUpDat(today);
                num.setValidTo(today.minusDays(1));
                if (num.getValidFrom().isEqual(today)) {
                    num.setValidFrom(today.minusDays(1));
                }
            });
        }
        // update invalid records
        saveAll(numMatrsToBeInvalid);
    }

    private NumberByMaterial createNewNumberByMaterialRecord(LocalDate today, NumberByMaterial material) {
        material.setErDat(today);
        material.setUpDat(today);
        material.setValidFrom(today);
        material.setValidTo(VALID_TO_DEFAULT_DATE);
        return material;
    }

    public List<NumberByMaterial> findByVisitorFilter(String resultQuery) {
        String newResultQuery = "SELECT " + resultQuery;
        return numberByMaterialRepository.findByVisitorFilter(newResultQuery);
    }

    @Transactional
    public boolean updateNumberBymaterialCode(NumberByMaterial numberByMaterialRequest, Long id) {
        boolean isUpdateAllow = isUpdateAllowed(id, numberByMaterialRequest);
        if (!isUpdateAllow) {
            return isUpdateAllow;
        }
        LocalDate validfrom = numberByMaterialRequest.getValidFrom();
        LocalDate validto = numberByMaterialRequest.getValidTo();

        String userCWID = getUserCWID();
        numberByMaterialRepository.updateNumberBymaterialCode(validfrom, validto, LocalDate.now(), userCWID, id);
        return isUpdateAllow;
    }

    @AllArgsConstructor
    @EqualsAndHashCode
    public class KeyHolder {
        private String reguvp;
        private String regnum;
    }
}

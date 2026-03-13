package com.bayer.cp.agronomicprescription.services;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import javax.annotation.PostConstruct;
import javax.inject.Inject;
import javax.transaction.Transactional;

import com.bayer.cp.agronomicprescription.external.s4.AgronomicPrescriptionAdapter;
import com.bayer.cp.agronomicprescription.repositories.RegPrimeDataRepository;
import com.bayer.cp.agronomicprescription.repositories.entities.NumberByMaterial;
import com.bayer.cp.agronomicprescription.repositories.entities.RegPrimeData;
import com.bayer.cp.agronomicprescription.repositories.entities.RegPrimeManualData;
import com.bayer.cp.agronomicprescription.services.commons.CommonOperationsService;
import com.bayer.cp.agronomicprescription.vdm.namespaces.s4odata.RegprimeExposingReguvpRegnumMatnrMaktx;

import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Service;

@Service
public class RegprimeDataService extends CommonOperationsService<RegPrimeData, Long> {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Inject
    private RegPrimeDataRepository regPrimeDataRepository;

    @Inject
    private NumberByMaterialService numberByMaterialService;

    @Inject
    private MaterialCodeByMaterialGrp3Grp4Service materialCodeByMaterialGrp3Grp4Service;

    @Inject
    private MaterialCodeByMaterialGrp3Grp4StagingService materialCodeByMaterialGrp3Grp4StagingService;

    @Inject
    private AgronomicPrescriptionAdapter s4HanaService;

    @Inject
    private RegprimeManualDataService regprimeManualDataService;

    @PostConstruct
    public void init() {
        super.repo = regPrimeDataRepository;
    }

    public List<RegPrimeData> findAllRegPrimeData(int skip, int top) {
        // MD: offset = skip, limit = top - skip;
        int limit;
        if (top > skip) {
            limit = top - skip;
        } else {
            limit = 0;
        }
        List<RegPrimeData> resultList = regPrimeDataRepository.findAllRegPrimeData(limit, skip);
        return resultList;
    }

    @Transactional
    @Modifying
    public void saveRegprimeData(List<RegPrimeData> regPrimeData) {
        logger.info("# 0 - Saving Regprime Data: # records is " + regPrimeData.size());
        if (CollectionUtils.isEmpty(regPrimeData)) {
            logger.info("Regprime data doesn't contain any records - further logic processing interrupted");
            return;
        }

        // delete existing data, without those marked as Manual
        logger.info("# 1 - Deleting regprime data");
        regPrimeDataRepository.deleteRegPrimeData();
        // save new incoming data
        logger.info("# 2 - Save new regprime data");
        List<RegPrimeData> managedRegPrime = regPrimeDataRepository.saveAll(regPrimeData);
        logger.info("RegPrime List size:" + regPrimeData.size());

        // Fetch RegPrime Manual Data
        List<RegPrimeManualData> regManualDataList = regprimeManualDataService.findAll();
        List<RegPrimeData> mergedList = new ArrayList<>(managedRegPrime);

        // Compare and Merge RegPrime Manual Data in RegPrimeData
        List<RegPrimeData> combinedList = compareAndMergeData(mergedList, regManualDataList);
        // Save the RegPrime with RegPrime Manual Data
        regPrimeDataRepository.saveAll(combinedList);
        logger.info("# 3 - Save new regprime data with regprime manual");

        // update Materials. Fetching from S4
        updateMaterials(regPrimeData);

        logger.info("# 8 - save regulatory table into staging table");
        materialCodeByMaterialGrp3Grp4StagingService
                .deleteAllAndCreateNewMappingsInMaterialCodeByMaterialGrp3Grp4StagingTable();
        logger.info("# 9 - update regulatory table (create new entries and delete existing)");
        materialCodeByMaterialGrp3Grp4Service.deleteExistingAndCreateNewMappingsInMaterialCodeByMaterialGrp3Grp4Table();
        logger.info("# 11 - Process finished - tables up to date");
    }

    public void updateMaterials(List<RegPrimeData> regPrimeData) {
        List<RegprimeExposingReguvpRegnumMatnrMaktx> s4HanaNumberByMaterialData = s4HanaService
                .getAllCustomEntityForMaterialNumber();
        logger.info("# 4 - Materials fetched: # records is " + s4HanaNumberByMaterialData.size());
        List<NumberByMaterial> numberByMaterialList = new ArrayList<>();
        for (RegprimeExposingReguvpRegnumMatnrMaktx item : s4HanaNumberByMaterialData) {

            if (logger.isDebugEnabled()) {
                logger.debug("Material {} with reguvp {} and regnum {} fetched", item.getObject(),
                        item.getCharacteristicValue(), item.getCharacteristicValue_2());
            }

            NumberByMaterial numberByMaterial = NumberByMaterial.builder().regNum(item.getCharacteristicValue_2())
                    .regUvp(item.getCharacteristicValue()).matNr(item.getObject()).makTx(item.getMaterialDescription())
                    .build();
            numberByMaterialList.add(numberByMaterial);
        }
        logger.info("# 5 - Save number by material from regprime");
        numberByMaterialService.saveNumberByMaterialData(numberByMaterialList);
    }

    public void updateMaterials() {
        updateMaterials(regPrimeDataRepository.findAll());
    }

    public List<RegPrimeData> findByVisitorFilter(String resultQuery) {
        String newResultQuery = "SELECT " + resultQuery;
        logger.info("#444 sql query is{}", newResultQuery);
        return regPrimeDataRepository.findByVisitorFilter(newResultQuery);
    }

    public List<RegPrimeData> compareAndMergeData(List<RegPrimeData> mergedList,
            List<RegPrimeManualData> regManualDataList) {
        Comparator<RegPrimeData> regPrimComparator = Comparator
                .comparing((RegPrimeData regPrime) -> regPrime.getRegNum())
                .thenComparing((RegPrimeData regPrime) -> regPrime.getRegUvp())
                .thenComparing((RegPrimeData regPrime) -> regPrime.getCrpCode())
                .thenComparing((RegPrimeData regPrime) -> regPrime.getTrgtCode());

        Comparator<RegPrimeManualData> regManualComparator = Comparator
                .comparing((RegPrimeManualData regManual) -> regManual.getRegNum())
                .thenComparing((RegPrimeManualData regManual) -> regManual.getRegUvp())
                .thenComparing((RegPrimeManualData regManual) -> regManual.getCrpCode())
                .thenComparing((RegPrimeManualData regManual) -> regManual.getTrgtCode());

        List<RegPrimeData> sortedRegPrimeData = mergedList.stream().sorted(regPrimComparator)
                .collect(Collectors.toList());

        List<RegPrimeManualData> sortedRegManualData = regManualDataList.stream().sorted(regManualComparator)
                .collect(Collectors.toList());

        for (RegPrimeManualData regManualdata : sortedRegManualData) {
            boolean found = false;
            for (RegPrimeData mergedData : sortedRegPrimeData) {
                if (regManualdata != null
                        && (regManualdata.getRegNum().toUpperCase().equals(mergedData.getRegNum().toUpperCase()))
                        && (regManualdata.getRegUvp().toUpperCase().equals(mergedData.getRegUvp().toUpperCase()))
                        && (regManualdata.getCrpCode().toUpperCase().equals(mergedData.getCrpCode().toUpperCase()))
                        && (regManualdata.getTrgtCode().toUpperCase().equals(mergedData.getTrgtCode().toUpperCase()))) {
                    found = true;
                    // Update the existing data
                    mergedData.setCrpName(regManualdata.getCrpName());
                    mergedData.setTrgtName(regManualdata.getTrgtName());
                    mergedData.setThirdParty(regManualdata.getThirdParty());
                    mergedData.setErDat(regManualdata.getErDat());
                    mergedData.setRegnumOrg(regManualdata.getRegnumOrg());
                    break;
                }
            }
            if (!found) {
                // Insert new data
                RegPrimeData regData = RegPrimeData.builder().regNum(regManualdata.getRegNum())
                        .regUvp(regManualdata.getRegUvp()).crpCode(regManualdata.getCrpCode())
                        .trgtCode(regManualdata.getTrgtCode()).crpName(regManualdata.getCrpName())
                        .trgtName(regManualdata.getTrgtName()).thirdParty(regManualdata.getThirdParty())
                        .erDat(regManualdata.getErDat()).regnumOrg(regManualdata.getRegnumOrg()).build();
                sortedRegPrimeData.add(regData);
            }
        }

        logger.info("RegPrimeManualData List size:" + sortedRegManualData.size());
        logger.info("#222 Combined List size:" + sortedRegPrimeData.size());

        return sortedRegPrimeData;

    }

}

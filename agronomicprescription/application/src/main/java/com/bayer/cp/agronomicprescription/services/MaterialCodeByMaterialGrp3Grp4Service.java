package com.bayer.cp.agronomicprescription.services;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import javax.annotation.PostConstruct;
import javax.inject.Inject;
import javax.transaction.Transactional;

import com.bayer.cp.agronomicprescription.external.s4.AgronomicPrescriptionAdapter;
import com.bayer.cp.agronomicprescription.repositories.MaterialCodeByMaterialGrp3Grp4Repository;
import com.bayer.cp.agronomicprescription.repositories.MaterialCodeByMaterialGrp3Grp4StagingRepository;
import com.bayer.cp.agronomicprescription.repositories.entities.MaterialCodeByMaterialGrp3Grp4;
import com.bayer.cp.agronomicprescription.repositories.projections.IMaterialCodeByMaterialGrp3Grp4Projection;
import com.bayer.cp.agronomicprescription.repositories.projections.IMaterialCodeByMaterialGrp3Grp4StagingProjection;
import com.bayer.cp.agronomicprescription.services.commons.CommonOperationsService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class MaterialCodeByMaterialGrp3Grp4Service
        extends CommonOperationsService<MaterialCodeByMaterialGrp3Grp4, Long> {

    private static final String MANUAL = "X";
    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Inject
    private AgronomicPrescriptionAdapter agronomicPrescriptionService;

    @Inject
    private MaterialCodeByMaterialGrp3Grp4Repository materialCodeByMaterialGrp3Grp4Repository;

    @Inject
    private MaterialCodeByMaterialGrp3Grp4StagingRepository materialCodeByMaterialGrp3Grp4StagingRepository;

    @PostConstruct
    public void init() {
        super.repo = materialCodeByMaterialGrp3Grp4Repository;
    }

    @Transactional
    public void deleteExistingAndCreateNewMappingsInMaterialCodeByMaterialGrp3Grp4Table() {

        // Identify deleted records
        List<IMaterialCodeByMaterialGrp3Grp4Projection> deletedRecords = materialCodeByMaterialGrp3Grp4Repository
                .findAllDeletedEntriesMaterialCodeByMaterialGrp3Grp4();

        logger.info("Number of deleted mappings: {}", deletedRecords.size());
        for (IMaterialCodeByMaterialGrp3Grp4Projection deleted : deletedRecords) {
            logger.debug("Deleted Mapping: {}", deleted);
            materialCodeByMaterialGrp3Grp4Repository.markAsRemovedMaterialCodeByMaterialGrp3Grp4(deleted.getMatNr(),
                    deleted.getMvGr3(), deleted.getMvGr4(), LocalDate.now());
        }

        // Identify new records
        List<IMaterialCodeByMaterialGrp3Grp4StagingProjection> newRecords = materialCodeByMaterialGrp3Grp4StagingRepository
                .findAllNewEntriesMaterialCodeByMaterialGrp3Grp4Staging();

        // Map new records to hibernate entity
        List<MaterialCodeByMaterialGrp3Grp4> newRecordsToSave = newRecords.stream()
                .map(s -> MaterialCodeByMaterialGrp3Grp4.builder().matNr(s.getMatNr()).makTx(s.getMakTx())
                        .mvGr3(s.getMvGr3()).desc3(s.getDesc3()).mvGr4(s.getMvGr4()).desc4(s.getDesc4())
                        .erDat(LocalDate.now()).upDat(LocalDate.now()).validFrom(s.getValidFrom())
                        .validTo(s.getValidTo()).erNam("SYSTEM").build())
                .collect(Collectors.toList());

        // Save all records
        saveAll(newRecordsToSave);

    }

    @Transactional
    public MaterialCodeByMaterialGrp3Grp4 saveMaterialCodeByMaterialGrp3Grp4Manual(
            MaterialCodeByMaterialGrp3Grp4 materialCodeByMaterialGrp3Grp4) {
        return saveMaterialCodeByMaterialGrp3Grp4Manual(materialCodeByMaterialGrp3Grp4,
                                                              getUserCWID());
    }

    @Transactional
    public MaterialCodeByMaterialGrp3Grp4 saveMaterialCodeByMaterialGrp3Grp4Manual(
            MaterialCodeByMaterialGrp3Grp4 materialCodeByMaterialGrp3Grp4, String username) {
        materialCodeByMaterialGrp3Grp4.setErDat(LocalDate.now());
        materialCodeByMaterialGrp3Grp4.setErNam(username);
        materialCodeByMaterialGrp3Grp4.setManual(MANUAL);
        return save(materialCodeByMaterialGrp3Grp4);
    }

    @Transactional
    public boolean updateMaterialCodeByMaterialGrp3Grp4(MaterialCodeByMaterialGrp3Grp4 materialCodeByMaterialGrp3Grp4,
            Long id) {
        boolean isUpdateAllow = isUpdateAllowed(id, materialCodeByMaterialGrp3Grp4);
        if (!isUpdateAllow) {
            return isUpdateAllow;
        }
        String matnr = materialCodeByMaterialGrp3Grp4.getMatNr();
        String maktx = materialCodeByMaterialGrp3Grp4.getMakTx();
        String mvgr3 = materialCodeByMaterialGrp3Grp4.getMvGr3();
        String desc3 = materialCodeByMaterialGrp3Grp4.getDesc3();
        String mvgr4 = materialCodeByMaterialGrp3Grp4.getMvGr4();
        String desc4 = materialCodeByMaterialGrp3Grp4.getDesc4();
        LocalDate updat = LocalDate.now();
        LocalDate validFrom = materialCodeByMaterialGrp3Grp4.getValidFrom();
        LocalDate validTo = materialCodeByMaterialGrp3Grp4.getValidTo();

        String userCWID = getUserCWID();
        materialCodeByMaterialGrp3Grp4Repository.updateMaterialCodeByMaterialGrp3Grp4Manual(matnr, maktx, mvgr3, desc3,
                mvgr4, desc4, updat, userCWID, MANUAL, validFrom, validTo, id);
        return isUpdateAllow;
    }

    @Transactional
    public void deleteMaterialCodeByMaterialGrp3Grp4WhereNotManual() {
        materialCodeByMaterialGrp3Grp4Repository.deleteAllMaterialCodeByMaterialGrp3Grp4WhereNotManual();
    }

    public List<MaterialCodeByMaterialGrp3Grp4> findAll(boolean includeRemoved) {
        List<MaterialCodeByMaterialGrp3Grp4> materialCodeByMaterialGrp3Grp4List = null;

        if (includeRemoved) {
            materialCodeByMaterialGrp3Grp4List = materialCodeByMaterialGrp3Grp4Repository.findAllIncluldingRemoved();
        } else {
            materialCodeByMaterialGrp3Grp4List = materialCodeByMaterialGrp3Grp4Repository.findAllLatestData();
        }

        logger.info("findAllRecordsMaterialCodeByMaterialGrp3Grp4 Method List size: {}",
                materialCodeByMaterialGrp3Grp4List.size());
        return materialCodeByMaterialGrp3Grp4List;
    }

    public List<MaterialCodeByMaterialGrp3Grp4> findByVisitorFilter(String resultQuery) {
        String newResultQuery = "SELECT " + resultQuery;
        return materialCodeByMaterialGrp3Grp4Repository.findByVisitorFilter(newResultQuery);
    }

    public List<MaterialCodeByMaterialGrp3Grp4> findAllByStartAndEndDate(LocalDate startDate, LocalDate endDate,
            int limit, int offset) {
        return materialCodeByMaterialGrp3Grp4Repository.findAllByStartAndEndDate(startDate, endDate, limit, offset);
    }

    public List<MaterialCodeByMaterialGrp3Grp4> findAllByStartAndEndDateAndExpired(LocalDate startDate,
            LocalDate endDate, int limit, int offset, boolean expired) {
        return materialCodeByMaterialGrp3Grp4Repository.findAllByStartAndEndDateAndExpired(startDate, endDate, limit,
                offset, expired);
    }

    public Long totalRecords(LocalDate startDate, LocalDate endDate) {
        Long totalCount;
        if (startDate == null && endDate == null) {
            totalCount = materialCodeByMaterialGrp3Grp4Repository.count();
        } else {
            totalCount = materialCodeByMaterialGrp3Grp4Repository.calculateCountByDate(startDate, endDate);
        }
        return totalCount;
    }

    public List<MaterialCodeByMaterialGrp3Grp4> findAllIncludingRemoved() {
        return materialCodeByMaterialGrp3Grp4Repository.findAllIncluldingRemoved();
    }
}

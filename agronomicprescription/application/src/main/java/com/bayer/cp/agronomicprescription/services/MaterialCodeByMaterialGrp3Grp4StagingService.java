package com.bayer.cp.agronomicprescription.services;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import javax.inject.Inject;

import com.bayer.cp.agronomicprescription.repositories.MaterialCodeByMaterialGrp3Grp4StagingRepository;
import com.bayer.cp.agronomicprescription.repositories.entities.MaterialCodeByMaterialGrp3Grp4Staging;
import com.bayer.cp.agronomicprescription.repositories.projections.IMaterialCodeByMaterialGrp3Grp4StagingProjection;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class MaterialCodeByMaterialGrp3Grp4StagingService {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Inject
    private MaterialCodeByMaterialGrp3Grp4StagingRepository materialCodeByMaterialGrp3Grp4StagingRepository;

    public void deleteAllAndCreateNewMappingsInMaterialCodeByMaterialGrp3Grp4StagingTable() {
        // delete all rows from the table
        materialCodeByMaterialGrp3Grp4StagingRepository.deleteAllInBatch();

        // get mapped data
        List<IMaterialCodeByMaterialGrp3Grp4StagingProjection> newRecordsProjection = materialCodeByMaterialGrp3Grp4StagingRepository
                .joinMappingTables(LocalDate.now());

        // Map new records to hibernate entity
        List<MaterialCodeByMaterialGrp3Grp4Staging> newRecordsList = buildStagingEntityList(newRecordsProjection);

        logger.info("#12 staging records list size {}", newRecordsList.size());

     
        // Save all new records
        materialCodeByMaterialGrp3Grp4StagingRepository.saveAllAndFlush(newRecordsList);

       List<IMaterialCodeByMaterialGrp3Grp4StagingProjection> recordsWithUpperLimitValidToProjection = materialCodeByMaterialGrp3Grp4StagingRepository
                .findAllByValidToUpperLimit();

        List<MaterialCodeByMaterialGrp3Grp4Staging> recordsWithUpperLimitValidTo = buildStagingEntityList(
                recordsWithUpperLimitValidToProjection);

        materialCodeByMaterialGrp3Grp4StagingRepository.deleteAllInBatch();

        materialCodeByMaterialGrp3Grp4StagingRepository.saveAll(recordsWithUpperLimitValidTo); 

    }

    private List<MaterialCodeByMaterialGrp3Grp4Staging> buildStagingEntityList(
            List<IMaterialCodeByMaterialGrp3Grp4StagingProjection> stagingProjection) {
        return stagingProjection.stream()
                .map(s -> MaterialCodeByMaterialGrp3Grp4Staging.builder().matNr(s.getMatNr()).makTx(s.getMakTx())
                        .mvGr3(s.getMvGr3()).desc3(s.getDesc3()).mvGr4(s.getMvGr4()).desc4(s.getDesc4())
                        .validFrom(s.getValidFrom()).validTo(s.getValidTo()).build())
                .collect(Collectors.toList());
    }
}

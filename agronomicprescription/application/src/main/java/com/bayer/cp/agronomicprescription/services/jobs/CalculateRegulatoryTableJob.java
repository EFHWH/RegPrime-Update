package com.bayer.cp.agronomicprescription.services.jobs;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import javax.inject.Inject;

import com.bayer.cp.agronomicprescription.services.MaterialCodeByMaterialGrp3Grp4Service;
import com.bayer.cp.agronomicprescription.services.MaterialCodeByMaterialGrp3Grp4StagingService;
import com.bayer.cp.agronomicprescription.services.RegprimeDataService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CalculateRegulatoryTableJob {

    @Inject
    private MaterialCodeByMaterialGrp3Grp4Service materialCodeByMaterialGrp3Grp4Service;

    @Inject
    private MaterialCodeByMaterialGrp3Grp4StagingService materialCodeByMaterialGrp3Grp4StagingService;

    @Inject
    private RegprimeDataService regPrimeDataService;

    private final Logger logger = LoggerFactory.getLogger(getClass());

    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    //@Scheduled(cron = "${JOB_CALCREGULATORY_CRON:00 */15 * * * *}")
    //@SchedulerLock(name = "CalculateRegulatoryTableJob", lockAtMostFor = "10m")
    //@Transactional
    public void calculateRegulatoryTable() {
        logger.info("Scheduled Task 'Caclulate regulatory mapping table' executed on {}",
                LocalDateTime.now().format(formatter));
                
        materialCodeByMaterialGrp3Grp4StagingService.deleteAllAndCreateNewMappingsInMaterialCodeByMaterialGrp3Grp4StagingTable();
        materialCodeByMaterialGrp3Grp4Service.deleteExistingAndCreateNewMappingsInMaterialCodeByMaterialGrp3Grp4Table();
        
        logger.info("Scheduled Task 'Caclulate regulatory mapping table' finished on {}",
                LocalDateTime.now().format(formatter));
    }

}

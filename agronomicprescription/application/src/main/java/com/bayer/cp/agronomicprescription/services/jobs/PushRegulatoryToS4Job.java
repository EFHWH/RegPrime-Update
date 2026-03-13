package com.bayer.cp.agronomicprescription.services.jobs;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.inject.Inject;

import com.bayer.cp.agronomicprescription.external.s4.AgronomicPrescriptionAdapter;
import com.bayer.cp.agronomicprescription.external.s4.S4AgronomicPrescriptionException;
import com.bayer.cp.agronomicprescription.repositories.entities.MaterialCodeByMaterialGrp3Grp4;
import com.bayer.cp.agronomicprescription.services.MaterialCodeByMaterialGrp3Grp4Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;

public class PushRegulatoryToS4Job {

    @Inject
    private AgronomicPrescriptionAdapter apAdapter;

    @Inject
    private MaterialCodeByMaterialGrp3Grp4Service materialCodeByMaterialGrp3Grp4Service;

    private final Logger logger = LoggerFactory.getLogger(getClass());

    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    @Scheduled(cron = "${JOB_S4_CRON:00 20 21 * * *}", zone = "UTC")
    @SchedulerLock(name = "PushRegulatoryToS4Job", lockAtMostFor = "15m")
    public void fetchRegprimeData() {
        logger.info("Scheduled Task 'Push regulatory to S4' executed on {}", LocalDateTime.now().format(formatter));

        List<MaterialCodeByMaterialGrp3Grp4> mappingTableList = materialCodeByMaterialGrp3Grp4Service.findAll(false);
        logger.info("{} regulatory entries pushed to s4", mappingTableList.size());

        try {
            Long insertedEntries = apAdapter.pushMaterialCodeByMaterialGrp3Grp4(mappingTableList);
            logger.info("{} entries pushed to s4", insertedEntries);
        } catch (S4AgronomicPrescriptionException e) {
            logger.error("Could not push data to s4. Statuscode {}", e.getStatuscode());
        }

        logger.info("Scheduled Task 'Push regulatory to S4' finished on {}", LocalDateTime.now().format(formatter));
    }

}

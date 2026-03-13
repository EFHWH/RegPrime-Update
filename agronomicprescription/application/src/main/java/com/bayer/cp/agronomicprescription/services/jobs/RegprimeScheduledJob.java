package com.bayer.cp.agronomicprescription.services.jobs;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Collections;

import javax.inject.Inject;
import javax.transaction.Transactional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;

import com.bayer.cp.agronomicprescription.external.regprime.RegprimeException;
import com.bayer.cp.agronomicprescription.external.regprime.RegprimeAdapter;
import com.bayer.cp.agronomicprescription.repositories.entities.RegPrimeData;
import com.bayer.cp.agronomicprescription.services.RegprimeDataService;

public class RegprimeScheduledJob {

    @Inject
    private RegprimeDataService regprimeService;

    @Inject
    private RegprimeAdapter regprimeAdapter;

    private final Logger logger = LoggerFactory.getLogger(getClass());

    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    @Scheduled(cron = "${JOB_REGPRIME_CRON:00 00 21 * * *}", zone = "UTC")
    @SchedulerLock(name = "RegprimeScheduledJob", lockAtMostFor = "15m")
    @Transactional
    public void fetchRegprimeData() {
        logger.info("Scheduled Task 'Regprime Data Fetching' executed on {}", LocalDateTime.now().format(formatter));

        try {
            List<RegPrimeData> regprimeData = regprimeAdapter.getRegprimeData();

            if (regprimeData.isEmpty()) {
                logger.error("Regprimedata is empty. Do not save regprime data and keep old data");
            } else {
                regprimeService.saveRegprimeData(regprimeData);
                logger.info("{} regprime entries stored");
            }

        } catch (RegprimeException e) {
            logger.error("Could not fetch data from regprime", e);
        } finally {
            logger.info("Scheduled Task 'Regprime Data Fetching' finished on {}",
                    LocalDateTime.now().format(formatter));
        }

    }

}

package com.bayer.cp.agronomicprescription.configuration;

import javax.sql.DataSource;

import com.bayer.cp.agronomicprescription.services.jobs.CalculateRegulatoryTableJob;
import com.bayer.cp.agronomicprescription.services.jobs.PushRegulatoryToS4Job;
import com.bayer.cp.agronomicprescription.services.jobs.RegprimeScheduledJob;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;

import net.javacrumbs.shedlock.core.LockProvider;
import net.javacrumbs.shedlock.provider.jdbctemplate.JdbcTemplateLockProvider;

@Configuration
@EnableScheduling
@Profile("scheduled")
public class SchedulerConfig {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Bean
    @ConditionalOnProperty(value = "JOB_REGPRIME_ENABLED", matchIfMissing = true, havingValue = "true")
    public RegprimeScheduledJob createRegprimeScheduledJob() {
        logger.info("Create Regprime Scheduled Job");
        return new RegprimeScheduledJob();
    }

    @Bean
    @ConditionalOnProperty(value = "JOB_S4_ENABLED", matchIfMissing = true, havingValue = "true")
    public PushRegulatoryToS4Job createPushRegulatoryToS4Job() {
        logger.info("Create Push Regulatory to S4 Scheduled Job");
        return new PushRegulatoryToS4Job();
    }

  /*@Bean
    @ConditionalOnProperty(value = "JOB_CALCREGULATORY_ENABLED", matchIfMissing = true, havingValue = "true")
    public CalculateRegulatoryTableJob createCalculateRegulatoryTableJob() {
        logger.info("Create Calculate Regulatory Scheduled Job");
        return new CalculateRegulatoryTableJob();
    } */

    @Bean
    public LockProvider lockProvider(DataSource dataSource) {
        return new JdbcTemplateLockProvider(JdbcTemplateLockProvider.Configuration.builder()
                .withJdbcTemplate(new JdbcTemplate(dataSource)).usingDbTime() // Works on Postgres, MySQL, MariaDb, MS
                                                                              // SQL, Oracle, DB2, HSQL and H2
                .build());
    }
}

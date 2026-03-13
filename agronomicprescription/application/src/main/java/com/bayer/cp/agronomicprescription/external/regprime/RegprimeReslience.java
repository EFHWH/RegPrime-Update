package com.bayer.cp.agronomicprescription.external.regprime;

import java.time.Duration;

import javax.annotation.PostConstruct;

import com.sap.cloud.sdk.cloudplatform.resilience.ResilienceConfiguration;
import com.sap.cloud.sdk.cloudplatform.resilience.ResilienceIsolationMode;
import com.sap.cloud.sdk.cloudplatform.resilience.ResilienceConfiguration.CircuitBreakerConfiguration;
import com.sap.cloud.sdk.cloudplatform.resilience.ResilienceConfiguration.RetryConfiguration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class RegprimeReslience {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Value("${RESILIENCE_REGPRIME_RETRY_COUNT:3}")
    private int maxRetry;
    @Value("${RESILIENCE_REGPRIME_RETRY_WAITMS:5000}")
    private long retryWait;
    @Value("${RESILIENCE_REGPRIME_CIRCUITBREAKER:false}")
    private boolean enableCircuitBreaker;

    private ResilienceConfiguration resilienceConfig;

    @PostConstruct
    public void postConstruct() {

        logger.info("Initializing Regprime Resilience with {} retries, {}ms wait time and circuitbreaker = {}",
                String.valueOf(maxRetry), String.valueOf(retryWait), String.valueOf(enableCircuitBreaker));

        setResilienceConfig(ResilienceConfiguration.of("RegPrime")
            .isolationMode(ResilienceIsolationMode.NO_ISOLATION)
            .retryConfiguration(RetryConfiguration.of(maxRetry, Duration.ofMillis(retryWait)))
            .circuitBreakerConfiguration(enableCircuitBreaker ? CircuitBreakerConfiguration.of(): CircuitBreakerConfiguration.disabled()));
                        
        logger.info("Regprime Resilience initialized");

    }

    public ResilienceConfiguration getResilienceConfig() {
        return resilienceConfig;
    }

    private void setResilienceConfig(ResilienceConfiguration resilienceConfig) {
        this.resilienceConfig = resilienceConfig;
    }

}

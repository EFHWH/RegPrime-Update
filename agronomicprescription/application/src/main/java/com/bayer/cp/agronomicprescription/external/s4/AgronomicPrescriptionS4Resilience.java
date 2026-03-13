package com.bayer.cp.agronomicprescription.external.s4;

import java.time.Duration;

import javax.annotation.PostConstruct;

import com.sap.cloud.sdk.cloudplatform.resilience.ResilienceConfiguration;
import com.sap.cloud.sdk.cloudplatform.resilience.ResilienceIsolationMode;
import com.sap.cloud.sdk.cloudplatform.resilience.ResilienceConfiguration.CircuitBreakerConfiguration;
import com.sap.cloud.sdk.cloudplatform.resilience.ResilienceConfiguration.RetryConfiguration;
import com.sap.cloud.sdk.cloudplatform.resilience.ResilienceConfiguration.TimeLimiterConfiguration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class AgronomicPrescriptionS4Resilience {
    private final Logger logger = LoggerFactory.getLogger(getClass());

    // Settings for pushing regulatory table to s4 - runs not within user
    // transaction normally
    @Value("${RESILIENCE_S4_PUSH_RETRY_COUNT:1}")
    private int maxRetryPush;
    @Value("${RESILIENCE_S4_PUSH_RETRY_WAITMS:1000}")
    private long retryWaitPush;
    @Value("${RESILIENCE_S4_PUSH_CIRCUITBREAKER:true}")
    private boolean enableCircuitBreakerPush;
    @Value("${RESILIENCE_S4_PUSH_TIMEOUT_MS:300000}")
    private long timeoutPush;

    // Settings for accessing s4 within user tranaction
    @Value("${RESILIENCE_S4_RETRY_COUNT:3}")
    private int maxRetry;
    @Value("${RESILIENCE_S4_RETRY_WAITMS:200}")
    private long retryWait;
    @Value("${RESILIENCE_S4_CIRCUITBREAKER:true}")
    private boolean enableCircuitBreaker;
    @Value("${RESILIENCE_S4_TIMEOUTMS:10000}")
    private long timeout;

    // Settings for fetching material from s4 - runs not within user
    // transaction normally
    @Value("${RESILIENCE_S4_FETCHMAT_RETRY_COUNT:1}")
    private int maxRetryFetchMat;
    @Value("${RESILIENCE_S4_FETCHMAT_RETRY_WAITMS:1000}")
    private long retryWaitFetchMat;
    @Value("${RESILIENCE_S4_FETCHMAT_CIRCUITBREAKER:true}")
    private boolean enableCircuitBreakerFetchMat;
    @Value("${RESILIENCE_S4_FETCHMAT_TIMEOUT_MS:600000}")
    private long timeoutFetchMat;

    private ResilienceConfiguration resilienceConfigPush;
    private ResilienceConfiguration resilienceConfigUserTransaction;
    private ResilienceConfiguration resilienceConfigFetchMaterial;

    @PostConstruct
    public void postConstruct() {

        logger.info("Initializing S4 Resilience:  with {} retries, {}ms wait, {}ms timeout and circuitbreaker = {}",
                String.valueOf(maxRetry), String.valueOf(retryWait),String.valueOf(timeout), String.valueOf(enableCircuitBreaker));

        setResilienceConfig(ResilienceConfiguration.of("S4").isolationMode(ResilienceIsolationMode.NO_ISOLATION)
                .retryConfiguration(RetryConfiguration.of(maxRetry, Duration.ofMillis(retryWait)))
                .timeLimiterConfiguration(TimeLimiterConfiguration.of(Duration.ofMillis(timeout)))
                .circuitBreakerConfiguration(enableCircuitBreaker ? CircuitBreakerConfiguration.of()
                        : CircuitBreakerConfiguration.disabled()));

        logger.info("Initializing S4 Resilience for regulatory push: {} retries, {}ms wait, {}ms timeout and circuitbreaker = {}",
                String.valueOf(maxRetryPush), String.valueOf(retryWaitPush), String.valueOf(timeoutPush), String.valueOf(enableCircuitBreakerPush));

        setResilienceConfigForRegulatoryPush(
                ResilienceConfiguration.of("S4-Push").isolationMode(ResilienceIsolationMode.NO_ISOLATION)
                        .retryConfiguration(RetryConfiguration.of(maxRetryPush, Duration.ofMillis(retryWaitPush)))
                        .timeLimiterConfiguration(TimeLimiterConfiguration.of(Duration.ofMillis(timeoutPush)))
                        .circuitBreakerConfiguration(enableCircuitBreakerPush ? CircuitBreakerConfiguration.of()
                                : CircuitBreakerConfiguration.disabled()));

                                logger.info("Initializing S4 Resilience for regulatory push: {} retries, {}ms wait, {}ms timeout and circuitbreaker = {}",
                String.valueOf(maxRetryPush), String.valueOf(retryWaitPush), String.valueOf(timeoutPush), String.valueOf(enableCircuitBreakerPush));

                setResilienceConfigForFetchMaterial(
                ResilienceConfiguration.of("S4-FetchMat").isolationMode(ResilienceIsolationMode.NO_ISOLATION)
                        .retryConfiguration(RetryConfiguration.of(maxRetryFetchMat, Duration.ofMillis(retryWaitFetchMat)))
                        .timeLimiterConfiguration(TimeLimiterConfiguration.of(Duration.ofMillis(timeoutFetchMat)))
                        .circuitBreakerConfiguration(enableCircuitBreakerFetchMat ? CircuitBreakerConfiguration.of()
                                : CircuitBreakerConfiguration.disabled()));

        logger.info("Regprime S4 initialized");

    }

    public ResilienceConfiguration getResilienceConfig() {
        return resilienceConfigUserTransaction;
    }

    private void setResilienceConfig(ResilienceConfiguration resilienceConfig) {
        this.resilienceConfigUserTransaction = resilienceConfig;
    }

    public ResilienceConfiguration getResilienceConfigForRegulatoryPush() {
        return resilienceConfigPush;
    }

    private void setResilienceConfigForRegulatoryPush(ResilienceConfiguration resilienceConfig) {
        this.resilienceConfigPush = resilienceConfig;
    }

    public ResilienceConfiguration getResilienceConfigForFetchingMaterial() {
        return resilienceConfigFetchMaterial;
    }
    
    private void setResilienceConfigForFetchMaterial(ResilienceConfiguration resilienceConfig) {
        this.resilienceConfigFetchMaterial = resilienceConfig;
    }
}

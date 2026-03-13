package com.bayer.cp.agronomicprescription.external;

import javax.annotation.PostConstruct;

import com.sap.cloud.sdk.cloudplatform.connectivity.DestinationAccessor;
import com.sap.cloud.sdk.cloudplatform.connectivity.HttpDestination;
import com.sap.cloud.sdk.cloudplatform.connectivity.Destination;
import io.vavr.control.Try;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;


@Component
public class Destinations {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Value("${DESTINATION_S4PP:CS_ERP_S1X}")
    private String nameOfDestinationS4PP;
    @Value("${DESTINATION_S4:CS_ERP_S1X_NOPP}")
    private String nameOfDestinationS4;
    @Value("${DESTINATION_REGPRIME:CPI_REGPRIME}")
    private String nameOfDestintaionRegprime;

    @PostConstruct
    public void postConstruct() {
        logger.info("Configuring destinations");
        logger.info("Regprime Destination set to {}", nameOfDestintaionRegprime);
        logger.info("S4 PP Destination set to {}", nameOfDestinationS4PP);
        logger.info("S4 Destination set to {}", nameOfDestinationS4);
    }

    public HttpDestination getRegprimeDestination() {
        return DestinationAccessor.getDestination(nameOfDestintaionRegprime).asHttp();
    }

   
    public HttpDestination getS4DestinationWithPrincipalPropagation() {
       
         Try<Destination> maybeDestination = DestinationAccessor.tryGetDestination(nameOfDestinationS4PP);
         if (maybeDestination.isFailure()) {
             throw new IllegalStateException("Unable to retrieve 'nameOfDestinationS4PP'.", maybeDestination.getCause());
         }
         HttpDestination destination = maybeDestination.get().asHttp();      
         return destination;  
     } 

    public HttpDestination getS4Destination() {
        
         Try<Destination> maybeDestination = DestinationAccessor.tryGetDestination(nameOfDestinationS4);
         if (maybeDestination.isFailure()) {
             throw new IllegalStateException("Unable to retrieve 'nameOfDestinationS4'.", maybeDestination.getCause());
         }
         HttpDestination destination = maybeDestination.get().asHttp();      
         return destination;  
     }   
}

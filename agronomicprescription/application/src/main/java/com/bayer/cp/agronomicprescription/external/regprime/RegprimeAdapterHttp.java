package com.bayer.cp.agronomicprescription.external.regprime;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.inject.Inject;

import com.bayer.cp.agronomicprescription.external.Destinations;
import com.bayer.cp.agronomicprescription.repositories.entities.RegPrimeData;
import com.sap.cloud.sdk.cloudplatform.connectivity.HttpClientAccessor;
import com.sap.cloud.sdk.cloudplatform.connectivity.HttpDestination;
import com.sap.cloud.sdk.cloudplatform.connectivity.exception.DestinationAccessException;
import com.sap.cloud.sdk.cloudplatform.connectivity.exception.DestinationNotFoundException;
import com.sap.cloud.sdk.cloudplatform.resilience.ResilienceDecorator;

import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpGet;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

/*
 * The purpose of this class is to provide methods allowing to fetch the data
 * from RegPrimeSystem. It incorporates resilience methods, in case the system
 * is out of service.
 */
@Service
@ConditionalOnProperty(value = "agronomicprescription.mock.regprime", havingValue = "false")
public class RegprimeAdapterHttp implements RegprimeAdapter {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Inject
    private RegprimeReslience resilience;
    @Inject
    private Destinations destinations;

    /*
     * Methods below are responsible for fetching the data from RegPrime System.
     * When the system is not available, the return value of method is an empty
     * list. If the response code of RegPrime system is other than 200, it will also
     * return an empty list.
     */
    public List<RegPrimeData> getRegprimeData(){
        logger.info("# 0 - Fetching regprime data");
        HttpResponse httpResponse = executeFetchRegPrimeData();
        List<RegPrimeData> regPrimeData = new ArrayList<>();

        if (httpResponse != null && httpResponse.getStatusLine().getStatusCode() == 200) {
            logger.info("# 1 - Regprime status Code is {}", httpResponse.getStatusLine().getStatusCode());
            try {
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(httpResponse.getEntity().getContent()));
                StringBuilder result = new StringBuilder();
                String line = null;
                while ((line = reader.readLine()) != null) {
                    result.append(line);
                }
                reader.close();
                String resultString = result.toString();
                JSONObject jsonObject = new JSONObject(resultString);
                JSONArray array = jsonObject.getJSONObject("ns2:_-BAY3_-ICBR_REGPRIME.Response").getJSONObject("OUTPUT")
                        .getJSONArray("item");

                for (int i = 0; i < array.length(); i++) {
                    JSONObject obj = array.getJSONObject(i);
                    String reguvp = obj.getString("REGUVP").replaceFirst("^0+(?!$)", "").trim(); //remove leading zeros and whitespaces
                    String regnum = obj.getString("REGNUM").replaceFirst("^0+(?!$)", "").trim(); //remove leading zeros and whitespaces
                    String crpcode = obj.getString("CRPCODE").trim();
                    String crpname = obj.getString("CRPNAME");
                    String trgtcode = obj.getString("TRGTCODE").trim();
                    String trgtname = obj.getString("TRGTNAME");
                    RegPrimeData regPrimeDataObject = RegPrimeData.builder().regUvp(reguvp).regNum(regnum)
                            .crpCode(crpcode).crpName(crpname).trgtCode(trgtcode).trgtName(trgtname)
                            .erDat(LocalDate.now()).build();
                    regPrimeData.add(regPrimeDataObject);
                }
                logger.info("#2 RegPrimeDataList: {}",regPrimeData.size());
                return regPrimeData;
            } catch (IOException e) {
                logger.error("Unable to map regprime data: IOException: " + e.getMessage());
                throw new RegprimeException(httpResponse,e);
            }
        } else {
            logger.error("# 1 - Regprime status Code is {}", httpResponse!=null?httpResponse.getStatusLine().getStatusCode():"null");
            throw new RegprimeException(httpResponse,null);
        }
    }

    private HttpResponse executeFetchRegPrimeData() {
        return ResilienceDecorator.executeSupplier(this::fetchRegPrimeData, resilience.getResilienceConfig(), e -> {
            logger.warn("Fallback called because of exception.", e);
            return null;
        });
    }

    private HttpResponse fetchRegPrimeData() {
        try {
            HttpDestination destination = destinations.getRegprimeDestination();
            HttpClient client = HttpClientAccessor.getHttpClient(destination);
            HttpResponse httpResponse = null;
            try {
                httpResponse = client.execute(new HttpGet());
                return httpResponse;
            } catch (IOException e) {
                logger.warn("IOException: " + e.getMessage());
            }
        } catch (DestinationNotFoundException e) {
            logger.warn("DestinationNotFoundException: " + e.getMessage());
        } catch (DestinationAccessException e) {
            logger.info("DestinationAccessException: " + e.getMessage());
        }
        return null;
    }
}

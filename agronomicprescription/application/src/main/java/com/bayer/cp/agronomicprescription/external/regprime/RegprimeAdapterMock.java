package com.bayer.cp.agronomicprescription.external.regprime;

import java.util.Collections;
import java.util.List;

import com.bayer.cp.agronomicprescription.repositories.entities.RegPrimeData;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
//Mock implementation class for local Environment, currently method not Implemented just define and return null value
@Service
@ConditionalOnProperty(value = "agronomicprescription.mock.regprime", havingValue = "true")
public class RegprimeAdapterMock implements RegprimeAdapter{

    @Override
    public List<RegPrimeData> getRegprimeData() {
        return Collections.emptyList();
    }
    
}

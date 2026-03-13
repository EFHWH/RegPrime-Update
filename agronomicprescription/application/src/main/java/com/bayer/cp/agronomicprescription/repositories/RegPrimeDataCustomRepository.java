package com.bayer.cp.agronomicprescription.repositories;

import java.util.List;

import com.bayer.cp.agronomicprescription.repositories.entities.RegPrimeData;

public interface RegPrimeDataCustomRepository {
    
    List<RegPrimeData> findByVisitorFilter (String resultQuery);
}

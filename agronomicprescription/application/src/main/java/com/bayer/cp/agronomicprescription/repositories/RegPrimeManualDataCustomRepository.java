package com.bayer.cp.agronomicprescription.repositories;

import java.util.List;

import com.bayer.cp.agronomicprescription.repositories.entities.RegPrimeManualData;

public interface RegPrimeManualDataCustomRepository {
    List<RegPrimeManualData> findByVisitorFilter (String resultQuery);
}

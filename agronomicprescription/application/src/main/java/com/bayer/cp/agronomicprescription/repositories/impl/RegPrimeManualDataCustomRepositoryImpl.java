package com.bayer.cp.agronomicprescription.repositories.impl;


import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;

import com.bayer.cp.agronomicprescription.repositories.RegPrimeManualDataCustomRepository;
import com.bayer.cp.agronomicprescription.repositories.entities.RegPrimeManualData;

import org.springframework.stereotype.Repository;

@Repository
public class RegPrimeManualDataCustomRepositoryImpl implements RegPrimeManualDataCustomRepository {

    @PersistenceContext
    EntityManager em;
    
    @Override
    public List<RegPrimeManualData> findByVisitorFilter (String resultQuery) {  
        Query q = em.createNativeQuery(resultQuery, RegPrimeManualData.class);
        List<RegPrimeManualData> regPrimeManualDataList = q.getResultList();                  
        return regPrimeManualDataList;
        } 
    
}

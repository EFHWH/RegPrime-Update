package com.bayer.cp.agronomicprescription.repositories.impl;


import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;

import com.bayer.cp.agronomicprescription.repositories.RegPrimeDataCustomRepository;
import com.bayer.cp.agronomicprescription.repositories.entities.RegPrimeData;

import org.springframework.stereotype.Repository;

@Repository
public class RegPrimeDataCustomRepositoryImpl implements RegPrimeDataCustomRepository{

    @PersistenceContext
    EntityManager em;
    
    @Override
    public List<RegPrimeData> findByVisitorFilter (String resultQuery) {  
        Query q = em.createNativeQuery(resultQuery, RegPrimeData.class);
        List<RegPrimeData> regPrimeDataList = q.getResultList();                  
        return regPrimeDataList;
        } 
    
}

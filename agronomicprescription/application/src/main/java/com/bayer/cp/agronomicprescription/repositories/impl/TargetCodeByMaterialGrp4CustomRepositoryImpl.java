package com.bayer.cp.agronomicprescription.repositories.impl;


import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;

import com.bayer.cp.agronomicprescription.repositories.TargetCodeByMaterialGrp4CustomRepository;
import com.bayer.cp.agronomicprescription.repositories.entities.TargetCodeByMaterialGrp4;

public class TargetCodeByMaterialGrp4CustomRepositoryImpl implements TargetCodeByMaterialGrp4CustomRepository{

    
    @PersistenceContext
    EntityManager em;
    
    @Override    
    public List<TargetCodeByMaterialGrp4> findByVisitorFilter (String resultQuery) {  
        Query q = em.createNativeQuery(resultQuery, TargetCodeByMaterialGrp4.class);
        List<TargetCodeByMaterialGrp4> targetCodeByMaterialGrp4List = q.getResultList();                  
        return targetCodeByMaterialGrp4List;
        }     
    
    
}

package com.bayer.cp.agronomicprescription.repositories.impl;

import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;

import com.bayer.cp.agronomicprescription.repositories.CropCodeByMaterialGrp3CustomRepository;
import com.bayer.cp.agronomicprescription.repositories.entities.CropCodeByMaterialGrp3;

public class CropCodeByMaterialGrp3CustomRepositoryImpl implements CropCodeByMaterialGrp3CustomRepository {

    @PersistenceContext
    EntityManager em;    

    public List<CropCodeByMaterialGrp3> findByVisitorFilter (String resultQuery) {  
        Query q = em.createNativeQuery(resultQuery, CropCodeByMaterialGrp3.class);
        List<CropCodeByMaterialGrp3> numberByMaterialList = q.getResultList();                  
        return numberByMaterialList;
        } 
    
}

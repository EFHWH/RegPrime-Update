package com.bayer.cp.agronomicprescription.repositories.impl;


import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;

import com.bayer.cp.agronomicprescription.repositories.NumberByMaterialCustomRepository;
import com.bayer.cp.agronomicprescription.repositories.entities.NumberByMaterial;

public class NumberByMaterialCustomRepositoryImpl implements NumberByMaterialCustomRepository {

    @PersistenceContext
    EntityManager em;

    @Override        
    public List<NumberByMaterial> findByVisitorFilter (String resultQuery) {          
        Query q = em.createNativeQuery(resultQuery, NumberByMaterial.class);
        List<NumberByMaterial> numberByMaterialList = q.getResultList();                
        return numberByMaterialList;
        }

       
    
}

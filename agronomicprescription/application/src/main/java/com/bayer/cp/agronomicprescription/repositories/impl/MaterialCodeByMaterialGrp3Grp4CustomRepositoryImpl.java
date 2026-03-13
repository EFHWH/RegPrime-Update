package com.bayer.cp.agronomicprescription.repositories.impl;


import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;

import com.bayer.cp.agronomicprescription.repositories.MaterialCodeByMaterialGrp3Grp4CustomRepository;
import com.bayer.cp.agronomicprescription.repositories.entities.MaterialCodeByMaterialGrp3Grp4;

public class MaterialCodeByMaterialGrp3Grp4CustomRepositoryImpl implements MaterialCodeByMaterialGrp3Grp4CustomRepository{
    
    @PersistenceContext
    EntityManager em;
    
    public List<MaterialCodeByMaterialGrp3Grp4> findByVisitorFilter (String resultQuery) {  
        Query q = em.createNativeQuery(resultQuery, MaterialCodeByMaterialGrp3Grp4.class);
        List<MaterialCodeByMaterialGrp3Grp4> materialCodeByMaterialGrp3Grp4List = q.getResultList();                  
        return materialCodeByMaterialGrp3Grp4List;
        }  
    
}

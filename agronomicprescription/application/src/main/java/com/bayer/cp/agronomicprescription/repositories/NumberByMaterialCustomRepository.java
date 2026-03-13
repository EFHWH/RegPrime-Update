package com.bayer.cp.agronomicprescription.repositories;

import java.util.List;

import com.bayer.cp.agronomicprescription.repositories.entities.NumberByMaterial;

public interface NumberByMaterialCustomRepository {
        public List<NumberByMaterial> findByVisitorFilter (String resultQuery); 

}

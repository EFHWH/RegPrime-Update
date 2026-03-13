package com.bayer.cp.agronomicprescription.repositories;

import java.util.List;

import com.bayer.cp.agronomicprescription.repositories.entities.CropCodeByMaterialGrp3;

public interface CropCodeByMaterialGrp3CustomRepository {
    public List<CropCodeByMaterialGrp3> findByVisitorFilter (String resultQuery);
}

package com.bayer.cp.agronomicprescription.repositories;

import java.util.List;

import com.bayer.cp.agronomicprescription.repositories.entities.TargetCodeByMaterialGrp4;

public interface TargetCodeByMaterialGrp4CustomRepository {
    List<TargetCodeByMaterialGrp4> findByVisitorFilter (String resultQuery);
}

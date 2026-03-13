package com.bayer.cp.agronomicprescription.repositories;

import java.util.List;

import com.bayer.cp.agronomicprescription.repositories.entities.MaterialCodeByMaterialGrp3Grp4;

public interface MaterialCodeByMaterialGrp3Grp4CustomRepository {
    public List<MaterialCodeByMaterialGrp3Grp4> findByVisitorFilter (String resultQuery);
}

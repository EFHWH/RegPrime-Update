package com.bayer.cp.agronomicprescription.repositories.projections;

import java.time.LocalDate;

public interface IMaterialCodeByMaterialGrp3Grp4StagingProjection {
    
    String getMatNr();
    String getMakTx();
    String getMvGr3();
    String getDesc3();
    String getMvGr4();
    String getDesc4();
    LocalDate getValidFrom();
    LocalDate getValidTo();
    
    
}

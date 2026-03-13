package com.bayer.cp.agronomicprescription.repositories;

import java.time.LocalDate;
import java.util.List;

import com.bayer.cp.agronomicprescription.repositories.entities.MaterialCodeByMaterialGrp3Grp4Staging;
import com.bayer.cp.agronomicprescription.repositories.projections.IMaterialCodeByMaterialGrp3Grp4StagingProjection;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface MaterialCodeByMaterialGrp3Grp4StagingRepository extends JpaRepository<MaterialCodeByMaterialGrp3Grp4Staging, Long> {
    
    @Query(value = "SELECT matnr, maktx, mvgr3, desc3, mvgr4, desc4, valid_from as validfrom, valid_to as validto FROM regprime_material_code_by_material_grp3_grp4_staging EXCEPT" + 
    " SELECT matnr, maktx, mvgr3, desc3, mvgr4, desc4, valid_from, valid_to FROM regprime_material_code_by_material_grp3_grp4 as trg WHERE trg.removed is not true", 
    nativeQuery = true)            
    List<IMaterialCodeByMaterialGrp3Grp4StagingProjection> findAllNewEntriesMaterialCodeByMaterialGrp3Grp4Staging();   

   
    @Transactional
    @Query(
        value = "SELECT n.matnr, n.maktx, c.mvgr3, c.desc3, t.mvgr4, t.desc4, n.valid_from as validfrom, n.valid_to as validto FROM regprime_data as r " +
                "INNER JOIN regprime_number_by_material AS n ON (r.reguvp = n.reguvp and r.regnum = n.regnum) AND (n.valid_from <= ?1 AND n.valid_to > ?1) " +
                "INNER JOIN regprime_crop_code_by_material_grp3 AS c ON r.crpcode = c.crpcode AND (c.valid_from <= ?1 AND c.valid_to > ?1) " +
                "INNER JOIN regprime_target_code_by_material_grp4 AS t ON r.trgtcode = t.trgtcode AND (t.valid_from <= ?1 AND t.valid_to > ?1) "+
                "GROUP BY matnr, maktx, mvgr3, desc3, mvgr4, desc4, validfrom, validto",
        nativeQuery = true)
    List<IMaterialCodeByMaterialGrp3Grp4StagingProjection> joinMappingTables(LocalDate dateToday);


    @Query(value = "SELECT r.matnr, r.maktx, r.mvgr3, r.desc3, r.mvgr4, r.desc4, r.valid_from as validfrom, r.valid_to as validto FROM regprime_material_code_by_material_grp3_grp4_staging r INNER JOIN (" + 
    " SELECT matnr, maktx, mvgr3, desc3, mvgr4, desc4, MAX(valid_to) as validto FROM regprime_material_code_by_material_grp3_grp4_staging as s GROUP BY s.matnr, s.maktx, s.mvgr3, s.desc3, s.mvgr4, s.desc4) m ON "+
    "r.matnr = m.matnr AND r.mvgr3 = m.mvgr3 AND r.mvgr4 = m.mvgr4 AND r.maktx = m.maktx AND r.desc4 = m.desc4 AND r.valid_to = m.validto", 
    nativeQuery = true)            
    List<IMaterialCodeByMaterialGrp3Grp4StagingProjection> findAllByValidToUpperLimit();  

    
}

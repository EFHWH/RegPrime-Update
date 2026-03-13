package com.bayer.cp.agronomicprescription.repositories;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.bayer.cp.agronomicprescription.repositories.entities.TargetCodeByMaterialGrp4;
import com.bayer.cp.agronomicprescription.repositories.projections.ITargetCodeCount;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface TargetCodeByMaterialGrp4Repository extends JpaRepository<TargetCodeByMaterialGrp4, Long>,TargetCodeByMaterialGrp4CustomRepository {

    @Query(value = "SELECT * FROM regprime_target_code_by_material_grp4 t ORDER BY t.id LIMIT ?1 OFFSET ?2", nativeQuery = true)
    List<TargetCodeByMaterialGrp4> findAllTargetCodeByMaterialGrp4(int limit, int skip);
    
    @Query(value = "SELECT * FROM regprime_target_code_by_material_grp4 t WHERE trgtcode = ?1 AND mvgr4 = ?2", nativeQuery = true)
    Optional<TargetCodeByMaterialGrp4> findTargetCodeByTrgtcodeAndMvGr4(String trgtcode, String mvgr4);
  
    @Modifying
    @Query(value = "UPDATE regprime_target_code_by_material_grp4 t SET trgtcode = ?1, mvgr4 = ?2, updat = ?3, updname = ?4, manual = 'X', valid_from = ?5, valid_to = ?6 WHERE t.id = ?7",
        nativeQuery = true)
    void updateTargetCodeByMaterialGrp4(String trgtcode, String mvgr4, LocalDate updat, String updname, LocalDate validfrom, LocalDate validto, Long id);

    @Query(value = "SELECT t.trgtcode AS trgtCode, COUNT(t.trgtcode) AS totalTrgtCode FROM regprime_target_code_by_material_grp4 AS t WHERE t.ernam IS NULL GROUP BY t.trgtcode",
        nativeQuery = true)
    List<ITargetCodeCount> getTargetCodeCountForEachEntry();

    
    @Query(value = "SELECT * FROM regprime_target_code_by_material_grp4 t WHERE trgtcode = ?1 AND mvgr4 = ?2 AND valid_from <= ?3 AND valid_to > ?3 ", nativeQuery = true)
    List<TargetCodeByMaterialGrp4> trgtCodeByValidDate(String trgtCode, String mvgr4, LocalDate today);
}

package com.bayer.cp.agronomicprescription.repositories;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.bayer.cp.agronomicprescription.repositories.entities.CropCodeByMaterialGrp3;
import com.bayer.cp.agronomicprescription.repositories.projections.ICropCodeCount;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface CropCodeByMaterialGrp3Repository extends JpaRepository<CropCodeByMaterialGrp3, Long>,CropCodeByMaterialGrp3CustomRepository {
    

    @Query(value = "SELECT * FROM regprime_crop_code_by_material_grp3 c ORDER BY c.id LIMIT ?1 OFFSET ?2", nativeQuery = true)
    List<CropCodeByMaterialGrp3> findAllCropCodeByMaterialGrp3(int limit, int offset);

    @Query(value = "SELECT * FROM regprime_crop_code_by_material_grp3 c WHERE crpcode = ?1 AND mvgr3 = ?2", nativeQuery = true)
    Optional<CropCodeByMaterialGrp3> findCropCodeByCrpcodeAndMvgr3(String crpcode, String mvgr3);


    @Query(value = "SELECT * FROM regprime_crop_code_by_material_grp3 c WHERE crpCode = ?1 AND mvGr3 = ?2 AND valid_from <= ?3 AND valid_to > ?3 ", nativeQuery = true)
    List<CropCodeByMaterialGrp3> cropCodeByValidDate(String cropCode, String mvgr3, LocalDate today);

    @Modifying
    @Query(
        value = "UPDATE regprime_crop_code_by_material_grp3 c SET crpcode = ?1, mvgr3 = ?2, updat = ?3, updname = ?4, manual = 'X', valid_from = ?5, valid_to = ?6 WHERE c.id = ?7",
        nativeQuery = true)
    void updateCropCodeByMaterialGrp3(String crpcode, String mvgr3, LocalDate updat, String updname, LocalDate validfrom, LocalDate validto, Long id);

    @Query(
        value = "SELECT COUNT(crpcode) FROM regprime_crop_code_by_material_grp3 c WHERE c.crpcode = ?1 AND c.mvgr3 IS NOT NULL",
        nativeQuery = true
    )
    int getCountForEachCrpCodeInCropCodeByMaterialGrp3WhereMvrg3NotNull(String crpcode);

    @Query(
        value = "SELECT c.crpcode AS crpCode, COUNT(c.crpcode) AS totalCrpCode FROM regprime_crop_code_by_material_grp3 AS c WHERE c.ernam IS NULL GROUP BY c.crpcode",
        nativeQuery = true        
    )
    List<ICropCodeCount> getCrpCodeCountForEachEntry(); // should exclude manual entries probably

    @Modifying
    @Query(value = "DELETE FROM regprime_crop_code_by_material_grp3 c WHERE c.id = ?1", nativeQuery = true)
    void deleteCrpCodeByMaterialGrp3ById(Long id);

}

package com.bayer.cp.agronomicprescription.repositories;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.bayer.cp.agronomicprescription.repositories.entities.MaterialCodeByMaterialGrp3Grp4;
import com.bayer.cp.agronomicprescription.repositories.projections.IMappingTablesJoin;
import com.bayer.cp.agronomicprescription.repositories.projections.IMaterialCodeByMaterialGrp3Grp4Projection;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface MaterialCodeByMaterialGrp3Grp4Repository extends JpaRepository<MaterialCodeByMaterialGrp3Grp4, Long>,MaterialCodeByMaterialGrp3Grp4CustomRepository {
    
    
    @Modifying
    @Query(value = "UPDATE regprime_material_code_by_material_grp3_grp4 SET removed = true, updat = ?4 WHERE matnr = ?1 AND mvgr3 = ?2  AND mvgr4 = ?3 AND (manual is null OR manual <> 'X') AND removed is not true", nativeQuery = true)
    public void markAsRemovedMaterialCodeByMaterialGrp3Grp4(String matnr, String mvgr3, String mvgr4, LocalDate dateToday);    
    
    @Query(value = "SELECT matnr, maktx, mvgr3, desc3, mvgr4, desc4, valid_from, valid_to FROM regprime_material_code_by_material_grp3_grp4 as trg WHERE trg.removed is not true OR trg.manual <> 'X' EXCEPT" + 
    " SELECT matnr, maktx, mvgr3, desc3, mvgr4, desc4, valid_from, valid_to FROM regprime_material_code_by_material_grp3_grp4_staging", 
    nativeQuery = true)            
    public List<IMaterialCodeByMaterialGrp3Grp4Projection> findAllDeletedEntriesMaterialCodeByMaterialGrp3Grp4();     
    
    @Query(
        value = "SELECT n.matnr AS MatNr, n.maktx AS MakTx, c.mvgr3 AS MvGr3, c.desc3 AS Desc3, t.mvgr4 AS MvGr4, t.desc4 AS Desc4, r.id as RegprimeId FROM REGPRIME_DATA as r " +
                "INNER JOIN regprime_number_by_material AS n ON (r.reguvp = n.reguvp and r.regnum = n.regnum) AND (n.valid_from <= ?1 AND n.valid_to > ?1) " +
                "INNER JOIN regprime_crop_code_by_material_grp3 AS c ON r.crpcode = c.crpcode AND (c.valid_from <= ?1 AND c.valid_to > ?1) " +
                "INNER JOIN regprime_target_code_by_material_grp4 AS t ON r.trgtcode = t.trgtcode AND (t.valid_from <= ?1 AND t.valid_to > ?1)",
        nativeQuery = true)
    List<IMappingTablesJoin> getJoinedMappingTables(LocalDate dateToday);

    @Modifying
    @Query(
        value = "UPDATE MaterialCodeByMaterialGrp3Grp4 m SET m.matNr = ?1, m.makTx = ?2, m.mvGr3 = ?3, m.desc3 = ?4, m.mvGr4 = ?5, m.desc4 = ?6, m.upDat = ?7, m.updName = ?8, m.manual = ?9, m.validFrom = ?10, m.validTo = ?11 WHERE m.id = ?12",
        nativeQuery = false                 
    )
    void updateMaterialCodeByMaterialGrp3Grp4Manual(String matnr, String maktx, String mvgr3, String desc3, String mvgr4, String desc4, LocalDate updat, String updname, String manual, LocalDate validFrom, LocalDate validTo, Long id);
    
    @Modifying
    @Query(
        value = "UPDATE regprime_material_code_by_material_grp3_grp4 c SET matnr = ?1, maktx = ?2, mvgr3 = ?3, desc3 = ?4, mvgr4 = ?5, desc4 = ?6 updat = ?7, updname = ?8, valid_from = ?9, valid_to = ?10 WHERE c.id = ?11",
        nativeQuery = true)
    void updateMaterialCodeByMaterialGrp3Grp4(String matnr, String maktx, String mvgr3, String desc3, String mvgr4, String desc4, LocalDate updat, String updname, LocalDate validfrom, LocalDate validto, Long id);
    
    @Modifying
    @Query(value = "DELETE FROM regprime_material_code_by_material_grp3_grp4 m WHERE m.manual is null or m.manual = ''", nativeQuery = true)
    void deleteAllMaterialCodeByMaterialGrp3Grp4WhereNotManual();
       
    @Query(value = "SELECT new com.bayer.cp.agronomicprescription.repositories.entities.MaterialCodeByMaterialGrp3Grp4(id,matNr,TRIM(LEADING '0' FROM matNr) as  matNrNoLeadZeros,makTx,mvGr3,desc3,mvGr4,desc4,erDat,erNam,upDat,updName,manual,validFrom,validTo,removed) FROM MaterialCodeByMaterialGrp3Grp4 t WHERE t.removed is not true")
    List<MaterialCodeByMaterialGrp3Grp4> findAllLatestData();

    @Query(value = "SELECT new com.bayer.cp.agronomicprescription.repositories.entities.MaterialCodeByMaterialGrp3Grp4(id,matNr,TRIM(LEADING '0' FROM matNr) as  matNrNoLeadZeros,makTx,mvGr3,desc3,mvGr4,desc4,erDat,erNam,upDat,updName,manual,validFrom,validTo, removed) FROM MaterialCodeByMaterialGrp3Grp4 t")
    List<MaterialCodeByMaterialGrp3Grp4> findAllIncluldingRemoved();

    @Query(value = "SELECT new com.bayer.cp.agronomicprescription.repositories.entities.MaterialCodeByMaterialGrp3Grp4(id,matNr,TRIM(LEADING '0' FROM matNr) as  matNrNoLeadZeros,makTx,mvGr3,desc3,mvGr4,desc4,erDat,erNam,upDat,updName,manual,validFrom,validTo, removed) FROM MaterialCodeByMaterialGrp3Grp4 t where id = ?1  ")
    Optional<MaterialCodeByMaterialGrp3Grp4> findById(Long id);    
  
    @Query(value = "SELECT * FROM regprime_material_code_by_material_grp3_grp4 r where r.updat >= ?1 AND r.updat <= ?2 ORDER BY r.id LIMIT ?3 OFFSET ?4", nativeQuery = true)
    List<MaterialCodeByMaterialGrp3Grp4> findAllByStartAndEndDate(LocalDate startDate, LocalDate endDate, int limit, int offset);     
    
    @Query(value = "SELECT COUNT(m) FROM MaterialCodeByMaterialGrp3Grp4 m where m.upDat >= ?1 AND m.upDat <= ?2")    
    Long calculateCountByDate(LocalDate startDate, LocalDate endDate);

    @Query(value = "SELECT * FROM regprime_material_code_by_material_grp3_grp4 r where r.updat >= ?1 AND r.updat <= ?2 AND r.removed = ?5 ORDER BY r.id LIMIT ?3 OFFSET ?4", nativeQuery = true)
    List<MaterialCodeByMaterialGrp3Grp4> findAllByStartAndEndDateAndExpired(LocalDate startDate,
            LocalDate endDate, int limit, int offset, boolean expired);        
}

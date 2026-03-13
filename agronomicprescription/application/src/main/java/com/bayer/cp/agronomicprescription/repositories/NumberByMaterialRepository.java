package com.bayer.cp.agronomicprescription.repositories;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.bayer.cp.agronomicprescription.repositories.entities.NumberByMaterial;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface NumberByMaterialRepository extends JpaRepository<NumberByMaterial, Long>,NumberByMaterialCustomRepository {

    @Query(value = "SELECT * FROM regprime_number_by_material n WHERE reguvp = ?1 AND regnum = ?2 AND matnr = ?3", nativeQuery = true)
    NumberByMaterial findNumberByMaterialByReguvpAndRegnumAndMatnr(String reguvp, String regnum, String matnr);

    
    @Query(value = "SELECT * FROM regprime_number_by_material n WHERE reguvp = ?1 AND regnum = ?2 AND matnr = ?3 AND valid_from <= ?4 AND valid_to > ?4", nativeQuery = true)
    List<NumberByMaterial> findMaterialByReguvpAndRegnumAndMatnrAndValidDate(String reguvp, String regnum, String matnr, LocalDate today);
    
    @Modifying
    @Query(value = "DELETE FROM regprime_number_by_material", nativeQuery = true)
    void deleteAllNumberByMaterial(); 

    @Modifying
    @Query(value = "delete from regprime_number_by_material where matnr not in (select distinct(m.matnr) from regprime_number_by_material m inner join regprime_data r on m.reguvp = r.reguvp and m.regnum = r.regnum)", nativeQuery = true)    
    void deleteNotMatchedNumberByMaterial();
    
    @Query(value = "SELECT new com.bayer.cp.agronomicprescription.repositories.entities.NumberByMaterial(id,regUvp,regNum,matNr,TRIM(LEADING '0' FROM matNr) as matNrNoLeadZeros,makTx,erDat,validFrom,validTo,version,upDat,updName) FROM NumberByMaterial ")
    List<NumberByMaterial> findAll();

    @Query(value = "SELECT new com.bayer.cp.agronomicprescription.repositories.entities.NumberByMaterial(id,regUvp,regNum,matNr,TRIM(LEADING '0' FROM matNr) as matNrNoLeadZeros,makTx,erDat,validFrom,validTo,version,upDat,updName) FROM NumberByMaterial WHERE validFrom <= ?1 AND validTo > ?1  AND upDat <> ?1")
    List<NumberByMaterial> findInvalidRecords(LocalDate today);

    @Query(value = "SELECT new com.bayer.cp.agronomicprescription.repositories.entities.NumberByMaterial(id,regUvp,regNum,matNr,TRIM(LEADING '0' FROM matNr) as matNrNoLeadZeros,makTx,erDat,validFrom,validTo,version,upDat,updName) FROM NumberByMaterial where id = ?1  ")
    Optional<NumberByMaterial> findById(Long id);

    @Modifying
    @Query(value = "UPDATE regprime_number_by_material t SET valid_from = ?1, valid_to = ?2, updat = ?3, updname = ?4 WHERE t.id = ?5",
        nativeQuery = true)
    void updateNumberBymaterialCode(LocalDate validfrom, LocalDate validto, LocalDate updat, String updname, Long id);
    
}

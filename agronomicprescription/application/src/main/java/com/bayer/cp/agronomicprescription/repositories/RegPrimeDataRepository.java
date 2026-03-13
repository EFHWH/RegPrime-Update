package com.bayer.cp.agronomicprescription.repositories;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.bayer.cp.agronomicprescription.repositories.dto.CropDtoFromRegPrime;
import com.bayer.cp.agronomicprescription.repositories.dto.TargetDtoFromRegPrime;
import com.bayer.cp.agronomicprescription.repositories.entities.RegPrimeData;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface RegPrimeDataRepository extends JpaRepository<RegPrimeData, Long>, RegPrimeDataCustomRepository {

    @Query(value = "SELECT * FROM regprime_data r ORDER BY r.id LIMIT ?1 OFFSET ?2", nativeQuery = true)
    List<RegPrimeData> findAllRegPrimeData(int limit, int offset);

    @Modifying
    @Query(value = "DELETE FROM regprime_data", nativeQuery = true)
    void deleteRegPrimeData();

    @Query(value = "SELECT DISTINCT r.trgtCode FROM RegPrimeData r INNER JOIN NumberByMaterial n ON r.regUvp = n.regUvp And r.regNum = n.regNum")
    Set<String> getDistinctTargetCodeByMtrNum();


    @Query(value = "SELECT DISTINCT NEW com.bayer.cp.agronomicprescription.repositories.dto.CropDtoFromRegPrime( r.crpCode, r.crpName) FROM RegPrimeData r")
    Optional<Set<CropDtoFromRegPrime>> getDisinctCropCodes();

    @Query(value = "SELECT DISTINCT NEW com.bayer.cp.agronomicprescription.repositories.dto.TargetDtoFromRegPrime( r.trgtCode, r.trgtName) FROM RegPrimeData r")
    Optional<Set<TargetDtoFromRegPrime>> getDisinctTargetCodes();
}

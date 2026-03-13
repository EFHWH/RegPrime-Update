package com.bayer.cp.agronomicprescription.repositories;

import com.bayer.cp.agronomicprescription.repositories.entities.RegPrimeManualData;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.bayer.cp.agronomicprescription.repositories.dto.CropDtoFromRegPrime;
import com.bayer.cp.agronomicprescription.repositories.dto.TargetDtoFromRegPrime;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface RegPrimeManualDataRepository
        extends JpaRepository<RegPrimeManualData, Long>, RegPrimeManualDataCustomRepository {
    @Query(value = "SELECT * FROM regprime_manual_data r ORDER BY r.id LIMIT ?1 OFFSET ?2", nativeQuery = true)
    List<RegPrimeManualData> findAllRegPrimeData(int limit, int offset);

    @Modifying
    @Query(value = "DELETE FROM regprime_manual_data", nativeQuery = true)
    void deleteRegPrimeData();

    @Query(value = "SELECT DISTINCT NEW com.bayer.cp.agronomicprescription.repositories.dto.CropDtoFromRegPrime( r.crpCode, r.crpName) FROM RegPrimeManualData r")
    Optional<Set<CropDtoFromRegPrime>> getDisinctCropCodes();

    @Query(value = "SELECT DISTINCT NEW com.bayer.cp.agronomicprescription.repositories.dto.TargetDtoFromRegPrime( r.trgtCode, r.trgtName) FROM RegPrimeManualData r")
    Optional<Set<TargetDtoFromRegPrime>> getDisinctTargetCodes();
}

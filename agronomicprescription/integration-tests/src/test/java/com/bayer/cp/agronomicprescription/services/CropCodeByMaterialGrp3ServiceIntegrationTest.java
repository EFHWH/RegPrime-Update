package com.bayer.cp.agronomicprescription.services;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

import com.bayer.cp.agronomicprescription.Application;
import com.bayer.cp.agronomicprescription.repositories.CropCodeByMaterialGrp3Repository;
import com.bayer.cp.agronomicprescription.repositories.entities.CropCodeByMaterialGrp3;
import com.bayer.cp.agronomicprescription.repositories.entities.RegPrimeData;

import static org.hamcrest.Matchers.*;

import org.hamcrest.MatcherAssert;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;


@ExtendWith(SpringExtension.class)
@SpringBootTest(classes = Application.class, webEnvironment = WebEnvironment.DEFINED_PORT)
@ActiveProfiles("local")

public class CropCodeByMaterialGrp3ServiceIntegrationTest {
 
     
    
    @Autowired
    private CropCodeByMaterialGrp3Service cropCodeByMaterialGrp3Service;

    @Autowired
    private CropCodeByMaterialGrp3Repository cropCodeByMaterialGrp3Repository; 
    
       public void saveTargetCodeDataFromRegPrime(){
        RegPrimeData regPrimeDataOne = createRegPrimeData(1L,"03187229","332220018","YNKKX","Non-crop land","MUSXMU","Mus musculus (L.)","","3.3222.0018",LocalDate.now());
        RegPrimeData regPrimeDataTwo = createRegPrimeData(2L,"03187229","332220018","NKKX","crop land","USXMU","Mus musculus (L.)","","3.3222.0018",LocalDate.now());        
        Set<String> crpCodes = new HashSet<String>();
        crpCodes.add(regPrimeDataOne.getCrpCode());
        crpCodes.add(regPrimeDataTwo.getCrpCode());
        
        cropCodeByMaterialGrp3Service.saveCropCodeDataFromRegPrime(crpCodes);

        CropCodeByMaterialGrp3 cropCodeByMaterialGrp3Saved = cropCodeByMaterialGrp3Repository.findById(regPrimeDataOne.getId()).orElse(null);
        
        MatcherAssert.assertThat(cropCodeByMaterialGrp3Saved, is(notNullValue()));
        MatcherAssert.assertThat(cropCodeByMaterialGrp3Saved.getId(), is(1L));
        MatcherAssert.assertThat(cropCodeByMaterialGrp3Saved.getCrpCode(), is("YNKKX"));
    }
 
    public RegPrimeData createRegPrimeData(Long id,String regUvp,String regNum,String crpCode,String crpName,String trgtCode,String trgtName,String thirdParty,String regnumOrg,LocalDate erDat) {
        return RegPrimeData.builder().id(id).regUvp(regUvp).regNum(regNum).crpCode(crpCode).crpName(crpName).trgtCode(trgtCode).trgtName(trgtName).thirdParty(thirdParty).regnumOrg(regnumOrg).erDat(erDat).build();
    }
}
    

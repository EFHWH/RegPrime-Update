package com.bayer.cp.agronomicprescription.services;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.bayer.cp.agronomicprescription.Application;
import com.bayer.cp.agronomicprescription.controllers.odata.model.MaterialGrp4CodeToDesc;
import com.bayer.cp.agronomicprescription.repositories.TargetCodeByMaterialGrp4Repository;
import com.bayer.cp.agronomicprescription.repositories.entities.RegPrimeData;
import com.bayer.cp.agronomicprescription.repositories.entities.TargetCodeByMaterialGrp4;
import static org.hamcrest.Matchers.*;

import org.hamcrest.MatcherAssert;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;

@ExtendWith(SpringExtension.class)
@SpringBootTest(classes = Application.class, webEnvironment = WebEnvironment.DEFINED_PORT)
@ActiveProfiles("local")
@Disabled("Thes method saveTargetCodeDataFromRegPrime not used")
public class TargetCodeByMaterialGrp4ServiceIntegrationTest {

    @Autowired
    private  TargetCodeByMaterialGrp4Service targetCodeByMaterialGrp4Service;
    @Autowired
    private  TargetCodeByMaterialGrp4Repository targetCodeByMaterialGrp4Repository;
    
        
    public void saveTargetCodeDataFromRegPrime(){
        RegPrimeData regPrimeDataOne = createRegPrimeData(1L,"03187229","332220018","YNKKX","Non-crop land","MUSXMU","Mus musculus (L.)","","3.3222.0018",LocalDate.now());
        RegPrimeData regPrimeDataTwo = createRegPrimeData(2L,"03187229","332220018","NKKX","crop land","USXMU","Mus musculus (L.)","","3.3222.0018",LocalDate.now());        
        Set<String> trgtCodes = new HashSet<String>();
        trgtCodes.add(regPrimeDataOne.getTrgtCode());
        trgtCodes.add(regPrimeDataTwo.getTrgtCode());

        List<MaterialGrp4CodeToDesc> mvgr4s4Data = new ArrayList<>();
        mvgr4s4Data.add(MaterialGrp4CodeToDesc.builder().mvGr4("MUSXMU").desc4En("RFC").build());


        targetCodeByMaterialGrp4Service.saveTargetCodeDataFromRegPrime(trgtCodes, mvgr4s4Data);

        TargetCodeByMaterialGrp4 targetCodeByMaterialGrp4Saved = targetCodeByMaterialGrp4Repository.findById(regPrimeDataOne.getId()).orElse(null);
        
        MatcherAssert.assertThat(targetCodeByMaterialGrp4Saved, is(notNullValue()));
        MatcherAssert.assertThat(targetCodeByMaterialGrp4Saved.getId(), is(1L));
        MatcherAssert.assertThat(targetCodeByMaterialGrp4Saved.getTrgtCode(), is("MUSXMU"));
    }

        
    public RegPrimeData createRegPrimeData(Long id,String regUvp,String regNum,String crpCode,String crpName,String trgtCode,String trgtName,String thirdParty,String regnumOrg,LocalDate erDat) {
        return RegPrimeData.builder().id(id).regUvp(regUvp).regNum(regNum).crpCode(crpCode).crpName(crpName).trgtCode(trgtCode).trgtName(trgtName).thirdParty(thirdParty).regnumOrg(regnumOrg).erDat(erDat).build();
    }
}

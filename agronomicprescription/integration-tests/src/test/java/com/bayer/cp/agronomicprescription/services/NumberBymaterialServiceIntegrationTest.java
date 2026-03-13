package com.bayer.cp.agronomicprescription.services;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import com.bayer.cp.agronomicprescription.Application;
import com.bayer.cp.agronomicprescription.repositories.NumberByMaterialRepository;
import com.bayer.cp.agronomicprescription.repositories.entities.NumberByMaterial;
import com.bayer.cp.agronomicprescription.repositories.entities.RegPrimeData;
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
@Disabled("Thes method saveNumberByMaterialDataFromRegPrime not used")
public class NumberBymaterialServiceIntegrationTest {
    
        
    @Autowired
    private NumberByMaterialService numberByMaterialService;

    @Autowired
    private NumberByMaterialRepository numberByMaterialRepository;


     public void saveTargetCodeDataFromRegPrime(){
        RegPrimeData regPrimeData = createRegPrimeData(1L,"03187229","332220018","YNKKX","Non-crop land","MUSXMU","Mus musculus (L.)","","3.3222.0018",LocalDate.now());
        List<RegPrimeData> regPrimeDataList = Arrays.asList(regPrimeData);  
        NumberByMaterial numberByMaterial= createNumberByMaterial(1L, "00786411","00404","000000000062085582","MONCEREN IMP (BASF) SC250 1X1000L IBC BR",LocalDate.now(),LocalDate.now(),LocalDate.now());
        List<NumberByMaterial> numberByMaterialList = Arrays.asList(numberByMaterial);        

       // numberByMaterialService.saveNumberByMaterialDataFromRegPrime(regPrimeDataList,numberByMaterialList);
        NumberByMaterial numberByMaterialSaved = numberByMaterialRepository.findById(regPrimeData.getId()).orElse(null);
        
        MatcherAssert.assertThat(numberByMaterialSaved, is(notNullValue()));
        MatcherAssert.assertThat(numberByMaterialSaved.getId(), is(1L));
        MatcherAssert.assertThat(numberByMaterialSaved.getRegUvp(), is("03187229"));
    }

        
    public RegPrimeData createRegPrimeData(Long id,String regUvp,String regNum,String crpCode,String crpName,String trgtCode,String trgtName,String thirdParty,String regnumOrg,LocalDate erDat) {
        return RegPrimeData.builder().id(id).regUvp(regUvp).regNum(regNum).crpCode(crpCode).crpName(crpName).trgtCode(trgtCode).trgtName(trgtName).thirdParty(thirdParty).regnumOrg(regnumOrg).erDat(erDat).build();
    }

    public NumberByMaterial createNumberByMaterial(Long id,String regUvp,String regNum,String matNr,String makTx,LocalDate erDat,LocalDate validFrom,LocalDate validTo)
    {
        return NumberByMaterial.builder().id(id).regUvp(regUvp).regNum(regNum).matNr(matNr).makTx(makTx).erDat(erDat).validFrom(validFrom).validTo(validTo).
        build();
    }
}

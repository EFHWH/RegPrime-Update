package com.bayer.cp.agronomicprescription.services;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import com.bayer.cp.agronomicprescription.Application;
import com.bayer.cp.agronomicprescription.repositories.RegPrimeDataRepository;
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

public class RegprimeDataServiceIntegrationTest {
   
   
    @Autowired
    private RegprimeDataService regPrimeDataService;

    @Autowired
    private RegPrimeDataRepository regPrimeDataRepository;

   
    public void saveRegPrimeDataTest(){
        RegPrimeData regPrimeData = createRegPrimeData(1L,"03187229","332220018","YNKKX","Non-crop land","MUSXMU","Mus musculus (L.)","","3.3222.0018",LocalDate.now());
        List<RegPrimeData> regPrimeDataList = Arrays.asList(regPrimeData);    
        regPrimeDataService.saveRegprimeData(regPrimeDataList);

        RegPrimeData regPrimeDataSaved = regPrimeDataRepository.findById(regPrimeData.getId()).orElse(null);
        
        MatcherAssert.assertThat(regPrimeDataSaved, is(notNullValue()));
        MatcherAssert.assertThat(regPrimeDataSaved.getId(), is(1L));
        MatcherAssert.assertThat(regPrimeDataSaved.getRegUvp(), is("03187229"));
    }
    
    
    public RegPrimeData createRegPrimeData(Long id,String regUvp,String regNum,String crpCode,String crpName,String trgtCode,String trgtName,String thirdParty,String regnumOrg,LocalDate erDat) {
        return RegPrimeData.builder().id(id).regUvp(regUvp).regNum(regNum).crpCode(crpCode).crpName(crpName).trgtCode(trgtCode).trgtName(trgtName).thirdParty(thirdParty).regnumOrg(regnumOrg).erDat(erDat).build();
    }
}

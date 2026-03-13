package com.bayer.cp.agronomicprescription.services;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.bayer.cp.agronomicprescription.repositories.NumberByMaterialRepository;
import com.bayer.cp.agronomicprescription.repositories.entities.NumberByMaterial;
import com.bayer.cp.agronomicprescription.repositories.entities.RegPrimeData;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.ActiveProfiles;

@ExtendWith(MockitoExtension.class)
@ActiveProfiles("local")
public class NumberByMaterialServiceTest {
    
    @Mock
    private NumberByMaterialRepository numberByMaterialRepository;
    
    @InjectMocks    
    NumberByMaterialService numberByMaterialService;  
    

    @Test
    public void saveNumberByMaterialDataFromRegPrime(){
        
        List<NumberByMaterial> numberByMaterialList = createNumberByMaterialList();
        List<RegPrimeData> regPrimeDataList = createRegprimeDataList();
    
       when(numberByMaterialRepository.saveAll(any())).thenReturn(numberByMaterialList);                    
       numberByMaterialService.saveNumberByMaterialData(numberByMaterialList);
       verify(numberByMaterialRepository,times(1)).saveAll(any());

    }

    private List<NumberByMaterial> createNumberByMaterialList() {
        List<NumberByMaterial> list = new ArrayList<>();
        list.add(createNumberByMaterial(1L,"00786411","00404","000000000062085582","MONCEREN IMP (BASF) SC250 1X1000L IBC BR",LocalDate.now(),LocalDate.now(),LocalDate.now()));
        list.add(createNumberByMaterial(2L,"00786411","00404","000000000062085582","MONCEREN IMP (BASF) SC250 1X1000L IBC BR",LocalDate.now(),LocalDate.now(),LocalDate.now()));
        list.add(createNumberByMaterial(3L,"00786411","00404","000000000062085582","MONCEREN IMP (BASF) SC250 1X1000L IBC BR",LocalDate.now(),LocalDate.now(),LocalDate.now()));
        list.add(createNumberByMaterial(4L,"00786411","00404","000000000062085582","MONCEREN IMP (BASF) SC250 1X1000L IBC BR",LocalDate.now(),LocalDate.now(),LocalDate.now()));        
        return list;
    }
       

    public NumberByMaterial createNumberByMaterial(Long id,String regUvp,String regNum,String matNr,String makTx,LocalDate erDat,LocalDate validFrom,LocalDate validTo)
    {
        return NumberByMaterial.builder().id(id).regUvp(regUvp).regNum(regNum).matNr(matNr).makTx(makTx).erDat(erDat).validFrom(validFrom).validTo(validTo).
        build();
    }

    private List<RegPrimeData> createRegprimeDataList() {
        List<RegPrimeData> list = new ArrayList<>();
        list.add(createRegPrimeData(1L,"03187229","332220018","YNKKX","Non-crop land","MUSXMU","Mus musculus (L.)","","3.3222.0018",LocalDate.now()));
        list.add(createRegPrimeData(2L,"03187229","332220018","YNKKX","Non-crop land","MUSXMU","Mus musculus (L.)","","3.3222.0018",LocalDate.now()));
        list.add(createRegPrimeData(3L,"03187229","332220018","YNKKX","Non-crop land","MUSXMU","Mus musculus (L.)","","3.3222.0018",LocalDate.now()));
        list.add(createRegPrimeData(4L,"03187229","332220018","YNKKX","Non-crop land","MUSXMU","Mus musculus (L.)","","3.3222.0018",LocalDate.now()));
        return list;
    }    

    public RegPrimeData createRegPrimeData(Long id,String regUvp,String regNum,String crpCode,String crpName,String trgtCode,String trgtName,String thirdParty,String regnumOrg,LocalDate erDat) {
        return RegPrimeData.builder().id(id).regUvp(regUvp).regNum(regNum).crpCode(crpCode).crpName(crpName).trgtCode(trgtCode).trgtName(trgtName).thirdParty(thirdParty).regnumOrg(regnumOrg).erDat(erDat).build();
    }
          
}

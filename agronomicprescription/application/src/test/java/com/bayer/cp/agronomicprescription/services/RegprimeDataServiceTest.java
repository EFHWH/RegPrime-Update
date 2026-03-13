package com.bayer.cp.agronomicprescription.services;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.bayer.cp.agronomicprescription.external.s4.AgronomicPrescriptionAdapter;
import com.bayer.cp.agronomicprescription.repositories.MaterialCodeByMaterialGrp3Grp4Repository;
import com.bayer.cp.agronomicprescription.repositories.NumberByMaterialRepository;
import com.bayer.cp.agronomicprescription.repositories.RegPrimeDataRepository;
import com.bayer.cp.agronomicprescription.repositories.entities.RegPrimeData;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.ActiveProfiles;

@ExtendWith(MockitoExtension.class)
@ActiveProfiles("local")
public class RegprimeDataServiceTest {
    
    @Mock
    private RegPrimeDataRepository regPrimeDataRepository;

    @Mock
    private MaterialCodeByMaterialGrp3Grp4Repository materialCodeByMaterialGrp3Grp4Repository;

    @Mock
    private AgronomicPrescriptionAdapter s4HanaService;
    
    @Mock
    private NumberByMaterialRepository numberByMaterialRepository;

    @Mock
    private CropCodeByMaterialGrp3Service cropCodeByMaterialGrp3Service;

    @Mock
    private TargetCodeByMaterialGrp4Service targetCodeByMaterialGrp4Service;

    @Mock
    private RegprimeManualDataService regprimeManualDataService;

    @Mock
    private NumberByMaterialService numberByMaterialService;

    @Mock
    private MaterialCodeByMaterialGrp3Grp4Service materialCodeByMaterialGrp3Grp4Service;

    @Mock
    private MaterialCodeByMaterialGrp3Grp4StagingService materialCodeByMaterialGrp3Grp4StagingService;
    
   @InjectMocks
   RegprimeDataService regprimeDataService;

    private List<RegPrimeData> createRegprimeDataList() {
        List<RegPrimeData> list = new ArrayList<>();
        list.add(createRegPrimeData(1L,"03187229","332220018","YNKKX","Non-crop land","MUSXMU","Mus musculus (L.)","","3.3222.0018",LocalDate.now()));
        list.add(createRegPrimeData(2L,"03187229","332220018","YNKKX","Non-crop land","MUSXMU","Mus musculus (L.)","","3.3222.0018",LocalDate.now()));
        list.add(createRegPrimeData(3L,"03187229","332220018","YNKKX","Non-crop land","MUSXMU","Mus musculus (L.)","","3.3222.0018",LocalDate.now()));
        list.add(createRegPrimeData(4L,"03187229","332220018","YNKKX","Non-crop land","MUSXMU","Mus musculus (L.)","","3.3222.0018",LocalDate.now()));
        return list;
    }

    @Test
    public void saveRegprimeData(){
        List<RegPrimeData> regPrimeDataList = createRegprimeDataList();
      when(regPrimeDataRepository.saveAll(regPrimeDataList)).thenReturn(regPrimeDataList);
      when(regprimeManualDataService.findAll()).thenReturn(new ArrayList<>());

      regprimeDataService.saveRegprimeData(regPrimeDataList);
      verify(regPrimeDataRepository,times(2)).saveAll(regPrimeDataList);
    } 

    public RegPrimeData createRegPrimeData(Long id,String regUvp,String regNum,String crpCode,String crpName,String trgtCode,String trgtName,String thirdParty,String regnumOrg,LocalDate erDat) {
        return RegPrimeData.builder().id(id).regUvp(regUvp).regNum(regNum).crpCode(crpCode).crpName(crpName).trgtCode(trgtCode).trgtName(trgtName).thirdParty(thirdParty).regnumOrg(regnumOrg).erDat(erDat).build();
    }
        
}

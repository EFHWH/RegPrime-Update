package com.bayer.cp.agronomicprescription.services;


import java.time.LocalDate;
import com.bayer.cp.agronomicprescription.Application;
import com.bayer.cp.agronomicprescription.repositories.MaterialCodeByMaterialGrp3Grp4Repository;
import com.bayer.cp.agronomicprescription.repositories.entities.MaterialCodeByMaterialGrp3Grp4;
import static org.hamcrest.Matchers.*;

import org.hamcrest.MatcherAssert;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;

@ExtendWith(SpringExtension.class)
@SpringBootTest(classes = Application.class, webEnvironment = WebEnvironment.DEFINED_PORT)
@ActiveProfiles("local")
@Disabled
public class MaterialCodeByMaterialGrp3Grp4ServiceIntegrationTest {

        
    @Autowired
    private MaterialCodeByMaterialGrp3Grp4Repository materialCodeByMaterialGrp3Grp4Repository; 
    
               
    @Test
    public void saveMaterialCodeByMaterialGrp3Grp4Manual(){
        MaterialCodeByMaterialGrp3Grp4 materialCodeByMaterialGrp3Grp4=createMaterialCodeByMaterialGrp3Grp4(1L,"000000000000878417","BAYTAN FS150 1X20L DRM BR","M1C","Algodão","QIC","Mancha-Aureolada|Thanatephorus Cucumeris",LocalDate.now(),"MYLJQ",LocalDate.now(),"",LocalDate.now(),LocalDate.now());
        String MANUAL = "X";
        String username= "TEST";
        materialCodeByMaterialGrp3Grp4.setErDat(LocalDate.now());
        materialCodeByMaterialGrp3Grp4.setErNam(username);
        materialCodeByMaterialGrp3Grp4.setManual(MANUAL);
        materialCodeByMaterialGrp3Grp4Repository.save(materialCodeByMaterialGrp3Grp4);
        MaterialCodeByMaterialGrp3Grp4 materialCodeByMaterialGrp3Grp4Saved = materialCodeByMaterialGrp3Grp4Repository.findById(materialCodeByMaterialGrp3Grp4.getId()).orElse(null);
        
        MatcherAssert.assertThat(materialCodeByMaterialGrp3Grp4Saved, is(notNullValue()));
        MatcherAssert.assertThat(materialCodeByMaterialGrp3Grp4Saved.getId(), is(1L));
        MatcherAssert.assertThat(materialCodeByMaterialGrp3Grp4Saved.getMatNr(), is("000000000000878417"));    
        
    }

      public MaterialCodeByMaterialGrp3Grp4 createMaterialCodeByMaterialGrp3Grp4(Long id,String matNr,String makTx,String mvGr3,String desc3,String mvGr4,String desc4,LocalDate erDat,String erNam,LocalDate upDat,String updName,LocalDate validFrom,LocalDate validTo)
    {
        return MaterialCodeByMaterialGrp3Grp4.builder().id(id).matNr(matNr).makTx(makTx).mvGr3(mvGr3).desc3(desc3).mvGr4(mvGr4).desc4(desc4).erDat(erDat).erNam(erNam).upDat(upDat).updName(updName).validFrom(validFrom).validTo(validTo).
        build();
    }

}

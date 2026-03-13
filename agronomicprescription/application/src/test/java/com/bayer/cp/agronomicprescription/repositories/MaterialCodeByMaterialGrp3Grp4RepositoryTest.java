package com.bayer.cp.agronomicprescription.repositories;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;

import com.bayer.cp.agronomicprescription.repositories.entities.MaterialCodeByMaterialGrp3Grp4;
import com.bayer.cp.agronomicprescription.repositories.entities.MaterialCodeByMaterialGrp3Grp4Staging;
import com.bayer.cp.agronomicprescription.repositories.projections.IMaterialCodeByMaterialGrp3Grp4Projection;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

@RunWith(SpringRunner.class)
@DataJpaTest
@ActiveProfiles("local")

public class MaterialCodeByMaterialGrp3Grp4RepositoryTest {
    
    @Autowired
    private MaterialCodeByMaterialGrp3Grp4Repository materialCodeByMaterialGrp3Grp4Repository;

    @Autowired
    private MaterialCodeByMaterialGrp3Grp4StagingRepository materialCodeByMaterialGrp3Grp4StagingRepository;    

    @Autowired
    private TestEntityManager testEntityManager;
    
    @Test
    public void initTest() {
      Assertions.assertThat(materialCodeByMaterialGrp3Grp4Repository).isNotNull();
    }

    @BeforeEach    
    public void loadData() {
        materialCodeByMaterialGrp3Grp4Repository.deleteAllInBatch();
        materialCodeByMaterialGrp3Grp4StagingRepository.deleteAllInBatch();
        List<MaterialCodeByMaterialGrp3Grp4> materialCodeByMaterialGrp3Grp4List = generateMaterialCodeByMaterialGrp3Grp4Data();
        List<MaterialCodeByMaterialGrp3Grp4Staging> materialCodeByMaterialGrp3Grp4StagingList = generateMaterialCodeByMaterialGrp3Grp4StagingData();
        materialCodeByMaterialGrp3Grp4Repository.saveAll(materialCodeByMaterialGrp3Grp4List);
        materialCodeByMaterialGrp3Grp4StagingRepository.saveAll(materialCodeByMaterialGrp3Grp4StagingList);
        testEntityManager.flush();
        testEntityManager.clear();                             
    }        
   
    

    @Disabled
    public void find_no_materialCodeByMaterialGrp3Grp4_if_repository_is_empty() {
      Iterable<MaterialCodeByMaterialGrp3Grp4> materialCodeByMaterialGrp3Grp4List = materialCodeByMaterialGrp3Grp4Repository.findAll();
      Assertions.assertThat(materialCodeByMaterialGrp3Grp4List).isEmpty();
    }
    
    @Test
    public void findAllDeletedEntriesMaterialCodeByMaterialGrp3Grp4Test() {
       
        List<IMaterialCodeByMaterialGrp3Grp4Projection> result = materialCodeByMaterialGrp3Grp4Repository.findAllDeletedEntriesMaterialCodeByMaterialGrp3Grp4();

        assertEquals(result.size(), 1);
        assertEquals(result.get(0).getMakTx(), "ALSYSTIN WP25 8X1KG BOX BR");        
    }
    
  //@Test
  public void update_materialCodeByMaterialGrp3Grp4() {
  /* MaterialCodeByMaterialGrp3Grp4 materialCodeByMaterialGrp3Grp4_1 = materialCodeByMaterialGrp3Grp4Repository.save(createMaterialCodeByMaterialGrp3Grp4(1L,"000000000000878417","BAYTAN FS150 1X20L DRM BR","M1C","Algodão","QIC","Mancha-Aureolada|Thanatephorus Cucumeris",LocalDate.now(),"MYLJQ",LocalDate.now(),"",LocalDate.now(),LocalDate.now()));
    testEntityManager.persist(materialCodeByMaterialGrp3Grp4_1);
     MaterialCodeByMaterialGrp3Grp4 materialCodeByMaterialGrp3Grp4_2 = materialCodeByMaterialGrp3Grp4Repository.save(createMaterialCodeByMaterialGrp3Grp4(51L,"000000000000878418","BAYTAN FS150 1X20L DRM BR","M1C","Algodão","QIC","Mancha-Aureolada|Thanatephorus Cucumeris",LocalDate.now(),"MYLJQ",LocalDate.now(),"",LocalDate.now(),LocalDate.now()));
    testEntityManager.persist(materialCodeByMaterialGrp3Grp4_2);
    MaterialCodeByMaterialGrp3Grp4 materialCodeByMaterialGrp3Grp4_3 = materialCodeByMaterialGrp3Grp4Repository.save(createMaterialCodeByMaterialGrp3Grp4(52L,"000000000000878419","BAYTAN FS150 1X20L DRM BR","M1C","Algodão","QIC","Mancha-Aureolada|Thanatephorus Cucumeris",LocalDate.now(),"MYLJQ",LocalDate.now(),"",LocalDate.now(),LocalDate.now()));
    testEntityManager.persist(materialCodeByMaterialGrp3Grp4_3); 
    //materialCodeByMaterialGrp3Grp4Repository.updateMaterialCodeByMaterialGrp3Grp4("000000000000878420","BAYTAN FS150 1X20L DRM BR","M1C","Algodão","QIC","Mancha-Aureolada|Thanatephorus Cucumeris",LocalDate.now(),"MYLJQ",LocalDate.now(),LocalDate.now(),1L);

    MaterialCodeByMaterialGrp3Grp4 checkMaterialCodeByMaterialGrp3Grp4 = materialCodeByMaterialGrp3Grp4Repository.findById(1L).get();
    
    assertThat(checkMaterialCodeByMaterialGrp3Grp4.getMatNr()).isEqualTo(materialCodeByMaterialGrp3Grp4_1.getMatNr());
    assertThat(checkMaterialCodeByMaterialGrp3Grp4.getMvGr3()).isEqualTo(materialCodeByMaterialGrp3Grp4_1.getMvGr3());  */
  }

  public List<MaterialCodeByMaterialGrp3Grp4> generateMaterialCodeByMaterialGrp3Grp4Data() {

    MaterialCodeByMaterialGrp3Grp4 materialCodeByMaterialGrp3Grp4_1 = createMaterialCodeByMaterialGrp3Grp4("000000000000878419", "BAYTAN FS150 1X20L DRM BR", "M1C", "Algodão", "QIC", "Mancha-Aureolada|Thanatephorus Cucumeris", LocalDate.now(), "MYLJQ", LocalDate.now(), "", LocalDate.now(), LocalDate.now());
    MaterialCodeByMaterialGrp3Grp4 materialCodeByMaterialGrp3Grp4_2 = createMaterialCodeByMaterialGrp3Grp4("000000000000878530", "SENCOR SC480 4X5L BOT BR", "M1I", "Café (Conilon)", "M6G","Apaga-Fogo|Alternanthera Tenella", LocalDate.now(), "MYLJQ", LocalDate.now(), "", LocalDate.now(), LocalDate.now());
    MaterialCodeByMaterialGrp3Grp4 materialCodeByMaterialGrp3Grp4_3 = createMaterialCodeByMaterialGrp3Grp4("000000000002382532", "ALSYSTIN WP25 8X1KG BOX BR", "M1C", "Algodão", "MUO", "Curuquerê|Alabama Argillacea", LocalDate.now(), "MYLJQ", LocalDate.now(), "", LocalDate.now(), LocalDate.now());        
         
    List<MaterialCodeByMaterialGrp3Grp4> materialCodeByMaterialGrp3Grp4List = new ArrayList<>();
    materialCodeByMaterialGrp3Grp4List.add(materialCodeByMaterialGrp3Grp4_1);
    materialCodeByMaterialGrp3Grp4List.add(materialCodeByMaterialGrp3Grp4_2);
    materialCodeByMaterialGrp3Grp4List.add(materialCodeByMaterialGrp3Grp4_3);

    return materialCodeByMaterialGrp3Grp4List;

  }

  public List<MaterialCodeByMaterialGrp3Grp4Staging> generateMaterialCodeByMaterialGrp3Grp4StagingData() {

    MaterialCodeByMaterialGrp3Grp4Staging materialCodeByMaterialGrp3Grp4Staging_1 = createMaterialCodeByMaterialGrp3Grp4Staging("000000000000878419", "BAYTAN FS150 1X20L DRM BR", "M1C", "Algodão", "QIC", "Mancha-Aureolada|Thanatephorus Cucumeris",LocalDate.now(),LocalDate.now()); // same as MaterialCodeByMaterialGrp3Grp4 
    MaterialCodeByMaterialGrp3Grp4Staging materialCodeByMaterialGrp3Grp4Staging_2 = createMaterialCodeByMaterialGrp3Grp4Staging("000000000000878530", "SENCOR SC480 4X5L BOT BR", "M1I", "Café (Conilon)", "M6G", "Apaga-Fogo|Alternanthera Tenella", LocalDate.now(),LocalDate.now()); // same as MaterialCodeByMaterialGrp3Grp4   
    MaterialCodeByMaterialGrp3Grp4Staging materialCodeByMaterialGrp3Grp4Staging_3 = createMaterialCodeByMaterialGrp3Grp4Staging("000000000002873005", "FOLICUR EC200 4X5L BOT BR", "M1B", "Álamo", "Q2A", "Ferrugem-Do-Álamo|Melampsora Medusae", LocalDate.now(),LocalDate.now()); // different as MaterialCodeByMaterialGrp3Grp4

    List<MaterialCodeByMaterialGrp3Grp4Staging> materialCodeByMaterialGrp3Grp4StagingList = new ArrayList<>();
    materialCodeByMaterialGrp3Grp4StagingList.add(materialCodeByMaterialGrp3Grp4Staging_1);
    materialCodeByMaterialGrp3Grp4StagingList.add(materialCodeByMaterialGrp3Grp4Staging_2);
    materialCodeByMaterialGrp3Grp4StagingList.add(materialCodeByMaterialGrp3Grp4Staging_3);
    
    return materialCodeByMaterialGrp3Grp4StagingList;
}



  public MaterialCodeByMaterialGrp3Grp4 createMaterialCodeByMaterialGrp3Grp4(String matNr,String makTx,String mvGr3,String desc3,String mvGr4,String desc4,LocalDate erDat,String erNam,LocalDate upDat,String updName,LocalDate validFrom,LocalDate validTo)
    {
        return MaterialCodeByMaterialGrp3Grp4.builder().matNr(matNr).makTx(makTx).mvGr3(mvGr3).desc3(desc3).mvGr4(mvGr4).desc4(desc4).erDat(erDat).erNam(erNam).upDat(upDat).updName(updName).validFrom(validFrom).validTo(validTo).build();
    }
        
    public MaterialCodeByMaterialGrp3Grp4Staging createMaterialCodeByMaterialGrp3Grp4Staging(String matNr,String makTx,String mvGr3,String desc3,String mvGr4,String desc4, LocalDate validFrom, LocalDate validTo) {
        return MaterialCodeByMaterialGrp3Grp4Staging.builder().matNr(matNr).makTx(makTx).mvGr3(mvGr3).desc3(desc3).mvGr4(mvGr4).desc4(desc4).validFrom(validFrom).validTo(validTo).build();
    }
   
}

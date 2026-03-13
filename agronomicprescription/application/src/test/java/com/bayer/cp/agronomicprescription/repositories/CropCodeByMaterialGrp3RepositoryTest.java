package com.bayer.cp.agronomicprescription.repositories;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

import java.time.LocalDate;
import static org.assertj.core.api.Assertions.assertThat;

import com.bayer.cp.agronomicprescription.repositories.entities.CropCodeByMaterialGrp3;

import org.junit.jupiter.api.BeforeEach;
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

public class CropCodeByMaterialGrp3RepositoryTest {

  @Autowired
  private CropCodeByMaterialGrp3Repository cropCodeByMaterialGrp3Repository;

  @Autowired
  private TestEntityManager testEntityManager;

  @BeforeEach
  public void setData() {
    cropCodeByMaterialGrp3Repository.deleteAllInBatch();
  }

  @Test
  public void initTest() {
    assertThat(cropCodeByMaterialGrp3Repository, is(notNullValue()));
  }

  @Test
  public void find_no_cropCodeByMaterialGrp3_if_repository_is_empty() {
    Iterable<CropCodeByMaterialGrp3> cropCodeByMaterialGrp3List = cropCodeByMaterialGrp3Repository.findAll();
    assertThat(cropCodeByMaterialGrp3List).isEmpty();
  }
 
  @Test
  public void store_cropCodeByMaterialGrp3() {
    CropCodeByMaterialGrp3 cropCodeByMaterialGrp3 = cropCodeByMaterialGrp3Repository
        .save(createCropCodeByMaterialGrp3(1L, "1GOSG", "M1C", "Algodão", LocalDate.now(), "GBNWE", LocalDate.now(), "",
            LocalDate.now(), LocalDate.now()));
    assertThat(cropCodeByMaterialGrp3).hasFieldOrPropertyWithValue("crpCode", "1GOSG");
    assertThat(cropCodeByMaterialGrp3).hasFieldOrPropertyWithValue("mvGr3", "M1C");
    assertThat(cropCodeByMaterialGrp3).hasFieldOrPropertyWithValue("desc3", "Algodão");
  }

  @Test
  public void find_CropCodeByMaterialGrp3ByCrpcodeAndMvgr1() {
    CropCodeByMaterialGrp3 cropCodeByMaterialGrp3_1 = cropCodeByMaterialGrp3Repository
        .save(createCropCodeByMaterialGrp3(1L, "1GOSG", "M1C", "Algodão", LocalDate.now(), "GBNWE", LocalDate.now(), "",
            LocalDate.now(), LocalDate.now()));
    testEntityManager.persist(cropCodeByMaterialGrp3_1);
    CropCodeByMaterialGrp3 cropCodeByMaterialGrp3_2 = cropCodeByMaterialGrp3Repository
        .save(createCropCodeByMaterialGrp3(2L, "1GOST", "MKC", "AlgodãK", LocalDate.now(), "GBNWE", LocalDate.now(), "",
            LocalDate.now(), LocalDate.now()));
    testEntityManager.persist(cropCodeByMaterialGrp3_2);
    CropCodeByMaterialGrp3 cropCodeByMaterialGrp3_3 = cropCodeByMaterialGrp3Repository
        .save(createCropCodeByMaterialGrp3(3L, "1GOSK", "M1T", "AlgodãL", LocalDate.now(), "GBNWE", LocalDate.now(), "",
            LocalDate.now(), LocalDate.now()));
    testEntityManager.persist(cropCodeByMaterialGrp3_3);
    CropCodeByMaterialGrp3 cropCodeByMaterialGrp3 = cropCodeByMaterialGrp3Repository
        .findCropCodeByCrpcodeAndMvgr3("1GOSK", "M1T").orElse(null);

    assertThat(cropCodeByMaterialGrp3.getCrpCode()).isEqualTo(cropCodeByMaterialGrp3_3.getCrpCode());
    assertThat(cropCodeByMaterialGrp3.getMvGr3()).isEqualTo(cropCodeByMaterialGrp3_3.getMvGr3());
  }

  @Test
  public void update_cropCodeByMaterialGrp3() {
    CropCodeByMaterialGrp3 cropCodeByMaterialGrp3_1 = cropCodeByMaterialGrp3Repository
        .save(createCropCodeByMaterialGrp3(1L, "1GOSG", "M1C", "Algodão", LocalDate.now(), "GBNWE", LocalDate.now(), "",
            LocalDate.now(), LocalDate.now()));
    testEntityManager.persist(cropCodeByMaterialGrp3_1);
    CropCodeByMaterialGrp3 cropCodeByMaterialGrp3_2 = cropCodeByMaterialGrp3Repository
        .save(createCropCodeByMaterialGrp3(2L, "1GOST", "MKC", "AlgodãK", LocalDate.now(), "GBNWE", LocalDate.now(), "",
            LocalDate.now(), LocalDate.now()));
    testEntityManager.persist(cropCodeByMaterialGrp3_2);
    CropCodeByMaterialGrp3 cropCodeByMaterialGrp3_3 = cropCodeByMaterialGrp3Repository
        .save(createCropCodeByMaterialGrp3(3L, "1GOSK", "M1T", "AlgodãL", LocalDate.now(), "GBNWE", LocalDate.now(), "",
            LocalDate.now(), LocalDate.now()));
    testEntityManager.persist(cropCodeByMaterialGrp3_3);
    cropCodeByMaterialGrp3Repository.updateCropCodeByMaterialGrp3("MNOPQ", "KIT", LocalDate.now(), "", LocalDate.now(),
        LocalDate.now(), 1L);

    CropCodeByMaterialGrp3 checkCropCodeByMaterialGrp3 = cropCodeByMaterialGrp3Repository
        .findById(cropCodeByMaterialGrp3_1.getId()).get();

    assertThat(checkCropCodeByMaterialGrp3.getCrpCode()).isEqualTo(cropCodeByMaterialGrp3_1.getCrpCode());
    assertThat(checkCropCodeByMaterialGrp3.getMvGr3()).isEqualTo(cropCodeByMaterialGrp3_1.getMvGr3());
  }

  /*
   * @Test
   * public void delete_CrpCodeByMaterialGrp3ById() {
   * CropCodeByMaterialGrp3 cropCodeByMaterialGrp3_1 =
   * cropCodeByMaterialGrp3Repository.save(createCropCodeByMaterialGrp3(1L,"1GOSG"
   * ,"M1C","Algodão",LocalDate.now(),"GBNWE",LocalDate.now(),"",LocalDate.now(),
   * LocalDate.now()));
   * testEntityManager.persist(cropCodeByMaterialGrp3_1);
   * CropCodeByMaterialGrp3 cropCodeByMaterialGrp3_2 =
   * cropCodeByMaterialGrp3Repository.save(createCropCodeByMaterialGrp3(2L,"1GOST"
   * ,"MKC","AlgodãK",LocalDate.now(),"GBNWE",LocalDate.now(),"",LocalDate.now(),
   * LocalDate.now()));
   * testEntityManager.persist(cropCodeByMaterialGrp3_2);
   * CropCodeByMaterialGrp3 cropCodeByMaterialGrp3_3 =
   * cropCodeByMaterialGrp3Repository.save(createCropCodeByMaterialGrp3(3L,"1GOSK"
   * ,"M1T","AlgodãL",LocalDate.now(),"GBNWE",LocalDate.now(),"",LocalDate.now(),
   * LocalDate.now()));
   * testEntityManager.persist(cropCodeByMaterialGrp3_3);
   * cropCodeByMaterialGrp3Repository.deleteAll();
   * List<CropCodeByMaterialGrp3> output=
   * cropCodeByMaterialGrp3Repository.findAll();
   * assertThat(output).isEmpty();
   * }
   */

  public CropCodeByMaterialGrp3 createCropCodeByMaterialGrp3(Long id, String crpCode, String mvGr3, String desc3,
      LocalDate erdat, String ernam, LocalDate updat, String updname, LocalDate valid_from, LocalDate valid_to) {
    return CropCodeByMaterialGrp3.builder().crpCode(crpCode).mvGr3(mvGr3).desc3(desc3).erDat(erdat).erNam(ernam)
        .upDat(updat).updName(updname).validFrom(valid_from).validTo(valid_to).build();
  }
}

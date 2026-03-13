package com.bayer.cp.agronomicprescription.repositories;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

import javax.inject.Inject;
import com.bayer.cp.agronomicprescription.repositories.entities.TargetCodeByMaterialGrp4;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

@RunWith(SpringRunner.class)
@DataJpaTest
@ActiveProfiles("local")
public class TargetCodeByMaterialGrp4RepositoryTest {

  @Inject
  private TargetCodeByMaterialGrp4Repository targetCodeByMaterialGrp4Repository;

  @Inject
  private TestEntityManager testEntityManager;

  @BeforeEach
  public void setData() {
    targetCodeByMaterialGrp4Repository.deleteAllInBatch();
  }

  @Test
  public void initTest() {
    assertThat(targetCodeByMaterialGrp4Repository, is(notNullValue()));
  }

  @Disabled
  public void find_no_TargetCodeByMaterialGrp4_if_repository_is_notempty() {
    Iterable<TargetCodeByMaterialGrp4> targetCodeByMaterialGrp4 = targetCodeByMaterialGrp4Repository.findAll();
    assertThat(targetCodeByMaterialGrp4).isNotEmpty();
  }

  @Test
  public void find_TargetCodeByMaterialGrp4ByTrgtcodeAndMvGr4() {
    TargetCodeByMaterialGrp4 targetCodeByMaterialGrp4_1 = targetCodeByMaterialGrp4Repository
        .save(createTargetCodeByMaterialGrp4(1L, "1ACRTT", "QJO", "Mancha-De-Alternaria|Alternaria Spp.",
            LocalDate.now(), "GBNWE", LocalDate.now(), "", LocalDate.now(), LocalDate.now()));
    testEntityManager.persist(targetCodeByMaterialGrp4_1);
    TargetCodeByMaterialGrp4 targetCodeByMaterialGrp4_2 = targetCodeByMaterialGrp4Repository
        .save(createTargetCodeByMaterialGrp4(2L, "1ACRKK", "QJA", "Mancha-De-Alternaria|Alternaria Spp.",
            LocalDate.now(), "GBNWE", LocalDate.now(), "", LocalDate.now(), LocalDate.now()));
    testEntityManager.persist(targetCodeByMaterialGrp4_2);
    TargetCodeByMaterialGrp4 targetCodeByMaterialGrp4_3 = targetCodeByMaterialGrp4Repository
        .save(createTargetCodeByMaterialGrp4(3L, "1ACRRR", "QJL", "Mancha-De-Alternaria|Alternaria Spp.",
            LocalDate.now(), "GBNWE", LocalDate.now(), "", LocalDate.now(), LocalDate.now()));
    testEntityManager.persist(targetCodeByMaterialGrp4_3);
    TargetCodeByMaterialGrp4 targetCodeByMaterialGrp4 = targetCodeByMaterialGrp4Repository
        .findTargetCodeByTrgtcodeAndMvGr4("1ACRRR", "QJL").orElse(null);

    assertThat(targetCodeByMaterialGrp4.getTrgtCode()).isEqualTo(targetCodeByMaterialGrp4_3.getTrgtCode());
    assertThat(targetCodeByMaterialGrp4.getMvGr4()).isEqualTo(targetCodeByMaterialGrp4_3.getMvGr4());
  }

  public TargetCodeByMaterialGrp4 createTargetCodeByMaterialGrp4(Long id, String trgtCode, String mvGr4, String desc4,
      LocalDate erdat, String ernam, LocalDate updat, String updname, LocalDate valid_from, LocalDate valid_to) {
    return TargetCodeByMaterialGrp4.builder().id(id).trgtCode(trgtCode).mvGr4(mvGr4).desc4(desc4).erDat(erdat)
        .erNam(ernam).upDat(updat).updName(updname).validFrom(valid_from).validTo(valid_to).build();
  }

}

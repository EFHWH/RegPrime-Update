package com.bayer.cp.agronomicprescription.repositories;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import com.bayer.cp.agronomicprescription.repositories.entities.NumberByMaterial;

@RunWith(SpringRunner.class)
@DataJpaTest
@ActiveProfiles("local")

public class NumberByMaterialRepositoryTest {
    
    @Autowired    
    private NumberByMaterialRepository numberByMaterialRepository; 
    
     
    @Test
    public void initTest() {
        assertThat(numberByMaterialRepository, is(notNullValue()));
    }

    @Test
    public void find_no_numberByMaterial_if_repository_is_Notempty() {
      Iterable<NumberByMaterial> numberByMaterialList = numberByMaterialRepository.findAll();
      assertThat(numberByMaterialList).isNotEmpty();
    } 
}

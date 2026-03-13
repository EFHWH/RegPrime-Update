package com.bayer.cp.agronomicprescription.services;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.bayer.cp.agronomicprescription.controllers.odata.model.CropCodeResponseDto;
import com.bayer.cp.agronomicprescription.external.s4.AgronomicPrescriptionAdapter;
import com.bayer.cp.agronomicprescription.external.s4.AgronomicPrescriptionAdapterOdata;
import com.bayer.cp.agronomicprescription.repositories.CropCodeByMaterialGrp3Repository;
import com.bayer.cp.agronomicprescription.repositories.RegPrimeDataRepository;
import com.bayer.cp.agronomicprescription.repositories.RegPrimeManualDataRepository;
import com.bayer.cp.agronomicprescription.repositories.dto.CropDtoFromRegPrime;
import com.bayer.cp.agronomicprescription.repositories.entities.CropCodeByMaterialGrp3;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;

@ExtendWith(MockitoExtension.class)
@ActiveProfiles("local")
public class CropCodeByMaterialGrp3ServiceTest {

    @Mock
    private CropCodeByMaterialGrp3Repository cropCodeByMaterialGrp3Repository;

    @Mock
    private RegPrimeDataRepository regPrimeDataRepository;

    @Mock
    private RegPrimeManualDataRepository regPrimeManualDataRepository;

    @InjectMocks
    private CropCodeByMaterialGrp3Service cropCodeByMaterialGrp3Service;

    @Mock
    private AgronomicPrescriptionAdapter agronomicPrescriptionService;

    @InjectMocks
    AgronomicPrescriptionAdapterOdata agronomicPrescriptionAdapterOdata;

    @BeforeEach
    public void mockApplicationUser() {
        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
        when(SecurityContextHolder.getContext().getAuthentication().getName()).thenReturn("EHMUG");
    }

    @Test
    public void saveCropCodeByMaterialGrp4() {
        List<CropCodeByMaterialGrp3> cropCodeByMaterialGrp3List = createCropCodeByMaterialGrp3List();

        CropCodeByMaterialGrp3 cropCodeByMaterialGrp3 = cropCodeByMaterialGrp3List.get(3);
        Set<CropDtoFromRegPrime> cropCodes = new HashSet<>();
        cropCodes.add(CropDtoFromRegPrime.builder().crpCode("1GOSG").crpName("Algodão").build());

        when(regPrimeDataRepository.getDisinctCropCodes()).thenReturn(Optional.of(cropCodes));
        when(regPrimeManualDataRepository.getDisinctCropCodes()).thenReturn(Optional.of(new HashSet<>()));

        // when(cropCodeByMaterialGrp3Repository.save(cropCodeByMaterialGrp3)).thenReturn(cropCodeByMaterialGrp3);
        CropCodeResponseDto result = cropCodeByMaterialGrp3Service
                .saveCropCodeByMaterialGrp3Manual(cropCodeByMaterialGrp3);
        assertThat(result, is(notNullValue()));
    }

    private List<CropCodeByMaterialGrp3> createCropCodeByMaterialGrp3List() {
        List<CropCodeByMaterialGrp3> list = new ArrayList<>();
        list.add(createCropCodeByMaterialGrp3(1L, "1GOSG", "M1C", "Algodão", LocalDate.now(), "GBNWE", LocalDate.now(),
                "", LocalDate.now(), LocalDate.now()));
        list.add(createCropCodeByMaterialGrp3(2L, "1GOSG", "M1C", "Algodão", LocalDate.now(), "GBNWE", LocalDate.now(),
                "", LocalDate.now(), LocalDate.now()));
        list.add(createCropCodeByMaterialGrp3(3L, "1GOSG", "M1C", "Algodão", LocalDate.now(), "GBNWE", LocalDate.now(),
                "", LocalDate.now(), LocalDate.now()));
        list.add(createCropCodeByMaterialGrp3(4L, "1GOSG", "M1C", "Algodão", LocalDate.now(), "GBNWE", LocalDate.now(),
                "", LocalDate.now(), LocalDate.now()));
        return list;
    }

    public CropCodeByMaterialGrp3 createCropCodeByMaterialGrp3(Long id, String crpCode, String mvGr3, String desc3,
            LocalDate erdat, String ernam, LocalDate updat, String updname, LocalDate valid_from, LocalDate valid_to) {
        return CropCodeByMaterialGrp3.builder().id(id).crpCode(crpCode).mvGr3(mvGr3).desc3(desc3).erDat(erdat)
                .erNam(ernam).upDat(updat).updName(updname).validFrom(valid_from).validTo(valid_to).build();
    }

}

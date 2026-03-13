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

import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import com.bayer.cp.agronomicprescription.controllers.odata.model.TargetCodeResponseDto;
import com.bayer.cp.agronomicprescription.external.s4.AgronomicPrescriptionAdapter;
import com.bayer.cp.agronomicprescription.external.s4.AgronomicPrescriptionAdapterOdata;
import com.bayer.cp.agronomicprescription.repositories.RegPrimeDataRepository;
import com.bayer.cp.agronomicprescription.repositories.RegPrimeManualDataRepository;
import com.bayer.cp.agronomicprescription.repositories.TargetCodeByMaterialGrp4Repository;
import com.bayer.cp.agronomicprescription.repositories.dto.TargetDtoFromRegPrime;
import com.bayer.cp.agronomicprescription.repositories.entities.TargetCodeByMaterialGrp4;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.ActiveProfiles;

@ExtendWith(MockitoExtension.class)
@ActiveProfiles("local")
public class TargetCodeByMaterialGrp4ServiceTest {

    @Mock
    private TargetCodeByMaterialGrp4Repository targetCodeByMaterialGrp4Repository;

    @Mock
    private RegPrimeDataRepository regPrimeDataRepository;

    @Mock
    private RegPrimeManualDataRepository regPrimeManualDataRepository;

    @InjectMocks
    private TargetCodeByMaterialGrp4Service targetCodeByMaterialGrp4Service;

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
    public void saveTargetCodeByMaterialGrp4() {
        List<TargetCodeByMaterialGrp4> targetCodeByMaterialGrp4List = createTargetCodeByMaterialGrp4List();
        TargetCodeByMaterialGrp4 targetCodeByMaterialGrp4 = targetCodeByMaterialGrp4List.get(3);
        Set<TargetDtoFromRegPrime> targetCodes = new HashSet<>();
        targetCodes.add(TargetDtoFromRegPrime.builder().trgtCode("1ACRXG").trgtName("QJC").build());

        // when(targetCodeByMaterialGrp4Repository.save(targetCodeByMaterialGrp4)).thenReturn(targetCodeByMaterialGrp4);

        when(regPrimeDataRepository.getDisinctTargetCodes()).thenReturn(Optional.of(targetCodes));
        when(regPrimeManualDataRepository.getDisinctTargetCodes()).thenReturn(Optional.of(new HashSet<>()));

        TargetCodeResponseDto result = targetCodeByMaterialGrp4Service
                .saveTargetCodeByMaterialGrp4Manual(targetCodeByMaterialGrp4);
        assertThat(result, is(notNullValue()));
    }

    private List<TargetCodeByMaterialGrp4> createTargetCodeByMaterialGrp4List() {
        List<TargetCodeByMaterialGrp4> list = new ArrayList<>();
        list.add(createTargetCodeByMaterialGrp4(1L, "1ACRXG", "QJC", "Mancha-De-Alternaria|Alternaria Spp.",
                LocalDate.now(), "GBNWE", LocalDate.now(), "", LocalDate.now(), LocalDate.now()));
        list.add(createTargetCodeByMaterialGrp4(2L, "1ACRXG", "QJC", "Mancha-De-Alternaria|Alternaria Spp.",
                LocalDate.now(), "GBNWE", LocalDate.now(), "", LocalDate.now(), LocalDate.now()));
        list.add(createTargetCodeByMaterialGrp4(3L, "1ACRXG", "QJC", "Mancha-De-Alternaria|Alternaria Spp.",
                LocalDate.now(), "GBNWE", LocalDate.now(), "", LocalDate.now(), LocalDate.now()));
        list.add(createTargetCodeByMaterialGrp4(4L, "1ACRXG", "QJC", "Mancha-De-Alternaria|Alternaria Spp.",
                LocalDate.now(), "GBNWE", LocalDate.now(), "", LocalDate.now(), LocalDate.now()));
        return list;
    }

    public TargetCodeByMaterialGrp4 createTargetCodeByMaterialGrp4(Long id, String trgtCode, String mvGr4, String desc4,
            LocalDate erdat, String ernam, LocalDate updat, String updname, LocalDate valid_from, LocalDate valid_to) {
        return TargetCodeByMaterialGrp4.builder().id(id).trgtCode(trgtCode).mvGr4(mvGr4).desc4(desc4).erDat(erdat)
                .erNam(ernam).upDat(updat).updName(updname).validFrom(valid_from).validTo(valid_to).build();
    }

}

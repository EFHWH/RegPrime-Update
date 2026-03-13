package com.bayer.cp.agronomicprescription.controllers;

import com.bayer.cp.agronomicprescription.controllers.rest.exceptions.ApiError;
import com.bayer.cp.agronomicprescription.models.MaterialCodeResponse;
import com.bayer.cp.agronomicprescription.repositories.entities.MaterialCodeByMaterialGrp3Grp4;
import com.bayer.cp.agronomicprescription.services.MaterialCodeByMaterialGrp3Grp4Service;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.util.LinkedMultiValueMap;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

import javax.inject.Inject;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("local")
@Disabled
public class MappingTableRestControllerTest {

    @Inject
    private MockMvc mockMvc;

    @MockBean
    private MaterialCodeByMaterialGrp3Grp4Service materialCodeService;

    private ObjectMapper objectMapper = new ObjectMapper();

    public MaterialCodeByMaterialGrp3Grp4 createMaterialCodeByMaterialGrp3Grp4(Long id, String matNr, String makTx,
            String mvGr3, String desc3, String mvGr4, String desc4, LocalDate erDat, String erNam, LocalDate upDat,
            String updName, LocalDate validFrom, LocalDate validTo) {
        return MaterialCodeByMaterialGrp3Grp4.builder().matNr(matNr).makTx(makTx).mvGr3(mvGr3).desc3(desc3).mvGr4(mvGr4)
                .desc4(desc4).erDat(erDat).erNam(erNam).upDat(upDat).updName(updName).validFrom(validFrom)
                .validTo(validTo).build();
    }

    public List<MaterialCodeByMaterialGrp3Grp4> buildMaterialCodes() {
        LocalDate pastDate = LocalDate.parse("2022-01-01");
        LocalDate date = LocalDate.parse("2022-06-30");

        LocalDate upDat = LocalDate.parse("2022-06-01");

        MaterialCodeByMaterialGrp3Grp4 materialCode1 = createMaterialCodeByMaterialGrp3Grp4(1L, "000000000000878414",
                "BAYTAN FS150 1X20L DRM BR", "M1C", "Algodão", "R8L", "Tombamento|Rhizoctonia Solani", pastDate,
                "MYLJQ", pastDate, "", pastDate, date);

        MaterialCodeByMaterialGrp3Grp4 materialCode2 = createMaterialCodeByMaterialGrp3Grp4(2L, "000000000000878415",
                "BAYTAN FS150 1X20L DRM BR", "M1C", "Algodão", "R8O", "Tombamento-De-Mudas|Rhizoctonia Solani",
                pastDate, "MYLJQ", pastDate, "", pastDate, date);

        MaterialCodeByMaterialGrp3Grp4 materialCode3 = createMaterialCodeByMaterialGrp3Grp4(3L, "000000000000878416",
                "BAYTAN FS150 1X20L DRM BR", "M1H", "Aveia", "REJ", "Helmintosporiose|Drechslera avenae", pastDate,
                "MYLJQ", upDat, "", pastDate, date);

        MaterialCodeByMaterialGrp3Grp4 materialCode4 = createMaterialCodeByMaterialGrp3Grp4(4L, "000000000000878417",
                "BAYTAN FS150 1X20L DRM BR", "M1H", "Aveia", "Q1V", "Ferrugem-Da-Folha|Pucc.Coro.Var Avenae", pastDate,
                "MYLJQ", upDat, "", pastDate, date);

        List<MaterialCodeByMaterialGrp3Grp4> materialCodes = Arrays.asList(materialCode1, materialCode2, materialCode3,
                materialCode4);
        return materialCodes;
    }

    @Test
    public void getAllMaterialCodeByMaterialGrp3Grp4_limtAndOffset() throws Exception {
        List<MaterialCodeByMaterialGrp3Grp4> materialCodes = buildMaterialCodes();
        LinkedMultiValueMap<String, String> requestParams = new LinkedMultiValueMap<>();
        requestParams.add("offset", "1");
        requestParams.add("limit", "2");
        List<MaterialCodeByMaterialGrp3Grp4> expectedMaterialCodes = Arrays.asList(materialCodes.get(1),
                materialCodes.get(2));
        when(materialCodeService.findAllByStartAndEndDate(any(), any(), anyInt(), anyInt())).thenReturn(expectedMaterialCodes);
        when(materialCodeService.totalRecords(any(), any())).thenReturn(4L);

        String result = mockMvc.perform(get("/api/rest/regulatory/materialCodeWithGrp3Grp4").queryParams(requestParams))
                .andDo(print()).andExpect(status().isOk()).andExpect(content().contentType("application/json"))
                .andExpect(jsonPath("data", hasSize(2))).andReturn().getResponse().getContentAsString();

        MaterialCodeResponse response = this.objectMapper.readValue(result, MaterialCodeResponse.class);
        assertThat(response, is(notNullValue()));
        assertThat(response.getMaterialCodeByMaterialGrp3Grp4s(), hasSize(2));
        assertThat(response.getMaterialCodeByMaterialGrp3Grp4s().get(0).getMatNr(), is("000000000000878415"));
        assertThat(response.getMaterialCodeByMaterialGrp3Grp4s().get(1).getMatNr(), is("000000000000878416"));
        verify(materialCodeService, times(1)).findAllByStartAndEndDate(any(), any(), anyInt(), anyInt());
    }

    @Test
    public void getAllMaterialCodeByMaterialGrp3Grp4_startDate_limitAndOffset() throws Exception {
        List<MaterialCodeByMaterialGrp3Grp4> materialCodes = buildMaterialCodes();
        LinkedMultiValueMap<String, String> requestParams = new LinkedMultiValueMap<>();
        LocalDate upDat = LocalDate.parse("2022-06-01");
        requestParams.add("limit", "4");
        requestParams.add("start", "2022-01-02");
        List<MaterialCodeByMaterialGrp3Grp4> expectedMaterialCodes = Arrays.asList(materialCodes.get(2),
                materialCodes.get(3));
                
        when(materialCodeService.findAllByStartAndEndDate(any(), any(), anyInt(), anyInt())).thenReturn(expectedMaterialCodes);
        when(materialCodeService.totalRecords(any(), any())).thenReturn(2L);

        String result = mockMvc.perform(get("/api/rest/regulatory/materialCodeWithGrp3Grp4").queryParams(requestParams))
                .andDo(print()).andExpect(status().isOk()).andExpect(content().contentType("application/json"))
                .andExpect(jsonPath("data", hasSize(2))).andReturn().getResponse().getContentAsString();

        MaterialCodeResponse response = this.objectMapper.readValue(result, MaterialCodeResponse.class);
        assertThat(response, is(notNullValue()));
        assertThat(response.getMaterialCodeByMaterialGrp3Grp4s(), hasSize(2));
        assertThat(response.getMaterialCodeByMaterialGrp3Grp4s().get(0).getMatNr(), is("000000000000878416"));
        assertThat(response.getMaterialCodeByMaterialGrp3Grp4s().get(1).getMatNr(), is("000000000000878417"));
        assertThat(response.getMaterialCodeByMaterialGrp3Grp4s().get(0).getUpDat(), is(upDat));
        assertThat(response.getMaterialCodeByMaterialGrp3Grp4s().get(1).getUpDat(), is(upDat));
        verify(materialCodeService, times(1)).findAllByStartAndEndDate(any(), any(), anyInt(), anyInt());
    }

    @Test
    public void getAllMaterialCodeByMaterialGrp3Grp4_endDate_limitAndOffset() throws Exception {
        List<MaterialCodeByMaterialGrp3Grp4> materialCodes = buildMaterialCodes();
        LinkedMultiValueMap<String, String> requestParams = new LinkedMultiValueMap<>();
        LocalDate upDat = LocalDate.parse("2022-01-01");
        requestParams.add("limit", "4");
        requestParams.add("end", "2022-02-01");
        List<MaterialCodeByMaterialGrp3Grp4> expectedMaterialCodes = Arrays.asList(materialCodes.get(0),
                materialCodes.get(1));

        when(materialCodeService.findAllByStartAndEndDate(any(), any(), anyInt(), anyInt())).thenReturn(expectedMaterialCodes);
        when(materialCodeService.totalRecords(any(), any())).thenReturn(2L);

        String result = mockMvc.perform(get("/api/rest/regulatory/materialCodeWithGrp3Grp4").queryParams(requestParams))
                .andDo(print()).andExpect(status().isOk()).andExpect(content().contentType("application/json"))
                .andExpect(jsonPath("data", hasSize(2))).andReturn().getResponse().getContentAsString();

        MaterialCodeResponse response = this.objectMapper.readValue(result, MaterialCodeResponse.class);
        assertThat(response, is(notNullValue()));
        assertThat(response.getMaterialCodeByMaterialGrp3Grp4s(), hasSize(2));
        assertThat(response.getMaterialCodeByMaterialGrp3Grp4s().get(0).getMatNr(), is("000000000000878414"));
        assertThat(response.getMaterialCodeByMaterialGrp3Grp4s().get(1).getMatNr(), is("000000000000878415"));
        assertThat(response.getMaterialCodeByMaterialGrp3Grp4s().get(0).getUpDat(), is(upDat));
        assertThat(response.getMaterialCodeByMaterialGrp3Grp4s().get(1).getUpDat(), is(upDat));
        verify(materialCodeService, times(1)).findAllByStartAndEndDate(any(), any(), anyInt(), anyInt());
    }

    @Test
    public void getAllMaterialCodeByMaterialGrp3Grp4_startAndEndDate_limitAndOffset() throws Exception {
        List<MaterialCodeByMaterialGrp3Grp4> materialCodes = buildMaterialCodes();
        LinkedMultiValueMap<String, String> requestParams = new LinkedMultiValueMap<>();
        LocalDate upDat = LocalDate.parse("2022-01-01");
        requestParams.add("limit", "4");
        requestParams.add("end", "2022-02-01");
        requestParams.add("start", "2022-01-01");
        List<MaterialCodeByMaterialGrp3Grp4> expectedMaterialCodes = Arrays.asList(materialCodes.get(0),
                materialCodes.get(1));

        when(materialCodeService.findAllByStartAndEndDate(any(), any(), anyInt(), anyInt()))
                .thenReturn(expectedMaterialCodes);
        when(materialCodeService.totalRecords(any(), any())).thenReturn(2L);

        String result = mockMvc.perform(get("/api/rest/regulatory/materialCodeWithGrp3Grp4").queryParams(requestParams))
                .andDo(print()).andExpect(status().isOk()).andExpect(content().contentType("application/json"))
                .andExpect(jsonPath("data", hasSize(2))).andReturn().getResponse().getContentAsString();

        MaterialCodeResponse response = this.objectMapper.readValue(result, MaterialCodeResponse.class);
        assertThat(response, is(notNullValue()));
        assertThat(response.getMaterialCodeByMaterialGrp3Grp4s(), hasSize(2));
        assertThat(response.getMaterialCodeByMaterialGrp3Grp4s().get(0).getMatNr(), is("000000000000878414"));
        assertThat(response.getMaterialCodeByMaterialGrp3Grp4s().get(1).getMatNr(), is("000000000000878415"));
        assertThat(response.getMaterialCodeByMaterialGrp3Grp4s().get(0).getUpDat(), is(upDat));
        assertThat(response.getMaterialCodeByMaterialGrp3Grp4s().get(1).getUpDat(), is(upDat));
        verify(materialCodeService, times(1)).findAllByStartAndEndDate(any(), any(), anyInt(), anyInt());
    }

    @Test
    public void getAllMaterialCodeByMaterialGrp3Grp4_invalidParams_startAndEndDate_limitAndOffset() throws Exception {
        LinkedMultiValueMap<String, String> requestParams = new LinkedMultiValueMap<>();
        requestParams.add("offset", "-1");
        requestParams.add("limit", "0");
        requestParams.add("start", "test");
        requestParams.add("end", "02-01-2022");

        List<String> expectedErrors = Arrays.asList("Offset must not be less than zero!",
                "Limit must not be less than one!",
                "Start date is not a valid date or not in the date format yyyy-mm-dd",
                "End date is not a valid date or not in the date format yyyy-mm-dd");

        String result = mockMvc.perform(get("/api/rest/regulatory/materialCodeWithGrp3Grp4").queryParams(requestParams))
                .andDo(print()).andExpect(status().isBadRequest()).andExpect(content().contentType("application/json"))
                .andExpect(jsonPath("errors", hasSize(4))).andReturn().getResponse().getContentAsString();

        ApiError response = this.objectMapper.readValue(result, ApiError.class);
        assertThat(response, is(notNullValue()));
        assertThat(response.getHttpStatus().compareTo(HttpStatus.BAD_REQUEST), is(0));
        assertThat(response.getErrors(), containsInAnyOrder(expectedErrors.toArray()));
    }
}

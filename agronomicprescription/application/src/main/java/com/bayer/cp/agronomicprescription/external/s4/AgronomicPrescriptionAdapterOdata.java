package com.bayer.cp.agronomicprescription.external.s4;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.inject.Inject;

import com.bayer.cp.agronomicprescription.controllers.odata.model.MaterialGrp3CodeToDesc;
import com.bayer.cp.agronomicprescription.controllers.odata.model.MaterialGrp4CodeToDesc;
import com.bayer.cp.agronomicprescription.external.Destinations;
import com.bayer.cp.agronomicprescription.repositories.entities.MaterialCodeByMaterialGrp3Grp4;
import com.bayer.cp.agronomicprescription.vdm.namespaces.s4odata.ProjectionViewForRegprime;
import com.bayer.cp.agronomicprescription.vdm.namespaces.s4odata.RegprimeExposingReguvpRegnumMatnrMaktx;
import com.bayer.cp.agronomicprescription.vdm.namespaces.s4odata.TextExposureOfMVGR3ForPTAndEN;
import com.bayer.cp.agronomicprescription.vdm.namespaces.s4odata.TextExposureOfMVGR4ForPTAndEN;
import com.bayer.cp.agronomicprescription.vdm.namespaces.s4odata.UserForRegprimeService;
import com.bayer.cp.agronomicprescription.vdm.namespaces.s4odata.xBAY0xO2C_AGRON_STR;
import com.bayer.cp.agronomicprescription.vdm.services.DefaultAgronomicPrescriptionS4Service;
import com.sap.cloud.sdk.cloudplatform.resilience.ResilienceDecorator;
import com.sap.cloud.sdk.datamodel.odatav4.core.BatchResponse;
import com.sap.cloud.sdk.datamodel.odatav4.core.SingleValueActionRequestBuilder;
import com.sap.cloud.sdk.s4hana.datamodel.odata.namespaces.productmaster.ProductDescription;
import com.sap.cloud.sdk.s4hana.datamodel.odata.services.DefaultProductMasterService;
import com.sap.cloud.sdk.s4hana.datamodel.odata.services.ProductMasterService;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@SuppressWarnings("deprecation")
@ConditionalOnProperty(value = "agronomicprescription.mock.s4", havingValue = "false")
@Service
public class AgronomicPrescriptionAdapterOdata implements AgronomicPrescriptionAdapter {
        private final Logger logger = LoggerFactory.getLogger(getClass());

        @Value("${PATH_S4_REGPRIME_SRV:/sap/opu/odata4/bay0/o2c_regprime_srv_v4/srvd/bay0/o2c_regprime_srv/0001/}")
        private String s4ServicePath;

        private DefaultAgronomicPrescriptionS4Service s4ServiceForAgronomicPrescription;

        private ProductMasterService productMasterService = new DefaultProductMasterService();

        @Inject
        private AgronomicPrescriptionS4Resilience resilience;

        @Inject
        private Destinations destinations;

        @PostConstruct
        public void postConstruct() {
                logger.info("Creating s4 service with service path {}", s4ServicePath);
                s4ServiceForAgronomicPrescription = new DefaultAgronomicPrescriptionS4Service()
                                .withServicePath(s4ServicePath);
        }

        public Long pushMaterialCodeByMaterialGrp3Grp4(List<MaterialCodeByMaterialGrp3Grp4> mappingTableList) {
                Long insertedEntries = 0L;
                logger.info("Number of entites to push to s4 is {}", mappingTableList.size());

                if (mappingTableList.size() == 0) {
                        logger.info("No entity to push to S4");

                } else {
                        List<xBAY0xO2C_AGRON_STR> entriesToPush = new LinkedList<xBAY0xO2C_AGRON_STR>();
                        for (int i = 0; i < mappingTableList.size(); ++i) {
                                xBAY0xO2C_AGRON_STR entity = MaterialCodeByMaterialGrp3Grp4Mapper.INSTANCE
                                                .mapJPAEntityToS4Entity(mappingTableList.get(i));

                                entriesToPush.add(entity);
                        }

                        logger.info("Delete existing data and insert {} entries into s4", entriesToPush.size());

                        ProjectionViewForRegprime entity = ProjectionViewForRegprime.builder().material("").build();
                        SingleValueActionRequestBuilder<Void> deleteAction = s4ServiceForAgronomicPrescription
                                        .forEntity(entity).applyAction(ProjectionViewForRegprime.delete_records());

                        SingleValueActionRequestBuilder<Void> insertAction = s4ServiceForAgronomicPrescription
                                        .forEntity(entity)
                                        .applyAction(ProjectionViewForRegprime.insert_records(entriesToPush));

                        BatchResponse response = ResilienceDecorator.decorateSupplier(
                                        () -> s4ServiceForAgronomicPrescription.batch().addChangeset(deleteAction)
                                                        .addChangeset(insertAction)
                                                        .execute(destinations.getS4Destination()),
                                        resilience.getResilienceConfigForRegulatoryPush()).get();

                        logger.info("{} returned from batch request", response.getResponseStatusCode());

                        if (response.getResponseStatusCode() != 200) {
                                throw new S4AgronomicPrescriptionException(response.getResponseStatusCode());
                        }

                        insertedEntries = s4ServiceForAgronomicPrescription.countRegprime()
                                        .execute(destinations.getS4Destination());

                        logger.info("{} entries successfull inserted", insertedEntries);

                        if (insertedEntries == 0) {
                                logger.error("No entity is inserted to S4");

                        } else {
                                if (insertedEntries < mappingTableList.size()) {
                                        logger.warn("Entities less than original list size inserted to S4");
                                }
                        }

                }

                return insertedEntries;
        }

        // Method to fetch MakTx (Material Description) when user enters MatNr in table
        // ''RegPrime number by Material''
        public String getMakTxForMaterialNumber(String matnr) {
                ProductDescription productDescription = ResilienceDecorator.decorateSupplier(
                                () -> productMasterService.getProductDescriptionByKey(matnr, "E")
                                                .executeRequest(destinations.getS4Destination()),
                                resilience.getResilienceConfig()).get();
                return productDescription.getProductDescription();
        }

        public List<MaterialGrp3CodeToDesc> getAllMvgr3() {
                List<TextExposureOfMVGR3ForPTAndEN> mvgr3S4Data = ResilienceDecorator.decorateSupplier(
                                () -> s4ServiceForAgronomicPrescription.getAllMatGroup3()
                                                .execute(destinations.getS4Destination()),
                                resilience.getResilienceConfig()).get();

                List<MaterialGrp3CodeToDesc> mvgr3s = new ArrayList<>();

                for (TextExposureOfMVGR3ForPTAndEN mvgr3 : mvgr3S4Data) {
                        mvgr3s.add(MaterialGrp3CodeToDesc.builder().mvGr3(mvgr3.getMaterialGroup3())
                                        .desc3En(mvgr3.getDescription_2()).desc3Pt(mvgr3.getDescription())
                                        .desc3En_upper(mvgr3.getFieldName_2()).desc3Pt_upper(mvgr3.getFieldName())
                                        .build());
                }
                return mvgr3s;
        }

        public List<MaterialGrp4CodeToDesc> getAllMvgr4() {
                List<TextExposureOfMVGR4ForPTAndEN> mvgr4S4Data = ResilienceDecorator.decorateSupplier(
                                () -> s4ServiceForAgronomicPrescription.getAllMatGroup4()
                                                .execute(destinations.getS4Destination()),
                                resilience.getResilienceConfig()).get();

                List<MaterialGrp4CodeToDesc> mvgr4s = new ArrayList<>();

                for (TextExposureOfMVGR4ForPTAndEN mvgr4 : mvgr4S4Data) {
                        mvgr4s.add(MaterialGrp4CodeToDesc.builder().mvGr4(mvgr4.getMaterialGroup4())
                                        .desc4En(mvgr4.getDescription_2()).desc4Pt(mvgr4.getDescription())
                                        .desc4En_upper(mvgr4.getFieldName_2()).desc4Pt_upper(mvgr4.getFieldName())
                                        .build());
                }
                return mvgr4s;
        }

      
        public MaterialGrp3CodeToDesc getDescription3ForMvGr3(String mvgr3) {
                TextExposureOfMVGR3ForPTAndEN mvgr3Entity = ResilienceDecorator.decorateSupplier(
                                () -> s4ServiceForAgronomicPrescription.getMatGroup3ByKey(mvgr3)
                                                //.select(TextExposureOfMVGR3ForPTAndEN.DESCRIPTION)
                                                .execute(destinations.getS4Destination()),
                                resilience.getResilienceConfig()).get();
             MaterialGrp3CodeToDesc crpMvg3 =  MaterialGrp3CodeToDesc.builder().mvGr3(mvgr3Entity.getMaterialGroup3())
                                        .desc3En(mvgr3Entity.getDescription_2()).desc3Pt(mvgr3Entity.getDescription()).desc3En_upper(mvgr3Entity.getFieldName_2()).desc3Pt_upper(mvgr3Entity.getFieldName()).build();
                return crpMvg3;
        }

        public MaterialGrp4CodeToDesc getDescription4ForMvGr4(String mvgr4) {
                TextExposureOfMVGR4ForPTAndEN mvgr4Entity = ResilienceDecorator.decorateSupplier(
                                () -> s4ServiceForAgronomicPrescription.getMatGroup4ByKey(mvgr4)
                                                .select(TextExposureOfMVGR4ForPTAndEN.DESCRIPTION)
                                                .execute(destinations.getS4Destination()),
                                resilience.getResilienceConfig()).get();
                MaterialGrp4CodeToDesc trgtMvg4 =  MaterialGrp4CodeToDesc.builder().mvGr4(mvgr4Entity.getMaterialGroup4())
                                   .desc4En(mvgr4Entity.getDescription_2()).desc4Pt(mvgr4Entity.getDescription()).desc4En_upper(mvgr4Entity.getFieldName_2()).desc4Pt_upper(mvgr4Entity.getFieldName()).build();    
                return trgtMvg4;
        }

        // Method to fetch all data from the 'RegPrime number by Material' table.
        public List<RegprimeExposingReguvpRegnumMatnrMaktx> getAllCustomEntityForMaterialNumber() {
                List<RegprimeExposingReguvpRegnumMatnrMaktx> result = ResilienceDecorator.decorateSupplier(
                                () -> s4ServiceForAgronomicPrescription.getAllMaterial()
                                                .execute(destinations.getS4Destination()),
                                resilience.getResilienceConfigForFetchingMaterial()).get();

                // remove leading zeros
                for (RegprimeExposingReguvpRegnumMatnrMaktx mat : result) {
                        mat.setCharacteristicValue(mat.getCharacteristicValue().replaceFirst("^0+(?!$)", ""));
                        mat.setCharacteristicValue_2(mat.getCharacteristicValue_2().replaceFirst("^0+(?!$)", ""));
                }
                return result;
        }

        /**
         * This method queries s4 to resolve the cwid of the current logedin user. This
         * is done using a principal propagation destination. the cwid will be returned.
         * If no cwid is found, "" is returned.
         */
         //Note:  there is issue: if we call destinations.getS4DestinationWithPrincipalPropagation() to s4
        public String getCurrentUserCWID() {
                List<UserForRegprimeService> userList = ResilienceDecorator.decorateSupplier(
                                () -> s4ServiceForAgronomicPrescription.getAllUserId()
                                                .execute(destinations.getS4DestinationWithPrincipalPropagation()),
                                resilience.getResilienceConfig()).get();
                if (CollectionUtils.isEmpty(userList)) {
                        logger.warn("Can not identify cwid for user. # of found entries: " + userList.size());
                }
                return userList.isEmpty() ? StringUtils.EMPTY : userList.get(0).getUserName();
        }

}

package com.bayer.cp.agronomicprescription.external.s4;

import java.util.Collections;
import java.util.List;

import com.bayer.cp.agronomicprescription.controllers.odata.model.MaterialGrp3CodeToDesc;
import com.bayer.cp.agronomicprescription.controllers.odata.model.MaterialGrp4CodeToDesc;
import com.bayer.cp.agronomicprescription.repositories.entities.MaterialCodeByMaterialGrp3Grp4;
import com.bayer.cp.agronomicprescription.vdm.namespaces.s4odata.RegprimeExposingReguvpRegnumMatnrMaktx;

import org.apache.commons.lang.StringUtils;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

//Mock implementation class for local Environment, currently method not Implemented just define and return null value

@ConditionalOnProperty(value = "agronomicprescription.mock.s4", havingValue = "true")
@Service
public class AgronomicPrescriptionAdapterMock implements AgronomicPrescriptionAdapter {

    @Override
    public Long pushMaterialCodeByMaterialGrp3Grp4(List<MaterialCodeByMaterialGrp3Grp4> mappingTableList){
        return Long.valueOf(mappingTableList.size());
    }

    @Override
    public String getMakTxForMaterialNumber(String matnr) {
        return StringUtils.EMPTY;
    }

    @Override
    public MaterialGrp3CodeToDesc getDescription3ForMvGr3(String mvgr3) {
        return  MaterialGrp3CodeToDesc.builder().build();
    }

    @Override
    public MaterialGrp4CodeToDesc getDescription4ForMvGr4(String mvgr4) {
        return MaterialGrp4CodeToDesc.builder().build();
    }

    @Override
    public List<RegprimeExposingReguvpRegnumMatnrMaktx> getAllCustomEntityForMaterialNumber() {
        return Collections.emptyList();
    }

    @Override
    public String getCurrentUserCWID() {
        return StringUtils.EMPTY;
    }

    @Override
    public List<MaterialGrp3CodeToDesc> getAllMvgr3() {
        return Collections.emptyList();
    }

    @Override
    public List<MaterialGrp4CodeToDesc> getAllMvgr4() {
        return Collections.emptyList();
    }
    
}

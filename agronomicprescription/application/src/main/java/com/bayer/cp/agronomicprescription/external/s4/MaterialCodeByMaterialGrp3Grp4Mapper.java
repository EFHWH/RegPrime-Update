package com.bayer.cp.agronomicprescription.external.s4;

import com.bayer.cp.agronomicprescription.repositories.entities.MaterialCodeByMaterialGrp3Grp4;
import com.bayer.cp.agronomicprescription.vdm.namespaces.s4odata.xBAY0xO2C_AGRON_STR;

import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(builder = @Builder(disableBuilder = true))
public interface MaterialCodeByMaterialGrp3Grp4Mapper {
    
    MaterialCodeByMaterialGrp3Grp4Mapper INSTANCE = Mappers.getMapper(MaterialCodeByMaterialGrp3Grp4Mapper.class);

    @Mapping(source = "matNr", target = "MATNR")
    @Mapping(source = "makTx", target = "MAKTX")
    @Mapping(source = "mvGr3", target = "MVGR3")
    @Mapping(source = "desc3", target = "DESC3")
    @Mapping(source = "mvGr4", target = "MVGR4")
    @Mapping(source = "desc4", target = "DESC4")
    @Mapping(source = "erDat", target = "ERDAT")
    @Mapping(source = "erNam", target = "ERNAM")
    @Mapping(source = "upDat", target = "UPDAT", defaultValue = "")
    @Mapping(source = "updName", target = "UPDNAME", defaultValue = "")
    @Mapping(source = "validFrom", target = "VALID_FROM")
    @Mapping(source = "validTo", target = "VALID_TO")
    xBAY0xO2C_AGRON_STR mapJPAEntityToS4Entity(MaterialCodeByMaterialGrp3Grp4 materialCodeByMaterialGrp3Grp4);
}

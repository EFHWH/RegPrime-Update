package com.bayer.cp.agronomicprescription.external.s4;
import java.util.List;

import com.bayer.cp.agronomicprescription.controllers.odata.model.MaterialGrp3CodeToDesc;
import com.bayer.cp.agronomicprescription.controllers.odata.model.MaterialGrp4CodeToDesc;
import com.bayer.cp.agronomicprescription.repositories.entities.MaterialCodeByMaterialGrp3Grp4;
import com.bayer.cp.agronomicprescription.vdm.namespaces.s4odata.RegprimeExposingReguvpRegnumMatnrMaktx;

public interface AgronomicPrescriptionAdapter {

    public Long pushMaterialCodeByMaterialGrp3Grp4(List<MaterialCodeByMaterialGrp3Grp4> mappingTableList);
       
    // Method to fetch MakTx (Material Description) when user enters MatNr in table ''RegPrime number by Material''
    public String getMakTxForMaterialNumber(String matnr);

    // Method to fetch Description3 when user enters MvGr3 in table 'RegPrime - Crop code by Material Grp3'
    public MaterialGrp3CodeToDesc getDescription3ForMvGr3(String mvgr3);

    // Method to fetch Description4 when user enters MvGr4 in table 'RegPrime - Target code by Material Grp4' 
    public MaterialGrp4CodeToDesc getDescription4ForMvGr4(String mvgr4);
      
    // Method to fetch all data from the 'RegPrime number by Material' table.
    public List<RegprimeExposingReguvpRegnumMatnrMaktx> getAllCustomEntityForMaterialNumber();

     /**
     * This method queries s4 to resolve the cwid of the current logedin user. This is done using a principal propagation destination.
     * the cwid will be returned. If no cwid is found, "" is returned. 
     */
    public String getCurrentUserCWID();    

    public List<MaterialGrp3CodeToDesc> getAllMvgr3();

    public List<MaterialGrp4CodeToDesc> getAllMvgr4();
}

package com.bayer.cp.agronomicprescription.repositories.entities;

import java.time.LocalDate;
import java.util.Objects;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Transient;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@ToString
@Entity
@Table(name = "regprime_material_code_by_material_grp3_grp4_staging")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MaterialCodeByMaterialGrp3Grp4Staging {
        
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "matrGrp3Grp4ForS4_seq" )
    @SequenceGenerator(name = "matrGrp3Grp4ForS4_seq", sequenceName = "regseq", allocationSize = 100)
    private Long id;
    
    @Column(name = "matnr")
    private String matNr;
    @Transient
    private String matNrNoLeadZeros;
    @Column(name = "maktx")
    private String makTx;
    @Column(name = "mvgr3")
    private String mvGr3;
    @Column(name = "desc3")
    private String desc3;
    @Column(name = "mvgr4")
    private String mvGr4;
    @Column(name = "desc4")
    private String desc4;
    
    @Column(name = "valid_from")
    @JsonSerialize(using = LocalDateSerializer.class)
    @JsonDeserialize(using = LocalDateDeserializer.class)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate validFrom;
    
    @Column(name = "valid_to")
    @JsonSerialize(using = LocalDateSerializer.class)
    @JsonDeserialize(using = LocalDateDeserializer.class)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")    
    private LocalDate validTo; 
    
    
    @Override
    public int hashCode() {
        return Objects.hash(matNr, makTx, mvGr3, desc3, mvGr4, desc4);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if ( o == null || getClass() != o.getClass()){
            return false;
        }
        MaterialCodeByMaterialGrp3Grp4Staging matrGrp3Grp4 = (MaterialCodeByMaterialGrp3Grp4Staging) o;
    
        return matNr.equals(matrGrp3Grp4.getMatNr()) && makTx.equals(matrGrp3Grp4.getMakTx())
                && mvGr3.equals(matrGrp3Grp4.getMvGr3()) && desc3.equals(matrGrp3Grp4.getDesc3())
                && mvGr4.equals(matrGrp3Grp4.getMvGr4()) && desc4.equals(matrGrp3Grp4.getDesc4());
    }
}

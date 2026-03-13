package com.bayer.cp.agronomicprescription.repositories.entities;

import java.time.LocalDate;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.persistence.Version;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "regprime_material_code_by_material_grp3_grp4")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MaterialCodeByMaterialGrp3Grp4 {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "matrGrp3Grp4ForSalesforce_seq" )
    @SequenceGenerator(name = "matrGrp3Grp4ForSalesforce_seq", sequenceName = "regseq", allocationSize = 100)
    private Long id;
    
    @Column(name = "matnr")
    private String matNr;

    @JsonIgnore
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
    @Column(name = "erdat")
    @JsonSerialize(using = LocalDateSerializer.class)
    @JsonDeserialize(using = LocalDateDeserializer.class)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate erDat;
    @Column(name = "ernam")
    private String erNam;
    @Column(name = "updat")
    @JsonSerialize(using = LocalDateSerializer.class)
    @JsonDeserialize(using = LocalDateDeserializer.class)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate upDat;
    @Column(name = "updname")
    private String updName;
    @Column(name = "manual")
    private String manual;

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

    @Column(name = "removed")
    private boolean removed = Boolean.FALSE;
    @Version
    private Integer version;

    public MaterialCodeByMaterialGrp3Grp4(Long id, String matNr, String matNrNoLeadZeros, String makTx, String mvGr3,
            String desc3, String mvGr4, String desc4, LocalDate erDat, String erNam, LocalDate upDat, String updName,
            String manual, LocalDate validFrom, LocalDate validTo, boolean removed) {
        this.id = id;
        this.matNr = matNr;
        this.matNrNoLeadZeros = matNrNoLeadZeros;
        this.makTx = makTx;
        this.mvGr3 = mvGr3;
        this.desc3 = desc3;
        this.mvGr4 = mvGr4;
        this.desc4 = desc4;
        this.erDat = erDat;
        this.erNam = erNam;
        this.upDat = upDat;
        this.updName = updName;
        this.manual = manual;
        this.validFrom = validFrom;
        this.validTo = validTo;
        this.removed = removed;
    }

}

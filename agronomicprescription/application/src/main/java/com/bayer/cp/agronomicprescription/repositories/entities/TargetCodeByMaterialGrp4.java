package com.bayer.cp.agronomicprescription.repositories.entities;

import java.time.LocalDate;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Version;
import javax.persistence.GenerationType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;

@Entity
@Table(name = "regprime_target_code_by_material_grp4")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TargetCodeByMaterialGrp4 {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "trgt_seq" )
    @SequenceGenerator(name = "trgt_seq", sequenceName = "regseq", allocationSize = 100)
    private Long id;
    @Column(name = "trgtcode")
    private String trgtCode;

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
    @Version
    private Integer version; 
}

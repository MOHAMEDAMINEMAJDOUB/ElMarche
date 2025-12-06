package com.elmarche.elmarche.dto;

import com.elmarche.elmarche.model.*;
import lombok.Builder;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
@Builder
public class PackDTO {
    private Long numPd;
    private String type;
    private Double prix;
    private Date dateProduction;
    private String etat;
    private String description;
    private Integer stockQuantity;
    private Boolean isPack;
    private User agentVendeur;
    private List<Multimedia> images;
    private List<PackEspeceDTO> especies;

    @Data
    @Builder
    public static class PackEspeceDTO {
        private Long especeId;
        private String especeNom;
        private String especeDescription;
        private Integer displayOrder;
        private List<Multimedia> especeImages;
    }
}
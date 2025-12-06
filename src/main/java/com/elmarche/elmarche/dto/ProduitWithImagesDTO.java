package com.elmarche.elmarche.dto;

import com.elmarche.elmarche.model.Multimedia;
import com.elmarche.elmarche.model.User;
import com.elmarche.elmarche.model.Espece;
import com.elmarche.elmarche.model.Component;
import lombok.Data;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProduitWithImagesDTO {
    private Long numPd;
    private String type;
    private Double prix;
    private Date dateProduction;
    private String etat;
    private User agentVendeur;
    private List<Multimedia> images;
    private Espece espece; // For single products
    
    // Pack-specific fields
    private Boolean isPack;
    private List<Component> components; // For packs - contains all especies with quantities
    private Integer stockQuantity;
    private String description;
}
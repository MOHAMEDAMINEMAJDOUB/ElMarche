package com.elmarche.elmarche.model;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "multimedia")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Multimedia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idMedia;

    private String typeMedia;
    
    @Column(length = 16777215) // MEDIUMTEXT pour supporter les images base64
    private String url;

    // Produit has @JsonManagedReference("produit-multimedia")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "produit_id")
    @JsonBackReference("produit-multimedia")  // ← ADD THIS
    private Produit produit;

    // Espèce has @JsonManagedReference("espece-multimedia")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "espece_id")
    @JsonBackReference("espece-multimedia")
    private Espece espece;
}
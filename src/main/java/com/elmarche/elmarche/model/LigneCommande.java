package com.elmarche.elmarche.model;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "ligne_commandes")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class LigneCommande {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long numLC;

    private Integer qteCmde;
    private Double prixLigne;

    // Commande has @JsonManagedReference("commande-lignes")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "commande_id")
    @JsonBackReference("commande-lignes")  // ← ADD THIS
    private Commande commande;

    // Produit has @JsonManagedReference("produit-lignes")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "produit_id")
    @JsonBackReference("produit-lignes")  // ← ADD THIS
    private Produit produit;
}

package com.elmarche.elmarche.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le nom est obligatoire")
    @Size(max = 150)
    private String nom;

    @Size(max = 100)
    private String prenom;

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "Format d'email invalide")
    @Size(max = 150)
    @Column(unique = true)
    private String email;

    @NotBlank(message = "Le mot de passe est obligatoire")
    @Size(max = 100)
    private String motDePasse;

    @Size(max = 50)
    private String telephone;

    @Size(max = 300)
    private String adresse;

    // Spécifique aux agents
    @Size(max = 100)
    private String specialite;

    // ROLE: CLIENT, LIVREUR, AGENT_VENDEUR
    @NotNull(message = "Le rôle est obligatoire")  // ✅ FIXED: Changed from @NotBlank to @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole role;

    // Relations pour CLIENT: commandes passées
    @OneToMany(mappedBy = "client", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Commande> commandesClient = new ArrayList<>();

    // Relations pour AGENT_VENDEUR: produits gérés
    @OneToMany(mappedBy = "agentVendeur", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Produit> produitsAgent = new ArrayList<>();

    // Relations pour AGENT_VENDEUR: commandes validées
    @OneToMany(mappedBy = "agentVendeur", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Commande> commandesAgent = new ArrayList<>();

    // Relations pour LIVREUR: livraisons assignées
    @OneToMany(mappedBy = "livreur", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Commande> livraisons = new ArrayList<>();
}
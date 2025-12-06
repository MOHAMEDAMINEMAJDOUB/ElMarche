package com.elmarche.elmarche.model;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;
import java.util.*;

@Entity
@Table(name = "especes")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Espece {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idEspece;

    @Column(nullable = false, length = 100)
    private String designation;
    
    // Alias for designation (for compatibility)
    public String getNom() {
        return this.designation;
    }
    
    public void setNom(String nom) {
        this.designation = nom;
    }

    @Column(length = 100)
    private String famille;
    
    @Builder.Default
    @Column(length = 500)
    private String description = "";
    
    // Getter for id compatibility
    public Long getId() {
        return this.idEspece;
    }

    @Column(length = 16777215) // MEDIUMTEXT pour supporter les images base64
    private String imageUrl;
    
    @Column(length = 50)
    private String uniteDefaut;

    @OneToMany(mappedBy = "espece", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnoreProperties("espece") // Évite la référence circulaire
    private List<Component> components = new ArrayList<>();

    @OneToMany(mappedBy = "espece", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnoreProperties("espece") // Évite la référence circulaire
    private List<Multimedia> multimedia = new ArrayList<>();
}

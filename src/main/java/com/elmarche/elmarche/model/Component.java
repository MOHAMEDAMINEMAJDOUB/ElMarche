package com.elmarche.elmarche.model;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "components")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Component {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idSerie;

    private String unite;
    
    @Builder.Default
    private Double qte = 1.0;
    
    private Integer displayOrder;

    // Include espece data in component response
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "idEspece")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "components"})
    private Espece espece;

    // Include produit data in component response
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "produit_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "components"})
    private Produit produit;
}

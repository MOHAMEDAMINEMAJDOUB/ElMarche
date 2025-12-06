package com.elmarche.elmarche.repository;

import com.elmarche.elmarche.model.Espece;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EspeceRepository extends JpaRepository<Espece, Long> {

    // Find espece by designation (exact match)
    Optional<Espece> findByDesignation(String designation);

    // Find espece by designation (case-insensitive)
    Optional<Espece> findByDesignationIgnoreCase(String designation);

    // Search especes by designation containing substring (case-insensitive)
    List<Espece> findByDesignationContainingIgnoreCase(String designation);

    // Find especes by famille (exact match)
    List<Espece> findByFamille(String famille);

    // Find especes by famille (case-insensitive)
    List<Espece> findByFamilleIgnoreCase(String famille);

    // Search especes by famille containing substring (case-insensitive)
    List<Espece> findByFamilleContainingIgnoreCase(String famille);

    // Check if designation exists
    boolean existsByDesignation(String designation);

    // Check if designation exists (case-insensitive)
    boolean existsByDesignationIgnoreCase(String designation);

    // Count especes by famille
    Long countByFamille(String famille);

    // Find all especes ordered by designation
    List<Espece> findAllByOrderByDesignationAsc();

    // Find all especes ordered by famille
    List<Espece> findAllByOrderByFamilleAsc();
}
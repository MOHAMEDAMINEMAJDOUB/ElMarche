package com.elmarche.elmarche.repository;

import com.elmarche.elmarche.model.User;
import com.elmarche.elmarche.model.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    List<User> findByRole(UserRole role);

    List<User> findByNomContainingIgnoreCase(String nom);

    List<User> findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCase(String nom, String prenom);

    List<User> findByRoleAndSpecialite(UserRole role, String specialite);
}
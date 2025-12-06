package com.elmarche.elmarche.service;

import com.elmarche.elmarche.model.User;
import com.elmarche.elmarche.model.UserRole;
import com.elmarche.elmarche.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class UserService {

    private final UserRepository userRepository;

    public User createUser(User user) {
        if (user.getEmail() != null && userRepository.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException("Un utilisateur avec cet email existe déjà");
        }
        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public User getUserByIdOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur non trouvé avec l'ID: " + id));
    }

    @Transactional(readOnly = true)
    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Transactional(readOnly = true)
    public List<User> getUsersByRole(UserRole role) {
        return userRepository.findByRole(role);
    }

    @Transactional(readOnly = true)
    public List<User> getAllClients() {
        return userRepository.findByRole(UserRole.CLIENT);
    }

    @Transactional(readOnly = true)
    public List<User> getAllAgents() {
        return userRepository.findByRole(UserRole.AGENT_VENDEUR);
    }

    @Transactional(readOnly = true)
    public List<User> getAllLivreurs() {
        return userRepository.findByRole(UserRole.LIVREUR);
    }

    public User updateUser(Long id, User updatedUser) {
        User existingUser = getUserByIdOrThrow(id);

        if (updatedUser.getEmail() != null &&
                !updatedUser.getEmail().equals(existingUser.getEmail()) &&
                userRepository.existsByEmail(updatedUser.getEmail())) {
            throw new IllegalArgumentException("Un autre utilisateur utilise déjà cet email");
        }

        if (updatedUser.getNom() != null) existingUser.setNom(updatedUser.getNom());
        if (updatedUser.getPrenom() != null) existingUser.setPrenom(updatedUser.getPrenom());
        if (updatedUser.getEmail() != null) existingUser.setEmail(updatedUser.getEmail());
        if (updatedUser.getTelephone() != null) existingUser.setTelephone(updatedUser.getTelephone());
        if (updatedUser.getAdresse() != null) existingUser.setAdresse(updatedUser.getAdresse());
        if (updatedUser.getSpecialite() != null) existingUser.setSpecialite(updatedUser.getSpecialite());

        return userRepository.save(existingUser);
    }

    public void updatePassword(Long id, String newPassword) {
        User user = getUserByIdOrThrow(id);
        user.setMotDePasse(newPassword);
        userRepository.save(user);
    }

    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new IllegalArgumentException("Utilisateur non trouvé avec l'ID: " + id);
        }
        userRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Optional<User> authenticate(String email, String password) {
        Optional<User> user = userRepository.findByEmail(email);
        if (user.isPresent() && user.get().getMotDePasse().equals(password)) {
            return user;
        }
        return Optional.empty();
    }

    @Transactional(readOnly = true)
    public long getTotalUsers() {
        return userRepository.count();
    }

    @Transactional(readOnly = true)
    public long countUsersByRole(UserRole role) {
        return userRepository.findByRole(role).size();
    }
}
package com.example.demo.service;

import com.example.demo.model.AppUser;
import com.example.demo.model.Role;
import com.example.demo.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final AppUserRepository userRepository;

    public static String normalize(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    public Optional<AppUser> findByEmail(String email) {
        return userRepository.findByEmail(normalize(email));
    }

    public List<AppUser> findAll() {
        return userRepository.findAll();
    }

    @Transactional
    public AppUser createUser(String email, Role role) {
        String normalized = normalize(email);
        if (normalized.isEmpty() || !normalized.contains("@")) {
            throw new IllegalArgumentException("Email invalide : " + email);
        }
        if (userRepository.existsByEmail(normalized)) {
            throw new IllegalArgumentException("Cet email existe déjà : " + normalized);
        }
        AppUser user = new AppUser();
        user.setEmail(normalized);
        user.setRole(role);
        return userRepository.save(user);
    }

    @Transactional
    public void deleteUser(Long id) {
        AppUser user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable : " + id));
        if (user.getRole() == Role.ADMIN) {
            ensureAnotherAdminExists();
        }
        userRepository.delete(user);
    }

    @Transactional
    public void updateRole(Long id, Role role) {
        AppUser user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable : " + id));
        if (user.getRole() == Role.ADMIN && role != Role.ADMIN) {
            ensureAnotherAdminExists();
        }
        user.setRole(role);
        userRepository.save(user);
    }

    /** Crée ou promeut l'email donné en ADMIN s'il n'existe aucun administrateur. */
    @Transactional
    public boolean ensureAdmin(String email) {
        if (userRepository.countByRole(Role.ADMIN) > 0) {
            return false;
        }
        String normalized = normalize(email);
        AppUser user = userRepository.findByEmail(normalized).orElseGet(AppUser::new);
        user.setEmail(normalized);
        user.setRole(Role.ADMIN);
        userRepository.save(user);
        return true;
    }

    private void ensureAnotherAdminExists() {
        if (userRepository.countByRole(Role.ADMIN) <= 1) {
            throw new IllegalStateException("Impossible de supprimer ou rétrograder le dernier administrateur.");
        }
    }
}

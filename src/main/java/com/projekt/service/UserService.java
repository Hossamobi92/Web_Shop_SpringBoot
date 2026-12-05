package com.projekt.service;

import com.projekt.dto.RegisterRequest;
import com.projekt.exception.UsernameAlreadyExistsException;
import com.projekt.model.Role;
import com.projekt.model.User;
import com.projekt.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Registriert einen neuen Benutzer. Neue Benutzer bekommen immer die Rolle USER,
     * das Passwort wird mit BCrypt gehasht.
     */
    @Transactional
    public User register(RegisterRequest request) {
        String username = request.username().trim();
        if (userRepository.existsByUsername(username)) {
            throw new UsernameAlreadyExistsException(username);
        }
        try {
            return userRepository.saveAndFlush(new User(username, passwordEncoder.encode(request.password()), Role.USER));
        } catch (DataIntegrityViolationException ex) {
            // Zwei gleichzeitige Registrierungen mit demselben Namen
            throw new UsernameAlreadyExistsException(username);
        }
    }

    public User getByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new com.projekt.exception.ResourceNotFoundException("Benutzer nicht gefunden."));
    }
}

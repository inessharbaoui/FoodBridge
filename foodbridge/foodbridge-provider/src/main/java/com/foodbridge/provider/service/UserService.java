package com.foodbridge.provider.service;

import com.foodbridge.provider.entity.AppUser;
import com.foodbridge.provider.exception.BusinessException;
import com.foodbridge.provider.repository.UserRepository;
import java.util.Set;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private static final Set<String> PUBLIC_ROLES = Set.of("DONOR", "CHARITY", "VOLUNTEER");
    private final UserRepository repository;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public UserService(UserRepository repository) {
        this.repository = repository;
    }

    public AppUser register(String name, String email, String password, String role) {
        if (name == null || name.isBlank() || email == null || !email.contains("@"))
            throw new BusinessException("Name and a valid email are required");
        if (password == null || password.length() < 8 || password.length() > 64)
            throw new BusinessException("Password must have 8 to 64 characters");
        if (role == null || !PUBLIC_ROLES.contains(role))
            throw new BusinessException("Role must be DONOR, CHARITY or VOLUNTEER");
        String key = email.trim().toLowerCase();
        if (repository.findByEmail(key).isPresent())
            throw new BusinessException("Email already registered");
        return repository.save(new AppUser(name.trim(), key, encoder.encode(password), role));
    }

    public AppUser authenticate(String email, String password) {
        return repository.findByEmail(email == null ? "" : email.trim().toLowerCase())
                .filter(u -> password != null && encoder.matches(password, u.getPasswordHash()))
                .orElseThrow(() -> new BusinessException("Wrong email or password"));
    }
}

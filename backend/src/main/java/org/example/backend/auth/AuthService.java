package org.example.backend.auth;

import org.example.backend.auth.model.LoginResult;
import org.example.backend.exceptions.EntityNotFoundException;
import org.example.backend.user.UserService;
import org.example.backend.user.model.User;
import org.example.backend.user.model.UserRole;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserService userService, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public User register(User user) {
        if (userService.existsByUsername(user.getUsername())) {
            throw new IllegalArgumentException("Username already in use!");
        }
        if (userService.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException("Email already in use!");
        }
        user.setUserRole(UserRole.USER);
        return userService.addUser(user);
    }

    public LoginResult login(String identifier, String password) throws EntityNotFoundException {
        User user;
        try {
            user = findUser(identifier);
        } catch (EntityNotFoundException e) {
            throw new BadCredentialsException("Invalid username or password");
        }
        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid username or password");
        }
        return new LoginResult(user.getId(), jwtService.generateToken(user));
    }

    private User findUser(String identifier) throws EntityNotFoundException {
        return identifier.contains("@")
                ? userService.loadUserByEmail(identifier)
                : userService.loadUserByUsername(identifier);
    }
}

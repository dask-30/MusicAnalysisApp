package org.example.backend.user;

import java.util.Optional;
import org.example.backend.exceptions.EntityNotFoundException;
import org.example.backend.user.model.User;
import org.example.backend.utils.security.Ownership;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder encoder;

    public UserService(UserRepository userRepository, PasswordEncoder encoder) {
        this.userRepository = userRepository;
        this.encoder = encoder;
    }

    public User getUser(Long id) {
        Ownership.checkOwnership(id);
        return userRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("User not found!"));
    }

    public User addUser(User user) {
        checkUniqueConstraints(user);

        user.setPasswordHash(encoder.encode(user.getPasswordHash()));

        return userRepository.save(user);
    }

    public void deleteUser(Long id) {
        Ownership.checkOwnership(id);

        Optional<User> user1 = userRepository.findById(id);

        if (user1.isEmpty()) {
            throw new EntityNotFoundException("User not found!");
        }

        userRepository.delete(user1.get());
    }

    public User loadUserByEmail(String email) throws EntityNotFoundException {
        return userRepository
                .findByEmail(email)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + email));
    }

    public User loadUserByUsername(String username) throws EntityNotFoundException {
        return userRepository
                .findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + username));
    }

    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    private void checkUniqueConstraints(User user) {
        Optional<User> user1 = userRepository.findByEmail(user.getEmail());

        String errors = "";

        if (user1.isPresent() && !user1.get().getId().equals(user.getId())) {
            errors += "Email already in use!\n";
        }

        Optional<User> user2 = userRepository.findByUsername(user.getUsername());

        if (user2.isPresent() && !user2.get().getId().equals(user.getId())) {
            errors = "Username already in use!";
        }

        if (!errors.isEmpty()) {
            throw new IllegalArgumentException(errors);
        }
    }

    @Transactional
    public void changePassword(Long id, String oldPassword, String newPassword) {
        User user = getUser(id); // includes the ownership check
        if (!encoder.matches(oldPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("Old password is incorrect");
        }
        user.setPasswordHash(encoder.encode(newPassword));
        userRepository.save(user);
    }

    public User loadUserById(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("User not found!"));
    }

    @Transactional
    public User updateProfile(Long id, String username, String email) {
        User user = getUser(id); // includes the ownership check

        User probe = new User(); // check before changing the managed entity
        probe.setId(id);
        probe.setUsername(username);
        probe.setEmail(email);
        checkUniqueConstraints(probe);

        user.setUsername(username);
        user.setEmail(email);
        return user;
    }
}

package org.example.backend.user;

import java.util.Optional;
import org.example.backend.exceptions.EntityNotFoundException;
import org.example.backend.user.model.User;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder encoder;

    public UserService(UserRepository userRepository, PasswordEncoder encoder) {
        this.userRepository = userRepository;
        this.encoder = encoder;
    }

    public Page<User> getUsers(int pageNumber, int pageSize) {
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        return userRepository.findAll(pageable);
    }

    public User getUser(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("User not found!"));
    }

    public User getUser(String email) {
        return userRepository.findByEmail(email).orElseThrow(() -> new EntityNotFoundException("User not found!"));
    }

    public User getUserByUsername(String username) {
        return userRepository
                .findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("User not found!"));
    }

    public User addUser(User user) {
        checkUniqueConstraints(user);

        user.setPasswordHash(encoder.encode(user.getPasswordHash()));

        return userRepository.save(user);
    }

    public User updateUser(Long id, User user) {
        Optional<User> user1 = userRepository.findById(id);

        if (user1.isEmpty()) {
            throw new EntityNotFoundException("User not found!");
        }

        user.setId(user1.get().getId());
        user.setCreatedAt(user1.get().getCreatedAt());
        user.setPasswordHash(user1.get().getPasswordHash());

        checkUniqueConstraints(user);

        return userRepository.save(user);
    }

    public void deleteUser(Long id) {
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
            throw new DataIntegrityViolationException(errors);
        }
    }
}

package com.example.altastore.service;

import com.example.altastore.entity.User;
import com.example.altastore.repository.UserRepository;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User register(User user, String password) {
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException("ამ ელფოსტით მომხმარებელი უკვე არსებობს.");
        }

        user.setBalance(new java.math.BigDecimal("1000.00"));
        user.setPasswordHash(BCrypt.hashpw(password, BCrypt.gensalt()));
        return userRepository.save(user);
    }

    public User login(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("მომხმარებელი ვერ მოიძებნა."));

        if (!BCrypt.checkpw(password, user.getPasswordHash())) {
            throw new IllegalArgumentException("პაროლი არასწორია.");
        }

        if (!Boolean.TRUE.equals(user.getIsActive())) {
            throw new IllegalArgumentException("მომხმარებელი გაუქმებულია.");
        }

        return user;
    }
}

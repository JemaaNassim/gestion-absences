package com.nassim.abcence;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public User addUser(String username, String password, Role role, Professeur prof) {
        User user = User.builder()
                .username(username) // ✅ ici
                .password(passwordEncoder.encode(password)) // hash du mot de passe
                .role(role)
                .professeur(prof)
                .build();
        return userRepository.save(user);
    }
}


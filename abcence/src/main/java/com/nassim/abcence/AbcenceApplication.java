package com.nassim.abcence;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.boot.CommandLineRunner;
import org.springframework.beans.factory.annotation.Autowired;

@SpringBootApplication
public class AbcenceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AbcenceApplication.class, args);
    }

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Bean
    CommandLineRunner createDefaultAdmin() {
        return args -> {
            if (userRepository.count() == 0) { // si aucun utilisateur
                userService.addUser(
                    "jemaanassim480@gmail.com", // email
                    "nassim",         // mot de passe
                    Role.ADMIN,         // rôle
                    null                // pas de professeur lié
                );
                System.out.println("💡 Admin par défaut créé : jemaanassim480@gmail.com / nassim");
            }
        };
    }
}

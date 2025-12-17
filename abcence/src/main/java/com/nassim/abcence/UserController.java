package com.nassim.abcence;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private ProfesseurRepository professeurRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder passwordEncoder;

    // Endpoint de connexion
    @GetMapping("/login")
    public ResponseEntity<?> login(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            if (authHeader == null || !authHeader.startsWith("Basic ")) {
                return ResponseEntity.status(401).body("Header Authorization manquant");
            }
            
            // Décoder le header Basic Auth
            String base64Credentials = authHeader.substring("Basic ".length());
            String credentials = new String(java.util.Base64.getDecoder().decode(base64Credentials));
            String[] parts = credentials.split(":", 2);
            String username = parts[0];
            String password = parts[1];

            System.out.println("Tentative login: " + username); // Debug

            // Chercher l'utilisateur
            User user = userRepository.findByUsername(username).orElse(null);
            if (user == null) {
                System.out.println("Utilisateur non trouvé: " + username);
                return ResponseEntity.status(401).body("Utilisateur non trouvé");
            }
            
            if (!passwordEncoder.matches(password, user.getPassword())) {
                System.out.println("Mot de passe incorrect pour: " + username);
                return ResponseEntity.status(401).body("Mot de passe incorrect");
            }

            System.out.println("Login réussi: " + username);
            return ResponseEntity.ok(java.util.Map.of(
                "username", user.getUsername(),
                "role", user.getRole().name()
            ));
        } catch (Exception e) {
            System.out.println("Erreur login: " + e.getMessage());
            return ResponseEntity.status(401).body("Erreur: " + e.getMessage());
        }
    }

    @PostMapping("/add-admin")
    public ResponseEntity<User> addAdmin(@RequestParam String email,
                                         @RequestParam String password) {
        User admin = userService.addUser(email, password, Role.ADMIN, null);
        return ResponseEntity.ok(admin);
    }

    @PostMapping("/add-prof")
    public ResponseEntity<User> addProf(@RequestParam String email,
                                        @RequestParam String password,
                                        @RequestParam String nom,
                                        @RequestParam String prenom) {
        Professeur prof = Professeur.builder()
                .nom(nom)
                .prenom(prenom)
                .build();
        professeurRepository.save(prof);

        User user = userService.addUser(email, password, Role.PROF, prof);
        return ResponseEntity.ok(user);
    }
}

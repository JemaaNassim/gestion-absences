package com.nassim.abcence;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/profs")
@CrossOrigin(origins = "*")
public class ProfesseurController {

    @Autowired
    private ProfesseurRepository professeurRepository;

    @Autowired
    private PresenceRepository presenceRepository;

    @Autowired
    private UserService userService;

    @GetMapping
    public ResponseEntity<List<Professeur>> getAllProfesseurs() {
        return ResponseEntity.ok(professeurRepository.findAll());
    }

    // Ancien endpoint (sans compte utilisateur)
    @PostMapping
    public ResponseEntity<Professeur> createProfesseur(@RequestBody Professeur professeur) {
        return ResponseEntity.ok(professeurRepository.save(professeur));
    }

    // Nouveau endpoint: créer prof + compte utilisateur
    @PostMapping("/with-account")
    public ResponseEntity<?> createProfesseurWithAccount(
            @RequestParam String nom,
            @RequestParam String prenom,
            @RequestParam String username,
            @RequestParam String password) {
        try {
            // Créer le professeur
            Professeur prof = Professeur.builder()
                    .nom(nom)
                    .prenom(prenom)
                    .build();
            professeurRepository.save(prof);

            // Créer le compte utilisateur lié
            User user = userService.addUser(username, password, Role.PROF, prof);

            return ResponseEntity.ok(java.util.Map.of(
                "professeur", prof,
                "username", user.getUsername()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erreur: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProfesseur(@PathVariable Long id) {
        if (!professeurRepository.existsById(id)) return ResponseEntity.notFound().build();

        Professeur professeur = professeurRepository.findById(id).get();
        if (!presenceRepository.findByProfesseur(professeur).isEmpty()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }

        professeurRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}

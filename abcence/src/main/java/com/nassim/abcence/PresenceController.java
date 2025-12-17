package com.nassim.abcence;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/presences")
@CrossOrigin(origins = "*")
public class PresenceController {

    @Autowired
    private PresenceRepository presenceRepository;

    @Autowired
    private ProfesseurRepository professeurRepository;

    // Enregistrer la présence par tranche horaire
  @PostMapping("/{profId}")
public ResponseEntity<?> recordAttendance(
        @PathVariable Long profId,
        @RequestParam String statut,
        @RequestParam String date,
        @RequestParam String heure // heure du créneau
) {
    try {
        // ✅ Validation du statut
        Statut attendanceStatus;
        try {
            attendanceStatus = Statut.valueOf(statut.toUpperCase());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Statut invalide : PRESENT ou ABSENT seulement");
        }

        // ✅ Validation de la date
        LocalDate attendanceDate;
        try {
            attendanceDate = LocalDate.parse(date); // format attendu : YYYY-MM-DD
        } catch (DateTimeParseException e) {
            return ResponseEntity.badRequest().body("Format date invalide. Utilisez YYYY-MM-DD");
        }

        // ✅ Validation et parsing flexible de l'heure
        LocalTime attendanceTime;
try {
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm[:ss]");
    attendanceTime = LocalTime.parse(heure, formatter);
} catch (DateTimeParseException e) {
    return ResponseEntity.badRequest().body("Format heure invalide. Utilisez HH:mm ou HH:mm:ss");
}


// ✅ Vérifier si le professeur existe
Optional<Professeur> professeurOpt = professeurRepository.findById(profId);
if (professeurOpt.isEmpty()) return ResponseEntity.notFound().build();
Professeur professeur = professeurOpt.get();

// ✅ Vérifier doublon pour ce créneau
if (presenceRepository.existsByProfesseurAndDateAndHeure(professeur, attendanceDate, attendanceTime)) {
    return ResponseEntity.badRequest()
    .body("Présence déjà enregistrée pour ce professeur à ce créneau");
}

System.out.println("POST : profId=" + profId + ", date=" + date + ", heure=" + heure + ", statut=" + statut);
        // ✅ Créer et sauvegarder la présence
        Presence presence = Presence.builder()
                .professeur(professeur)
                .date(attendanceDate)
                .heure(attendanceTime)
                .statut(attendanceStatus)
                .build();

        Presence savedPresence = presenceRepository.save(presence);

        return ResponseEntity.ok(savedPresence);

    } catch (Exception e) {
        // ✅ Gestion globale des erreurs
        return ResponseEntity.internalServerError()
                .body("Erreur serveur : " + e.getMessage());
    }
}


    // Récupérer les présences pour un jour donné
    @GetMapping
    public ResponseEntity<?> getAttendanceByDate(@RequestParam String date) {
        LocalDate attendanceDate;
        try {
            attendanceDate = LocalDate.parse(date);
        } catch (DateTimeParseException e) {
            return ResponseEntity.badRequest().body("Format date invalide. YYYY-MM-DD");
        }

        List<Presence> attendances = presenceRepository.findByDate(attendanceDate);
        return ResponseEntity.ok(attendances);
    }

    // Récupérer historique par professeur
    @GetMapping("/prof/{profId}")
    public ResponseEntity<?> getAttendanceHistory(@PathVariable Long profId) {
        Optional<Professeur> professeurOpt = professeurRepository.findById(profId);
        if (professeurOpt.isEmpty()) return ResponseEntity.notFound().build();
        List<Presence> history = presenceRepository.findByProfesseur(professeurOpt.get());
        history.sort((a,b) -> b.getDate().compareTo(a.getDate()));
        return ResponseEntity.ok(history);
    }

    // Supprimer une présence/absence par ID
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePresence(@PathVariable Long id) {
        if (!presenceRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        presenceRepository.deleteById(id);
        return ResponseEntity.ok("Présence supprimée");
    }
}

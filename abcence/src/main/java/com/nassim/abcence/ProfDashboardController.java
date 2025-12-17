package com.nassim.abcence;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/prof/dashboard")
@CrossOrigin("*")
public class ProfDashboardController {

    @Autowired
    private PresenceRepository presenceRepository;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/{userId}")
    public ResponseEntity<?> dashboard(
            @PathVariable Long userId,
            @RequestParam String startDate,
            @RequestParam String endDate
    ) {
        User user = userRepository.findById(userId).orElseThrow();

        if (user.getRole() != Role.PROF)
            return ResponseEntity.status(403).body("Accès refusé");

        List<Presence> presences =
                presenceRepository.findByProfesseurAndDateBetween(
                        user.getProfesseur(),
                        LocalDate.parse(startDate),
                        LocalDate.parse(endDate)
                );

        return ResponseEntity.ok(presences);
    }
}

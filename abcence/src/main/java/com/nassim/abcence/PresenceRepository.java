package com.nassim.abcence;
import java.time.LocalTime;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface PresenceRepository extends JpaRepository<Presence, Long> {
    List<Presence> findByProfesseurAndDateBetween(
    Professeur professeur,
    LocalDate start,
    LocalDate end
);

    List<Presence> findByProfesseur(Professeur professeur);
    List<Presence> findByDate(LocalDate date);
    boolean existsByProfesseurAndDateAndHeure(Professeur professeur, LocalDate date, LocalTime heure);
    List<Presence> findByProfesseurAndDate(Professeur professeur, LocalDate date);
}





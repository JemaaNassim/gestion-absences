package com.nassim.abcence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProfesseurRepository extends JpaRepository<Professeur, Long> {
    Optional<Professeur> findByNomAndPrenom(String nom, String prenom);
    List<Professeur> findByNom(String nom);
    List<Professeur> findByPrenom(String prenom);
    boolean existsByNomAndPrenom(String nom, String prenom);
}





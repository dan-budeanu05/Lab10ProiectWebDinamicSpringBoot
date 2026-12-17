package com.exemplu.repository;

import com.exemplu.entity.Carte;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CarteRepository extends JpaRepository<Carte, String> {

   // List<Carte> findByAutorContainingIgnoreCase(String autor);

}
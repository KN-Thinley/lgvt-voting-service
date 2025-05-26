package com.lgvt.voting_service.dao;

import com.lgvt.voting_service.entity.Election;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ElectionRepository extends JpaRepository<Election, Integer> {
  Optional<Election> findByStatus(Election.Status status);
}

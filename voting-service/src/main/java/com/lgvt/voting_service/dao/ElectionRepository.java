package com.lgvt.voting_service.dao;

import com.lgvt.voting_service.entity.Election;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ElectionRepository extends JpaRepository<Election, Integer> {
}

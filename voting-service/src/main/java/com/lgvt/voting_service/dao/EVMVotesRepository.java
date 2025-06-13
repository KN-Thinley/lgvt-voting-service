package com.lgvt.voting_service.dao;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.lgvt.voting_service.entity.EVMVotes;

public interface EVMVotesRepository extends JpaRepository<EVMVotes, Integer> {
  Optional<EVMVotes> findByElectionIdAndCandidateId(int electionId, int candidateId);
}
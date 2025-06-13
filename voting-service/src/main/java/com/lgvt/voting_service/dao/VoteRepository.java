package com.lgvt.voting_service.dao;

import org.springframework.data.jpa.repository.JpaRepository;

import com.lgvt.voting_service.entity.Vote;
import java.util.List;

public interface VoteRepository extends JpaRepository<Vote, Integer> {
  List<Vote> findByCandidateId(int candidateId);

  List<Vote> findByElectionId(int electionId);

  List<Vote> findByVoterId(int voterId);

  int countByCandidateId(int candidateId);

  boolean existsByElectionIdAndVoterIdAndCandidateType(
      int electionId, int voterId, Vote.CandidateType candidateType);

  boolean existsByVoterId(int voterId);
}

package com.lgvt.voting_service.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.lgvt.voting_service.entity.VoteRecord;

@Repository
public interface VoteRecordRepository extends JpaRepository<VoteRecord, Integer> {

  @Query("SELECT vr.dzongkhagId, SUM(vr.voteCount) " +
      "FROM VoteRecord vr WHERE vr.electionId = :electionId " +
      "GROUP BY vr.dzongkhagId")
  List<Object[]> findTotalVotesByDzongkhag(@Param("electionId") int electionId);

  @Query("SELECT COUNT(DISTINCT vr.voterId) " +
      "FROM VoteRecord vr WHERE vr.electionId = :electionId AND vr.voterId IS NOT NULL")
  long findVoterTurnout(@Param("electionId") int electionId);

  @Query("SELECT vr.candidateId, vr.candidateType, vr.position, SUM(vr.voteCount) " +
      "FROM VoteRecord vr WHERE vr.electionId = :electionId " +
      "GROUP BY vr.candidateId, vr.candidateType, vr.position")
  List<Object[]> findVotesPerCandidateByPosition(@Param("electionId") int electionId);
}

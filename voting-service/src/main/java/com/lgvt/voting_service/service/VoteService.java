package com.lgvt.voting_service.service;

import com.lgvt.voting_service.entity.Vote;
import com.lgvt.voting_service.entity.Vote.CandidateType;
import com.lgvt.voting_service.client.BallotClient;
import com.lgvt.voting_service.client.CandidateClient;
import com.lgvt.voting_service.client.UserClient;
import com.lgvt.voting_service.dao.VoteRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class VoteService {

  private final VoteRepository voteRepository;
  private final CandidateClient candidateClient;
  private final BallotClient ballotClient;
  private final UserClient userClient;

  public VoteService(VoteRepository voteRepository, CandidateClient candidateClient, BallotClient ballotClient,
      UserClient userClient) {
    this.voteRepository = voteRepository;
    this.candidateClient = candidateClient;
    this.ballotClient = ballotClient;
    this.userClient = userClient;

  }

  // public Vote castVote(Vote vote) {

  // // Long longId = Long.valueOf(vote.getCandidateId());
  // // boolean isCandidateExists = candidateClient.isCandidateExists(longId);
  // // boolean isBallotExists = ballotClient.isBallotExists(vote.getBallotId());
  // // boolean isUserExists = userClient.isVoterExists(vote.getVoterId());
  // // if (!isCandidateExists) {
  // // throw new RuntimeException("Candidate not found");
  // // }
  // // if (!isBallotExists) {
  // // throw new RuntimeException("Ballot not found");
  // // }
  // // if (!isUserExists) {
  // // throw new RuntimeException("Voter not found");
  // // }

  // vote.setCreatedAt(LocalDateTime.now());
  // vote.setUpdatedAt(LocalDateTime.now());
  // return voteRepository.save(vote);
  // }

  public List<Vote> castVotes(
      int electionId,
      int voterId,
      Integer ballotId,
      Map<String, Map<String, Object>> votesJson) {

    List<Vote> saved = new ArrayList<>();

    votesJson.forEach((typeStr, candidateInfo) -> {
      CandidateType type = CandidateType.valueOf(typeStr); // GUP, MANGMI …
      int candidateId = ((Number) candidateInfo.get("candidateId")).intValue();
      String dzongkhag = (String) candidateInfo.get("dzongkhag");
      String gewog = (String) candidateInfo.get("gewog");
      String name = (String) candidateInfo.get("name");

      // optional duplicate check
      if (voteRepository.existsByElectionIdAndVoterIdAndCandidateType(
          electionId, voterId, type)) {
        return; // skip duplicate
      }

      Vote vote = new Vote();
      vote.setElectionId(electionId);
      vote.setCandidateId(candidateId);
      vote.setVoterId(voterId);
      vote.setBallotId(ballotId == null ? 0 : ballotId);
      vote.setCandidateType(type);
      vote.setDzongkhag(dzongkhag);
      vote.setGewog(gewog);
      vote.setName(name);
      vote.setCreatedAt(LocalDateTime.now());

      saved.add(voteRepository.save(vote));
    });

    return saved;
  }

  public List<Vote> getAllVotes() {
    return voteRepository.findAll();
  }

  public Optional<Vote> getVoteById(int voteId) {
    return voteRepository.findById(voteId);
  }

  public void deleteVote(int voteId) {
    voteRepository.deleteById(voteId);
  }

  public List<Vote> getVotesByCandidateId(int candidateId) {
    return voteRepository.findByCandidateId(candidateId);
  }

  public List<Vote> getVotesByElectionId(int electionId) {
    return voteRepository.findByElectionId(electionId);
  }

  public List<Vote> getVotesByVoterId(int voterId) {
    return voteRepository.findByVoterId(voterId);
  }

  public int getVoteCountByCandidateId(int candidateId) {
    return voteRepository.countByCandidateId(candidateId);
  }

  public boolean existsByVoterId(int voterId) {
    return voteRepository.existsByVoterId(voterId);
  }
}
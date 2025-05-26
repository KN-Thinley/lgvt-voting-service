package com.lgvt.voting_service.service;

import com.lgvt.voting_service.entity.Vote;
import com.lgvt.voting_service.client.BallotClient;
import com.lgvt.voting_service.client.CandidateClient;
import com.lgvt.voting_service.client.UserClient;
import com.lgvt.voting_service.dao.VoteRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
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

  public Vote castVote(Vote vote) {

    // Long longId = Long.valueOf(vote.getCandidateId());
    // boolean isCandidateExists = candidateClient.isCandidateExists(longId);
    // boolean isBallotExists = ballotClient.isBallotExists(vote.getBallotId());
    // boolean isUserExists = userClient.isVoterExists(vote.getVoterId());
    // if (!isCandidateExists) {
    // throw new RuntimeException("Candidate not found");
    // }
    // if (!isBallotExists) {
    // throw new RuntimeException("Ballot not found");
    // }
    // if (!isUserExists) {
    // throw new RuntimeException("Voter not found");
    // }

    vote.setCreatedAt(LocalDateTime.now());
    vote.setUpdatedAt(LocalDateTime.now());
    return voteRepository.save(vote);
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
}
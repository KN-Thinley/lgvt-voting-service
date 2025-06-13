package com.lgvt.voting_service.service;

import com.lgvt.voting_service.dao.EVMVotesRepository;
import com.lgvt.voting_service.entity.EVMVotes;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EVMVotesService {

  @Autowired
  private EVMVotesRepository evmVotesRepository;

  public List<EVMVotes> getAllEvmVotes() {
    return evmVotesRepository.findAll();
  }

  public Optional<EVMVotes> getEvmVoteById(int id) {
    return evmVotesRepository.findById(id);
  }

  public EVMVotes saveEvmVote(EVMVotes evmVote) {
    return evmVotesRepository.save(evmVote);
  }

  public void deleteEvmVote(int id) {
    evmVotesRepository.deleteById(id);
  }

  public boolean existsByElectionIdAndCandidateId(int electionId, int candidateId) {
    return evmVotesRepository.findByElectionIdAndCandidateId(electionId, candidateId).isPresent();
  }

  public EVMVotes updateEvmVote(int id, EVMVotes updatedVote) {
    return evmVotesRepository.findById(id).map(existing -> {
      existing.setElectionId(updatedVote.getElectionId());
      existing.setCandidateId(updatedVote.getCandidateId());
      existing.setEvmVotes(updatedVote.getEvmVotes());
      existing.setPosition(updatedVote.getPosition());
      return evmVotesRepository.save(existing);
    }).orElseThrow(() -> new RuntimeException("EVM vote not found with id " + id));
  }
}

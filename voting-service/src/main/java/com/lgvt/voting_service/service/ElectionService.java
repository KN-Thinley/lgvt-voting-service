package com.lgvt.voting_service.service;

import com.lgvt.voting_service.entity.Election;
import com.lgvt.voting_service.client.UserClient;
import com.lgvt.voting_service.dao.ElectionRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ElectionService {

  private final ElectionRepository electionRepository;
  private final UserClient userClient;

  public ElectionService(ElectionRepository electionRepository, UserClient userClient) {
    this.electionRepository = electionRepository;
    this.userClient = userClient;
  }

  public Optional<Election> getElectionById(int id) {
    return electionRepository.findById(id);
  }

  public boolean isElectionExists(int id) {
    return electionRepository.existsById(id);
  }

  public List<Election> getAllElections() {
    return electionRepository.findAll();
  }

  public Optional<Election> getActiveElection() {
    return electionRepository.findByStatus(Election.Status.ACTIVE);
  }

  public Election createElection(Election election) {

    boolean isUserExists = userClient.isUserExists(election.getUserId());
    if (!isUserExists) {
      throw new RuntimeException("User not found");
    }

    election.setCreatedAt(java.time.LocalDateTime.now());
    election.setUpdatedAt(java.time.LocalDateTime.now());
    return electionRepository.save(election);
  }

  public Election updateElection(int id, Election updatedElection) {
    return electionRepository.findById(id)
        .map(election -> {
          election.setName(updatedElection.getName());
          election.setStartDate(updatedElection.getStartDate());
          election.setEndDate(updatedElection.getEndDate());
          election.setStatus(updatedElection.getStatus());
          election.setUpdatedAt(java.time.LocalDateTime.now());
          return electionRepository.save(election);
        })
        .orElseThrow(() -> new RuntimeException("Election not found"));
  }

  public void deleteElection(int id) {
    electionRepository.deleteById(id);
  }
}

package com.lgvt.voting_service.controller;

import com.lgvt.voting_service.entity.EVMVotes;
import com.lgvt.voting_service.service.EVMVotesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/voting/evm-votes")

public class EVMVotesController {

  @Autowired
  private EVMVotesService evmVotesService;

  @GetMapping
  public List<EVMVotes> getAllEvmVotes() {
    return evmVotesService.getAllEvmVotes();
  }

  @GetMapping("/{id}")
  public EVMVotes getEvmVoteById(@PathVariable int id) {
    return evmVotesService.getEvmVoteById(id)
        .orElseThrow(() -> new RuntimeException("EVM vote not found with id " + id));
  }

  @PostMapping
  public EVMVotes createEvmVote(@RequestBody EVMVotes evmVote) {
    return evmVotesService.saveEvmVote(evmVote);
  }

  // @PostMapping("/save")
  // public ResponseEntity<String> saveBulkVotes(
  // @RequestBody Map<String, Map<Integer, Integer>> voteData,
  // @RequestParam int electionId) {
  // voteData.forEach((position, candidateMap) -> {
  // candidateMap.forEach((candidateId, voteCount) -> {
  // EVMVotes vote = new EVMVotes();
  // vote.setElectionId(electionId);
  // vote.setCandidateId(candidateId);
  // vote.setEvmVotes(voteCount);
  // vote.setPosition(position);

  // evmVotesService.saveEvmVote(vote);
  // });
  // });

  // return ResponseEntity.ok("Votes saved successfully.");
  // }

  @PostMapping("/save")
  public ResponseEntity<String> saveBulkVotes(
      @RequestBody Map<String, List<Map<String, Object>>> voteData,
      @RequestParam int electionId) {

    int skipped = 0;
    int saved = 0;

    for (Map.Entry<String, List<Map<String, Object>>> entry : voteData.entrySet()) {
      String position = entry.getKey();
      List<Map<String, Object>> candidates = entry.getValue();

      for (Map<String, Object> candidateVote : candidates) {
        int candidateId = (int) candidateVote.get("candidateId");
        int voteCount = (int) candidateVote.get("evmVotes");
        String dzongkhag = (String) candidateVote.get("dzongkhag");
        String gewog = (String) candidateVote.get("gewog");
        String name = (String) candidateVote.get("name");

        boolean exists = evmVotesService.existsByElectionIdAndCandidateId(electionId, candidateId);
        if (exists) {
          skipped++;
          continue;
        }

        EVMVotes vote = new EVMVotes();
        vote.setElectionId(electionId);
        vote.setCandidateId(candidateId);
        vote.setEvmVotes(voteCount);
        vote.setPosition(position);
        vote.setDzongkhag(dzongkhag);
        vote.setGewog(gewog);
        vote.setName(name);

        evmVotesService.saveEvmVote(vote);
        saved++;
      }
    }

    return ResponseEntity.ok("Votes saved: " + saved + ", Skipped duplicates: " + skipped);
  }

  @PutMapping("/{id}")
  public EVMVotes updateEvmVote(@PathVariable int id, @RequestBody EVMVotes updatedVote) {
    return evmVotesService.updateEvmVote(id, updatedVote);
  }

  @DeleteMapping("/{id}")
  public void deleteEvmVote(@PathVariable int id) {
    evmVotesService.deleteEvmVote(id);
  }
}

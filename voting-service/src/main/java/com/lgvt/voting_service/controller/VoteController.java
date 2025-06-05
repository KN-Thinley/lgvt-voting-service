package com.lgvt.voting_service.controller;

import com.lgvt.voting_service.entity.Vote;
import com.lgvt.voting_service.service.VoteService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/voting/vote")
public class VoteController {

  private final VoteService voteService;

  public VoteController(VoteService voteService) {
    this.voteService = voteService;
  }

  @PostMapping
  public ResponseEntity<Vote> castVote(@RequestBody Vote vote) {

    Vote savedVote = voteService.castVote(vote);
    return ResponseEntity.ok(savedVote);
  }

  @GetMapping
  public ResponseEntity<List<Vote>> getAllVotes() {
    return ResponseEntity.ok(voteService.getAllVotes());
  }

  @GetMapping("/{id}")
  public ResponseEntity<Vote> getVoteById(@PathVariable int id) {
    return voteService.getVoteById(id)
        .map(ResponseEntity::ok)
        .orElse(ResponseEntity.notFound().build());
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteVote(@PathVariable int id) {
    voteService.deleteVote(id);
    return ResponseEntity.noContent().build();
  }

  @GetMapping("/candidate/{candidateId}")
  public ResponseEntity<List<Vote>> getVotesByCandidateId(@PathVariable int candidateId) {
    return ResponseEntity.ok(voteService.getVotesByCandidateId(candidateId));
  }

  @GetMapping("/election/{electionId}")
  public ResponseEntity<List<Vote>> getVotesByElectionId(@PathVariable int electionId) {
    return ResponseEntity.ok(voteService.getVotesByElectionId(electionId));
  }

  @GetMapping("/voter/{voterId}")
  public ResponseEntity<List<Vote>> getVotesByVoterId(@PathVariable int voterId) {
    return ResponseEntity.ok(voteService.getVotesByVoterId(voterId));
  }

}
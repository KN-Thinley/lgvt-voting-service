package com.lgvt.voting_service.controller;

import com.lgvt.voting_service.entity.Election;
import com.lgvt.voting_service.service.ElectionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/voting")
public class ElectionController {

  private final ElectionService electionService;

  public ElectionController(ElectionService electionService) {
    this.electionService = electionService;
  }

  @GetMapping("/active")
  public ResponseEntity<Election> getActiveElection() {
    return electionService.getActiveElection()
        .map(ResponseEntity::ok)
        .orElse(ResponseEntity.notFound().build());
  }

  @GetMapping("/get/{id}")
  public ResponseEntity<Election> getElectionById(@PathVariable int id) {
    Optional<Election> election = electionService.getElectionById(id);
    return election.map(ResponseEntity::ok)
        .orElse(ResponseEntity.notFound().build());
  }

  @GetMapping("/get/all")
  public ResponseEntity<Iterable<Election>> getAllElections() {
    return ResponseEntity.ok(electionService.getAllElections());
  }

  @PostMapping("/create")
  public ResponseEntity<Election> createElection(@RequestBody Election election) {
    System.out.println("create election controller");
    return ResponseEntity.ok(electionService.createElection(election));
  }

  @PutMapping("/update/{id}")
  public ResponseEntity<Election> updateElection(@PathVariable int id, @RequestBody Election election) {
    return ResponseEntity.ok(electionService.updateElection(id, election));
  }

  @DeleteMapping("/delete/{id}")
  public ResponseEntity<Void> deleteElection(@PathVariable int id) {
    electionService.deleteElection(id);
    return ResponseEntity.noContent().build();
  }

  @GetMapping("/exists/{id}")
  public ResponseEntity<Boolean> isElectionExists(@PathVariable int id) {
    boolean exists = electionService.isElectionExists(id);
    return ResponseEntity.ok(exists);
  }
}

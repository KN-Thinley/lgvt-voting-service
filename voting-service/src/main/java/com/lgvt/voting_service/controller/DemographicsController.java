package com.lgvt.voting_service.controller;

import com.lgvt.voting_service.service.DemographicsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/voting/demographics")
@RequiredArgsConstructor
public class DemographicsController {

  private final DemographicsService service;

  @GetMapping("/candidate-votes")
  public List<Map<String, Object>> candidateVotes(@RequestParam int electionId,
      @RequestParam String dzongkhag,
      @RequestParam String gewog) {
    return service.getCandidateVotes(electionId, dzongkhag, gewog);
  }

  @GetMapping("/all-candidate-votes")
  public List<Map<String, Object>> allCandidateVotes(@RequestParam int electionId) {
    return service.getAllCandidateVotes(electionId);
  }

}

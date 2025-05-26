package com.lgvt.voting_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "CANDIDATE-SERVICE")
public interface CandidateClient {
  @GetMapping("/api/candidate/exists/{id}")
  boolean isCandidateExists(@PathVariable("id") Long id);
}

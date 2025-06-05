package com.lgvt.voting_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "BALLOT-SERVICE")
public interface BallotClient {

  @GetMapping("/api/ballot/exists/{id}")
  boolean isBallotExists(@PathVariable("id") int id);

}

package com.lgvt.voting_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "USER-SERVICE")
public interface UserClient {
  @GetMapping("/api/auth/userexists/{id}")
  boolean isUserExists(@PathVariable("id") int id);

  @GetMapping("/api/auth/exists/{id}")
  boolean isVoterExists(@PathVariable("id") int id);
}

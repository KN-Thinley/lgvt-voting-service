package com.lgvt.voting_service.dto;

import com.lgvt.voting_service.entity.Vote.CandidateType;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CandidateVoteSummary {
  private int candidateId;
  private CandidateType candidateType;
  private String position;
  private long totalVotes;
}

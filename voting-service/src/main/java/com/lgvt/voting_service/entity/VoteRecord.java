package com.lgvt.voting_service.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "vote_record")
@Data
public class VoteRecord {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private int id;

  private int electionId;
  private int candidateId;

  @Enumerated(EnumType.STRING)
  private CandidateType candidateType;

  private String position; // Optional if candidateType is enough

  private int dzongkhagId; // Foreign key or identifier
  private int gewogId; // Optional: more granularity

  private Integer voterId; // Nullable: null for EVM, filled for Ballot
  private int voteCount; // Usually 1 for ballot, >1 for EVM

  @Enumerated(EnumType.STRING)
  private VotingMethod method; // Enum: EVM or BALLOT

  private LocalDateTime createdAt;
}

enum VotingMethod {
  EVM, BALLOT
}

enum CandidateType {
  GUP, MANGMI, TSHOGPA, THROMPOEN
}

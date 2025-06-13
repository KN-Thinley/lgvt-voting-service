package com.lgvt.voting_service.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "evm_vote")
public class EVMVotes {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private int id;

  private int electionId;
  private int candidateId;
  private String dzongkhag;
  private String gewog;
  private String name; // Candidate's name

  private int evmVotes; // Total number of votes this candidate got from EVM
  private String position;
}

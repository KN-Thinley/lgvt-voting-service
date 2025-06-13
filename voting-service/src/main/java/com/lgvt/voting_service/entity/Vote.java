package com.lgvt.voting_service.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "vote")
public class Vote {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private int voteId;

  private int electionId;
  private int candidateId;
  private int voterId;
  private int ballotId;
  private String dzongkhag;
  private String gewog;
  private String name;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;

  @Enumerated(EnumType.STRING)
  private CandidateType candidateType;

  public enum CandidateType {
    GUP,
    MANGMI,
    TSHOGPA,
    THROMPON
  }

}

package com.lgvt.voting_service.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "election")
public class Election {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long electionId;

  private String name;
  private LocalDateTime startDate;
  private LocalDateTime endDate;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
  private Integer year;

  @Enumerated(EnumType.STRING)
  private Status status;

  private int userId;

  public enum Status {
    COMPLETED,
    ACTIVE,
    SCHEDULED
  }
}

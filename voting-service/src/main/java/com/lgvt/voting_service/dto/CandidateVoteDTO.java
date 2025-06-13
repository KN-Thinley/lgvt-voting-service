package com.lgvt.voting_service.dto;

public class CandidateVoteDTO {

  private final Integer candidateId;
  private final String position; // candidate_type / position
  private final String candidateName;
  private final String dzongkhag;
  private final String gewog;
  private final Long ballotVotes;
  private final Long evmVotes;
  private final Long totalVotes;

  public CandidateVoteDTO(Integer candidateId,
      String position,
      String candidateName,
      String dzongkhag,
      String gewog,
      Long ballotVotes,
      Long evmVotes,
      Long totalVotes) {
    this.candidateId = candidateId;
    this.position = position;
    this.candidateName = candidateName;
    this.dzongkhag = dzongkhag;
    this.gewog = gewog;
    this.ballotVotes = ballotVotes;
    this.evmVotes = evmVotes;
    this.totalVotes = totalVotes;
  }

  /* getters only — no setters needed */
  public Integer getCandidateId() {
    return candidateId;
  }

  public String getPosition() {
    return position;
  }

  public String getCandidateName() {
    return candidateName;
  }

  public String getDzongkhag() {
    return dzongkhag;
  }

  public String getGewog() {
    return gewog;
  }

  public Long getBallotVotes() {
    return ballotVotes;
  }

  public Long getEvmVotes() {
    return evmVotes;
  }

  public Long getTotalVotes() {
    return totalVotes;
  }
}

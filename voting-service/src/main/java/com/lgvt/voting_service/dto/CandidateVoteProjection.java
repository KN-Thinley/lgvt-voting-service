package com.lgvt.voting_service.dto;

public interface CandidateVoteProjection {
  Integer getCandidateId(); // from res.candidate_id

  String getPosition(); // from res.candidate_type (CAST AS text)

  String getCandidateName(); // from res.name

  String getDzongkhag(); // from res.dzongkhag

  String getGewog(); // from res.gewog

  Long getBallotVotes(); // from SUM(...)

  Long getEvmVotes(); // from SUM(...)

  Long getTotalVotes(); // from SUM(...)
}

package com.lgvt.voting_service.service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.lgvt.voting_service.dao.VoteRecordRepository;
import com.lgvt.voting_service.dto.CandidateVoteSummary;
import com.lgvt.voting_service.entity.Vote.CandidateType;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class VoteDemographicsService {

  private final VoteRecordRepository voteRecordRepository;

  public Map<Integer, Long> getTotalVotesByDzongkhag(int electionId) {
    List<Object[]> results = voteRecordRepository.findTotalVotesByDzongkhag(electionId);
    return results.stream()
        .collect(Collectors.toMap(
            row -> (Integer) row[0], // dzongkhagId
            row -> (Long) row[1] // total votes
        ));
  }

  public long getVoterTurnout(int electionId) {
    return voteRecordRepository.findVoterTurnout(electionId);
  }

  public List<CandidateVoteSummary> getVotesPerCandidateByPosition(int electionId) {
    List<Object[]> results = voteRecordRepository.findVotesPerCandidateByPosition(electionId);
    return results.stream()
        .map(row -> new CandidateVoteSummary(
            (Integer) row[0],
            (CandidateType) row[1],
            (String) row[2],
            (Long) row[3]))
        .toList();
  }
}

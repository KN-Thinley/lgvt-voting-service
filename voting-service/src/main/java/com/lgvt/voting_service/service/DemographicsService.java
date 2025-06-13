package com.lgvt.voting_service.service;

import com.lgvt.voting_service.dao.DemographicsRepository;
import com.lgvt.voting_service.dto.CandidateVoteDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class DemographicsService {

  private final DemographicsRepository repo;

  public List<Map<String, Object>> getCandidateVotes(int electionId,
      String dzongkhag,
      String gewog) {

    dzongkhag = dzongkhag.trim();
    gewog = gewog.trim();

    List<Object[]> raw = repo.getCandidateVoteResults(electionId, dzongkhag, gewog);

    List<CandidateVoteDTO> dtos = raw.stream()
        .map(r -> new CandidateVoteDTO(
            ((Number) r[0]).intValue(), // candidateId
            (String) r[1], // position
            (String) r[2], // name
            (String) r[3], // dzongkhag
            (String) r[4], // gewog
            ((Number) r[5]).longValue(), // ballotVotes
            ((Number) r[6]).longValue(), // evmVotes
            ((Number) r[7]).longValue())) // totalVotes
        .toList();

    List<Map<String, Object>> response = new ArrayList<>();
    for (CandidateVoteDTO d : dtos) {
      Map<String, Object> m = new LinkedHashMap<>();
      m.put("candidateId", d.getCandidateId());
      m.put("position", d.getPosition());
      m.put("name", d.getCandidateName());
      m.put("dzongkhag", d.getDzongkhag());
      m.put("gewog", d.getGewog());
      m.put("ballotVotes", d.getBallotVotes());
      m.put("evmVotes", d.getEvmVotes());
      m.put("totalVotes", d.getTotalVotes());
      response.add(m);
    }
    return response; // ❗ now you actually return the list
  }

  public List<Map<String, Object>> getAllCandidateVotes(int electionId) {
    List<Object[]> raw = repo.getAllCandidateVoteResults(electionId);

    return raw.stream()
        .map(r -> {
          Map<String, Object> m = new LinkedHashMap<>();
          m.put("candidateId", ((Number) r[0]).intValue());
          m.put("position", r[1]);
          m.put("name", r[2]);
          m.put("dzongkhag", r[3]);
          m.put("gewog", r[4]);
          m.put("ballotVotes", ((Number) r[5]).longValue());
          m.put("evmVotes", ((Number) r[6]).longValue());
          m.put("totalVotes", ((Number) r[7]).longValue());
          return m;
        })
        .toList();
  }

}

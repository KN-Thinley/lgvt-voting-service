package com.lgvt.voting_service.dao;

import com.lgvt.voting_service.entity.Vote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DemographicsRepository extends JpaRepository<Vote, Integer> {

    @Query(value = """
            SELECT
                res.candidate_id,                      -- 0
                res.candidate_type,                    -- 1
                res.name,                              -- 2
                res.dzongkhag,                         -- 3
                res.gewog,                             -- 4
                SUM(res.ballot_votes),                 -- 5
                SUM(res.evm_votes),                    -- 6
                SUM(res.ballot_votes + res.evm_votes)  -- 7
            FROM (
                /* ballot votes (one row = one vote) */
                SELECT
                    v.candidate_id,
                    CAST(v.candidate_type AS text) AS candidate_type,
                    v.name,
                    v.dzongkhag,
                    v.gewog,
                    1  AS ballot_votes,
                    0  AS evm_votes
                FROM vote v
                WHERE v.election_id = :electionId
                  AND v.dzongkhag   = :dzongkhag
                  AND v.gewog       = :gewog

                UNION ALL

                /* EVM votes (aggregated count already stored) */
                SELECT
                    e.candidate_id,
                    e.position            AS candidate_type,
                    e.name,
                    e.dzongkhag,
                    e.gewog,
                    0            AS ballot_votes,
                    e.evm_votes  AS evm_votes
                FROM evm_vote e
                WHERE e.election_id = :electionId
                  AND e.dzongkhag   = :dzongkhag
                  AND e.gewog       = :gewog
            ) res
            GROUP BY res.candidate_id,
                     res.candidate_type,
                     res.name,
                     res.dzongkhag,
                     res.gewog
            """, nativeQuery = true)
    List<Object[]> getCandidateVoteResults(@Param("electionId") int electionId,
            @Param("dzongkhag") String dzongkhag,
            @Param("gewog") String gewog);

    @Query(value = """
            SELECT
                res.candidate_id,
                res.candidate_type,
                res.name,
                res.dzongkhag,
                res.gewog,
                SUM(res.ballot_votes),
                SUM(res.evm_votes),
                SUM(res.ballot_votes + res.evm_votes)
            FROM (
                SELECT
                    v.candidate_id,
                    CAST(v.candidate_type AS text) AS candidate_type,
                    v.name,
                    v.dzongkhag,
                    v.gewog,
                    1  AS ballot_votes,
                    0  AS evm_votes
                FROM vote v
                WHERE v.election_id = :electionId

                UNION ALL

                SELECT
                    e.candidate_id,
                    e.position AS candidate_type,
                    e.name,
                    e.dzongkhag,
                    e.gewog,
                    0 AS ballot_votes,
                    e.evm_votes AS evm_votes
                FROM evm_vote e
                WHERE e.election_id = :electionId
            ) res
            GROUP BY res.candidate_id, res.candidate_type, res.name, res.dzongkhag, res.gewog
            """, nativeQuery = true)
    List<Object[]> getAllCandidateVoteResults(@Param("electionId") int electionId);
}

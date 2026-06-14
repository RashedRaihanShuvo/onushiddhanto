package com.onushiddhanto.service;

import com.onushiddhanto.dto.request.AddProblemToContestRequest;
import com.onushiddhanto.dto.request.CreateContestRequest;
import com.onushiddhanto.dto.response.ContestDetailResponse;
import com.onushiddhanto.dto.response.ContestParticipationStatusResponse;
import com.onushiddhanto.dto.response.ContestResponse;
import com.onushiddhanto.dto.response.ContestStatsResponse;
import com.onushiddhanto.enums.ContestStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface ContestService {

    // ── Admin operations ──────────────────────────────────────────────────────

    ContestResponse createContest(CreateContestRequest request, String adminEmail);

    ContestResponse updateContest(UUID contestId, CreateContestRequest request);

    ContestDetailResponse addProblem(UUID contestId, AddProblemToContestRequest request);

    void removeProblem(UUID contestId, UUID problemId);

    ContestResponse scheduleContest(UUID contestId);

    ContestResponse cancelContest(UUID contestId);

    // ── Public browsing ───────────────────────────────────────────────────────

    /**
     * Lists contests filtered by status.
     *
     * <p>Pass {@code null} to return all publicly visible contests
     * (SCHEDULED, LIVE, ENDED, RATED). DRAFT contests are excluded unless the
     * caller is an admin (enforced at the controller level).</p>
     */
    Page<ContestResponse> listContests(ContestStatus statusFilter, Pageable pageable);

    ContestDetailResponse getContestDetail(UUID contestId, String currentUserEmail, boolean isAdmin);

    List<ContestDetailResponse.ContestProblemInfo> getContestProblems(UUID contestId, boolean isAdmin);

    List<ContestResponse> getUpcomingContests();

    // ── Student participation ─────────────────────────────────────────────────

    void registerForContest(UUID contestId, String studentEmail);

    ContestParticipationStatusResponse getMyStatus(UUID contestId, String studentEmail);

    // ── Stats (admin / post-contest) ──────────────────────────────────────────

    ContestStatsResponse getContestStats(UUID contestId);
}

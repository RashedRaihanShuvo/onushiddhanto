package com.onushiddhanto.service;

import com.onushiddhanto.dto.request.ContestSubmissionRequest;
import com.onushiddhanto.dto.request.PracticeSubmissionRequest;
import com.onushiddhanto.dto.response.SubmissionResponse;
import com.onushiddhanto.dto.response.SubmissionStatsResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface SubmissionService {

    SubmissionResponse submitPractice(PracticeSubmissionRequest request, String studentEmail);

    SubmissionResponse submitContest(ContestSubmissionRequest request, UUID contestId, String studentEmail);

    Page<SubmissionResponse> getMySubmissions(String studentEmail, Pageable pageable);

    SubmissionStatsResponse getMyStats(String studentEmail);

    List<SubmissionResponse> getSubmissionsForProblem(UUID problemId, String studentEmail);
}

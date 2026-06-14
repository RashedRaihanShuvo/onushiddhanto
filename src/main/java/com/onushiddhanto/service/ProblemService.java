package com.onushiddhanto.service;

import com.onushiddhanto.dto.request.CreateProblemRequest;
import com.onushiddhanto.dto.request.UpdateProblemRequest;
import com.onushiddhanto.dto.response.ProblemDetailResponse;
import com.onushiddhanto.dto.response.ProblemResponse;
import com.onushiddhanto.dto.response.ProblemSummaryResponse;
import com.onushiddhanto.enums.Category;
import com.onushiddhanto.enums.Difficulty;
import com.onushiddhanto.enums.ProblemStatus;
import com.onushiddhanto.enums.ProblemType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface ProblemService {

    ProblemDetailResponse createProblem(CreateProblemRequest request, String creatorEmail);

    ProblemDetailResponse updateProblem(UUID id, UpdateProblemRequest request, String editorEmail);

    void deleteProblem(UUID id, String editorEmail);

    ProblemDetailResponse publishProblem(UUID id);

    Page<ProblemSummaryResponse> listProblems(
            Category category,
            Difficulty difficulty,
            ProblemType problemType,
            ProblemStatus statusFilter,
            Pageable pageable,
            String currentUserEmail,
            boolean privilegedView
    );

    /** Returns problem detail without correctAnswer — for STUDENT / anonymous view. */
    ProblemResponse getProblemForUser(UUID id, String currentUserEmail);

    /** Returns full detail including correctAnswer and status — for ADMIN / PROBLEM_SETTER. */
    ProblemDetailResponse getProblemForAdmin(UUID id);

    /** Returns a single random PUBLISHED problem matched to the student's rating range. */
    ProblemResponse getRandomProblem(String studentEmail);
}

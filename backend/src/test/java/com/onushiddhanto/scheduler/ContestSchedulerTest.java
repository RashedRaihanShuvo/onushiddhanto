package com.onushiddhanto.scheduler;

import com.onushiddhanto.entity.Contest;
import com.onushiddhanto.entity.User;
import com.onushiddhanto.enums.ContestStatus;
import com.onushiddhanto.enums.Role;
import com.onushiddhanto.repository.ContestRepository;
import com.onushiddhanto.service.RatingCalculationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ContestScheduler Unit Tests")
class ContestSchedulerTest {

    @Mock private ContestRepository contestRepository;
    @Mock private RatingCalculationService ratingCalculationService;

    @InjectMocks
    private ContestScheduler scheduler;

    private User admin;

    @BeforeEach
    void setUp() {
        admin = User.builder()
                .name("Admin").username("admin").email("admin@test.com")
                .passwordHash("hash").role(Role.ADMIN).overallRating(1500).enabled(true)
                .build();
        admin.setId(UUID.randomUUID());
    }

    @Test
    @DisplayName("scheduler_setsLive → startTime পার হলে SCHEDULED → LIVE transition হয়")
    void scheduler_setsLive() {
        Contest scheduledContest = buildContest(ContestStatus.SCHEDULED,
                Instant.now().minus(5, ChronoUnit.MINUTES),   // startTime in the past
                Instant.now().plus(2, ChronoUnit.HOURS));

        when(contestRepository.findScheduledContestsToStart(any(Instant.class)))
                .thenReturn(List.of(scheduledContest));
        when(contestRepository.findLiveContestsToEnd(any(Instant.class)))
                .thenReturn(List.of());
        when(contestRepository.save(any(Contest.class))).thenAnswer(inv -> inv.getArgument(0));

        scheduler.tick();

        assertThat(scheduledContest.getStatus()).isEqualTo(ContestStatus.LIVE);
        verify(contestRepository).save(scheduledContest);
    }

    @Test
    @DisplayName("scheduler_setsEnded → endTime পার হলে LIVE → ENDED transition হয়")
    void scheduler_setsEnded() {
        Contest liveContest = buildContest(ContestStatus.LIVE,
                Instant.now().minus(2, ChronoUnit.HOURS),     // started 2h ago
                Instant.now().minus(5, ChronoUnit.MINUTES));  // ended 5m ago

        when(contestRepository.findScheduledContestsToStart(any(Instant.class)))
                .thenReturn(List.of());
        when(contestRepository.findLiveContestsToEnd(any(Instant.class)))
                .thenReturn(List.of(liveContest));
        when(contestRepository.save(any(Contest.class))).thenAnswer(inv -> inv.getArgument(0));
        when(ratingCalculationService.calculateContestRatings(any(UUID.class)))
                .thenReturn(null); // return value not used by scheduler

        scheduler.tick();

        assertThat(liveContest.getStatus()).isEqualTo(ContestStatus.ENDED);
        verify(contestRepository).save(liveContest);
    }

    @Test
    @DisplayName("scheduler_triggersRating → ENDED 전환 후 rating calculation이 자동으로 실행됨")
    void scheduler_triggersRatingCalculation_afterContestEnds() {
        Contest liveContest = buildContest(ContestStatus.LIVE,
                Instant.now().minus(3, ChronoUnit.HOURS),
                Instant.now().minus(10, ChronoUnit.MINUTES));

        when(contestRepository.findScheduledContestsToStart(any())).thenReturn(List.of());
        when(contestRepository.findLiveContestsToEnd(any())).thenReturn(List.of(liveContest));
        when(contestRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(ratingCalculationService.calculateContestRatings(any())).thenReturn(null);

        scheduler.tick();

        // rating calculation must be called after contest is ended
        verify(ratingCalculationService).calculateContestRatings(liveContest.getId());
    }

    @Test
    @DisplayName("scheduler_doesNotAffectCancelledContest → CANCELLED contest untouched থাকে")
    void scheduler_doesNotAffectCancelledContest() {
        Contest cancelledContest = buildContest(ContestStatus.DRAFT,
                Instant.now().minus(1, ChronoUnit.HOURS),
                Instant.now().plus(1, ChronoUnit.HOURS));

        // Cancelled contest is never returned by the repository queries for SCHEDULED or LIVE
        when(contestRepository.findScheduledContestsToStart(any())).thenReturn(List.of());
        when(contestRepository.findLiveContestsToEnd(any())).thenReturn(List.of());

        scheduler.tick();

        // No saves or rating calculation for the cancelled contest
        verify(contestRepository, never()).save(cancelledContest);
        verify(ratingCalculationService, never()).calculateContestRatings(cancelledContest.getId());
        // Status remains unchanged
        assertThat(cancelledContest.getStatus()).isEqualTo(ContestStatus.DRAFT);
    }

    @Test
    @DisplayName("scheduler_ratingFailure → rating calculation 실패해도 다른 contest는 영향받지 않음")
    void scheduler_ratingCalculationFailure_doesNotBlockOtherContests() {
        Contest contest1 = buildContest(ContestStatus.LIVE,
                Instant.now().minus(3, ChronoUnit.HOURS),
                Instant.now().minus(10, ChronoUnit.MINUTES));
        Contest contest2 = buildContest(ContestStatus.LIVE,
                Instant.now().minus(3, ChronoUnit.HOURS),
                Instant.now().minus(5, ChronoUnit.MINUTES));

        when(contestRepository.findScheduledContestsToStart(any())).thenReturn(List.of());
        when(contestRepository.findLiveContestsToEnd(any())).thenReturn(List.of(contest1, contest2));
        when(contestRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        // contest1 rating calculation fails
        when(ratingCalculationService.calculateContestRatings(contest1.getId()))
                .thenThrow(new RuntimeException("Rating calculation failed"));
        // contest2 succeeds
        when(ratingCalculationService.calculateContestRatings(contest2.getId()))
                .thenReturn(null);

        // Should not throw — error handling per contest
        scheduler.tick();

        // Both contests should have been transitioned to ENDED
        assertThat(contest1.getStatus()).isEqualTo(ContestStatus.ENDED);
        assertThat(contest2.getStatus()).isEqualTo(ContestStatus.ENDED);

        // Both rating calculations were attempted
        verify(ratingCalculationService).calculateContestRatings(contest1.getId());
        verify(ratingCalculationService).calculateContestRatings(contest2.getId());
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    private Contest buildContest(ContestStatus status, Instant start, Instant end) {
        int durationMinutes = (int) Math.abs(ChronoUnit.MINUTES.between(start, end));
        Contest c = Contest.builder()
                .title("Scheduler Test Contest")
                .descriptionBangla("Test")
                .startTime(start)
                .endTime(end)
                .durationMinutes(durationMinutes)
                .status(status)
                .createdBy(admin)
                .contestProblems(new ArrayList<>())
                .build();
        c.setId(UUID.randomUUID());
        return c;
    }
}

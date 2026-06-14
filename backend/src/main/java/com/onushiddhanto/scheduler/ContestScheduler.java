package com.onushiddhanto.scheduler;

import com.onushiddhanto.entity.Contest;
import com.onushiddhanto.enums.ContestStatus;
import com.onushiddhanto.repository.ContestRepository;
import com.onushiddhanto.service.RatingCalculationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

/**
 * Drives the contest lifecycle automatically every minute.
 *
 * <p>Transitions handled:
 * <ol>
 *   <li>SCHEDULED → LIVE  when {@code startTime <= now}</li>
 *   <li>LIVE → ENDED      when {@code endTime <= now}</li>
 *   <li>ENDED → RATED     by calling the rating engine for every newly-ended contest</li>
 * </ol>
 *
 * <p>Each transition is wrapped in its own try/catch so a single contest failure
 * never blocks the others in the same tick.</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ContestScheduler {

    private final ContestRepository contestRepository;
    private final RatingCalculationService ratingCalculationService;

    @Scheduled(fixedDelay = 60_000)
    @Transactional
    public void tick() {
        Instant now = Instant.now();

        activateScheduledContests(now);
        endLiveContests(now);
    }

    // ── SCHEDULED → LIVE ──────────────────────────────────────────────────────

    private void activateScheduledContests(Instant now) {
        List<Contest> toStart = contestRepository.findScheduledContestsToStart(now);
        for (Contest contest : toStart) {
            try {
                contest.setStatus(ContestStatus.LIVE);
                contestRepository.save(contest);
                log.info("Contest LIVE: id={} title='{}'", contest.getId(), contest.getTitle());
            } catch (Exception ex) {
                log.error("Failed to start contest {}: {}", contest.getId(), ex.getMessage(), ex);
            }
        }
    }

    // ── LIVE → ENDED → RATED ─────────────────────────────────────────────────

    private void endLiveContests(Instant now) {
        List<Contest> toEnd = contestRepository.findLiveContestsToEnd(now);
        for (Contest contest : toEnd) {
            try {
                contest.setStatus(ContestStatus.ENDED);
                contestRepository.save(contest);
                log.info("Contest ENDED: id={} title='{}'", contest.getId(), contest.getTitle());
            } catch (Exception ex) {
                log.error("Failed to end contest {}: {}", contest.getId(), ex.getMessage(), ex);
                continue;
            }

            // Trigger rating calculation — sets contest to RATED on success
            try {
                ratingCalculationService.calculateContestRatings(contest.getId());
                log.info("Contest RATED: id={}", contest.getId());
            } catch (Exception ex) {
                // Rating failure is non-fatal; admin can trigger manually via the API
                log.error("Rating calculation failed for contest {}: {}",
                        contest.getId(), ex.getMessage(), ex);
            }
        }
    }
}

package com.onushiddhanto.service;

import com.onushiddhanto.dto.response.GlobalLeaderboardEntryResponse;
import com.onushiddhanto.dto.response.MyRankResponse;
import com.onushiddhanto.enums.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface GlobalLeaderboardService {

    Page<GlobalLeaderboardEntryResponse> getLeaderboard(Pageable pageable);

    Page<GlobalLeaderboardEntryResponse> getCategoryLeaderboard(Category category, Pageable pageable);

    MyRankResponse getMyRank(String email);
}

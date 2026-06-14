package com.onushiddhanto.service;

import com.onushiddhanto.dto.response.ActivitySummaryResponse;
import com.onushiddhanto.dto.response.DashboardResponse;
import com.onushiddhanto.dto.response.DashboardStatsResponse;
import com.onushiddhanto.dto.response.ImprovementGraphResponse;
import com.onushiddhanto.dto.response.WeakTopicResponse;

import java.util.List;

public interface DashboardService {

    DashboardResponse getDashboard(String email);

    DashboardStatsResponse getStats(String email);

    ActivitySummaryResponse getActivity(String email);

    ImprovementGraphResponse getImprovementGraph(String email);

    List<WeakTopicResponse> getWeakTopics(String email);
}

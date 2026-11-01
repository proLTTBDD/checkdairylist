package com.dailyflow.dashboard;

public record DashboardSummary(long total, long todo, long inProgress, long done, long completionRate) {
}

package br.edu.ifce.mn.ads.ifproject.tasks.application.dto;

import java.util.List;

public record DashboardStatsResponse(
    List<WeeklyActivityResponse> atividades,
    long emAndamento,
    long concluidas
) {}
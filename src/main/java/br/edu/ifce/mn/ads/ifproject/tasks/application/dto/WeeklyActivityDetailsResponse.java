package br.edu.ifce.mn.ads.ifproject.tasks.application.dto;

import java.time.LocalDate;
import java.util.List;

public record WeeklyActivityDetailsResponse(
        LocalDate date,
        List<WeeklyActivityTaskResponse> created,
        List<WeeklyActivityTaskResponse> completed
) {
}

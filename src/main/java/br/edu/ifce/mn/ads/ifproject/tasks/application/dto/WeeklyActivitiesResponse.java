package br.edu.ifce.mn.ads.ifproject.tasks.application.dto;

import java.time.LocalDate;

public record WeeklyActivitiesResponse(
        LocalDate date,
        String name,
        Integer created,
        Integer completed
) {
}

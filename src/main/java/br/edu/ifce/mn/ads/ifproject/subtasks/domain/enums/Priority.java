package br.edu.ifce.mn.ads.ifproject.subtasks.domain.enums;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum Priority {
    LOW, MEDIUM, HIGH;

    @JsonCreator
    public static Priority fromValue(String value) {
        if ("MÉDIA".equalsIgnoreCase(value)) return MEDIUM;
        if ("ALTA".equalsIgnoreCase(value)) return HIGH;
        if ("BAIXA".equalsIgnoreCase(value)) return LOW;

        return Priority.valueOf(value.toUpperCase());
    }
}
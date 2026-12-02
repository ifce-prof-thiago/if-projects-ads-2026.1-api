package br.edu.ifce.mn.ads.ifproject.users.domain.models;

public record Username(String value) {
    public Username {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Username não pode ser vazio");
        }
    }
}
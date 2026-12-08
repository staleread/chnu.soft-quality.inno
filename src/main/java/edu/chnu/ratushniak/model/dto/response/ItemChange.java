package edu.chnu.ratushniak.model.dto.response;

import java.time.LocalDateTime;

public record ItemChange(
    String commitId,
    String author,
    LocalDateTime date,
    String type,
    String property,
    Object oldValue,
    Object newValue) {}

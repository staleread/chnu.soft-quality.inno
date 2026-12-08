package edu.chnu.ratushniak.model.dto.response;

import edu.chnu.ratushniak.model.Item;
import java.time.LocalDateTime;

public record ItemShadow(String commitId, String author, LocalDateTime date, Item item) {}

package com.intelliquery.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class ChatResponse {
    private String answer;
    private List<String> sources; // e.g., "doc.pdf#page=3"
}

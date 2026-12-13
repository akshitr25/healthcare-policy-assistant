package com.akshit.healthcareassistant.dto;

import java.util.List;

public record PolicyAnswerResponse(
        String answer,
        List<SourceReference> sources) {}

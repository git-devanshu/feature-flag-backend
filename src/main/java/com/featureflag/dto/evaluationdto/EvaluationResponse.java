package com.featureflag.dto.evaluationdto;

import java.time.LocalDateTime;

public record EvaluationResponse(
        String flagKey,
        String value,
        LocalDateTime timestamp
) {}

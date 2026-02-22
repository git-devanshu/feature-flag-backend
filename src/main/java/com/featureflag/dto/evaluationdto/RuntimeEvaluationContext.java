package com.featureflag.dto.evaluationdto;

import java.util.Map;

public record RuntimeEvaluationContext(
        String userId,
        Map<String, Object> attributes,
        Map<String, Object> extractedHeaders,
        String ip
) {}

package com.featureflag.dto.evaluationdto;

import java.util.List;
import java.util.Map;

public record EvaluationContext(
        String userId,                                   // user ID or email
        Map<String, Object> attributes,                  // dynamic user attributes
        List<String> requiredHeaderKeys,                 // header names to extract
        String ipHeaderKey                               // header name containing IP
) {}

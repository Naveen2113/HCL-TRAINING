package com.hcl.assignment7.dto;

import java.util.List;
import java.util.Map;

public record DashboardResponse(
        String title,
        String username,
        String role,
        String message,
        List<String> features,
        Map<String, Object> metadata
) {
}

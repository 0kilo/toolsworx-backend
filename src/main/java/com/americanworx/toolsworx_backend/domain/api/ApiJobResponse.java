package com.americanworx.toolsworx_backend.domain.api;

public record ApiJobResponse(boolean success, String jobId, String status, String message, String downloadUrl) {}

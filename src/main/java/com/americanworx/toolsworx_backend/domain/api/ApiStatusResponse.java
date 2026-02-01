package com.americanworx.toolsworx_backend.domain.api;

public record ApiStatusResponse(boolean success,
                                String jobId,
                                String status,
                                int progress,
                                String error,
                                String downloadUrl) {}

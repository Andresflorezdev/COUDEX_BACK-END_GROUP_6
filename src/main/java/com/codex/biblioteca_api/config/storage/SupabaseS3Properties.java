package com.codex.biblioteca_api.config.storage;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "supabase.s3")
public record SupabaseS3Properties(
        String endpoint,
        String region,
        String bucket,
        String accessKey,
        String secretKey) {
}

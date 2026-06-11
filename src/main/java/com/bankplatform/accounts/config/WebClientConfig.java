package com.bankplatform.accounts.config;

import org.slf4j.MDC;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.WebClient;

import jakarta.servlet.http.HttpServletRequest;
import java.util.UUID;

@Configuration
public class WebClientConfig {

    @Bean
    public WebClient webClient(WebClient.Builder builder) {
        return builder
                .filter(traceIdFilter())
                .build();
    }

    private ExchangeFilterFunction traceIdFilter() {
        return (request, next) -> {
            String traceId = getTraceIdFromContext();
            
            // Set traceId in MDC in case it isn't set, so it shows up in logging
            MDC.put("traceId", traceId);

            ClientRequest filteredRequest = ClientRequest.from(request)
                    .header("X-Trace-Id", traceId)
                    .header("Content-Type", "application/json")
                    .build();
            return next.exchange(filteredRequest);
        };
    }

    private String getTraceIdFromContext() {
        // 1. Try to get from MDC
        String traceId = MDC.get("traceId");
        if (traceId != null && !traceId.isEmpty()) {
            return traceId;
        }

        // 2. Try to get from current HTTP request context headers
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest servletRequest = attributes.getRequest();
                String headerTraceId = servletRequest.getHeader("X-Trace-Id");
                if (headerTraceId != null && !headerTraceId.isEmpty()) {
                    return headerTraceId;
                }
            }
        } catch (Exception e) {
            // Ignore if called outside of a web request context
        }

        // 3. Fallback: generate a new one
        return UUID.randomUUID().toString();
    }
}

package com.bankplatform.accounts.client;

import com.bankplatform.accounts.exception.BusinessException;
import com.bankplatform.accounts.exception.ServiceUnavailableException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientServiceClientTest {

    @Mock
    private WebClient webClient;

    @Mock
    private WebClient.RequestHeadersUriSpec requestHeadersUriSpec;

    @Mock
    private WebClient.RequestHeadersSpec requestHeadersSpec;

    @Mock
    private WebClient.ResponseSpec responseSpec;

    private ClientServiceClient clientServiceClient;

    @BeforeEach
    void setUp() {
        clientServiceClient = new ClientServiceClient(webClient, "http://localhost:8081", 5);
    }

    @Test
    void verifyClientExists_Success() {
        UUID clientId = UUID.randomUUID();

        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.toBodilessEntity()).thenReturn(Mono.empty());

        boolean exists = clientServiceClient.verifyClientExists(clientId);

        assertTrue(exists);
    }

    @Test
    void verifyClientExists_NotFound_ThrowsBusinessException() {
        UUID clientId = UUID.randomUUID();

        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.toBodilessEntity()).thenReturn(Mono.error(
                new WebClientResponseException(HttpStatus.NOT_FOUND.value(), "Not Found", null, null, null)
        ));

        BusinessException exception = assertThrows(BusinessException.class, () ->
                clientServiceClient.verifyClientExists(clientId)
        );

        assertEquals("Client introuvable", exception.getMessage());
    }

    @Test
    void verifyClientExists_TimeoutOrError_ThrowsServiceUnavailableException() {
        UUID clientId = UUID.randomUUID();

        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.toBodilessEntity()).thenReturn(Mono.error(new RuntimeException("Timeout")));

        ServiceUnavailableException exception = assertThrows(ServiceUnavailableException.class, () ->
                clientServiceClient.verifyClientExists(clientId)
        );

        assertEquals("Le service client est indisponible", exception.getMessage());
    }

    @Test
    void fallbackMethod_PropagatesBusinessException() {
        UUID clientId = UUID.randomUUID();
        BusinessException ex = new BusinessException("Client introuvable");

        assertThrows(BusinessException.class, () ->
                clientServiceClient.clientServiceFallback(clientId, ex)
        );
    }

    @Test
    void fallbackMethod_TranslatesOtherExceptionsToServiceUnavailable() {
        UUID clientId = UUID.randomUUID();
        RuntimeException ex = new RuntimeException("Connection error");

        ServiceUnavailableException resultEx = assertThrows(ServiceUnavailableException.class, () ->
                clientServiceClient.clientServiceFallback(clientId, ex)
        );
        assertEquals("Le service client est indisponible (Fallback Circuit Breaker)", resultEx.getMessage());
    }
}

package com.bankplatform.accounts.client;

import com.bankplatform.accounts.exception.BusinessException;
import com.bankplatform.accounts.exception.ServiceUnavailableException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.Duration;
import java.util.UUID;

@Service
@Slf4j
public class ClientServiceClient {

    private final WebClient webClient;
    private final String clientServiceUrl;
    private final long timeoutSeconds;

    public ClientServiceClient(
            WebClient webClient,
            @Value("${client-service.url}") String clientServiceUrl,
            @Value("${client-service.timeout-seconds:5}") long timeoutSeconds) {
        this.webClient = webClient;
        this.clientServiceUrl = clientServiceUrl;
        this.timeoutSeconds = timeoutSeconds;
    }

    @CircuitBreaker(name = "clientService", fallbackMethod = "clientServiceFallback")
    public boolean verifyClientExists(UUID clientId) {
        log.info("Vérification de l'existence du client {} via client-service", clientId);
        try {
            webClient.get()
                    .uri(clientServiceUrl + "/api/v1/clients/" + clientId)
                    .retrieve()
                    .toBodilessEntity()
                    .block(Duration.ofSeconds(timeoutSeconds));
            return true;
        } catch (WebClientResponseException e) {
            if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                log.warn("Client {} non trouvé dans client-service (404)", clientId);
                throw new BusinessException("Client introuvable");
            }
            log.error("Erreur HTTP lors de l'appel au client-service : {}", e.getStatusCode());
            throw new ServiceUnavailableException("Le service client est indisponible");
        } catch (Exception e) {
            log.error("Erreur inattendue ou timeout lors de l'appel client-service", e);
            throw new ServiceUnavailableException("Le service client est indisponible");
        }
    }

    public boolean clientServiceFallback(UUID clientId, Throwable throwable) {
        log.error("Fallback déclenché pour verifyClientExists avec le client ID {}. Cause : {}", clientId, throwable.getMessage());
        if (throwable instanceof BusinessException) {
            throw (BusinessException) throwable;
        }
        throw new ServiceUnavailableException("Le service client est indisponible (Fallback Circuit Breaker)");
    }
}

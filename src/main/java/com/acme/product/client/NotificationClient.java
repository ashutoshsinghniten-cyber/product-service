package com.acme.product.client;

import com.acme.product.contract.ContractConfig;
import com.acme.product.contract.ProviderContract;
import com.acme.product.exception.DownstreamServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Component
public class NotificationClient {

    private static final Logger log = LoggerFactory.getLogger(NotificationClient.class);

    private final RestTemplate restTemplate;
    private final String baseUrl;

    private final ProviderContract contract;

    public NotificationClient(RestTemplate restTemplate,
                              @Value("${clients.notification-service.base-url}") String baseUrl,
                              @Qualifier("notificationServiceContract") ProviderContract contract) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
        this.contract = contract;
    }

    public void sendLowStockAlert(SendNotificationRequest request) {
        String url = baseUrl + "/api/v1/notifications/send";
        log.info("Calling notification-service: POST {} (customerId={})", url, request.customerId());
        try {
            restTemplate.postForEntity(url, request, Void.class);
            log.info("Low-stock alert dispatched for customerId={}", request.customerId());
        } catch (HttpStatusCodeException ex) {
            // A changed API is not a temporary outage: fail loudly instead of dropping notifications.
            if (contract.endpointRemoved(ContractConfig.SEND_NOTIFICATION)) {
                log.error("notification-service API changed: {} no longer exists", ContractConfig.SEND_NOTIFICATION);
                throw new DownstreamServiceException("notification-service API changed: "
                        + ContractConfig.SEND_NOTIFICATION + " no longer exists", ex);
            }
            if (ex.getStatusCode().is4xxClientError()) {
                log.error("notification-service rejected the payload (contract changed?): {} {}",
                        ex.getStatusCode().value(), ex.getResponseBodyAsString());
                throw new DownstreamServiceException("notification-service rejected the low-stock alert ("
                        + ex.getStatusCode().value() + "): " + ex.getResponseBodyAsString(), ex);
            }
            log.error("Failed to dispatch low-stock alert for customerId={}", request.customerId(), ex);
        } catch (RestClientException ex) {
            // Notifications are best-effort: log and continue, do not fail the stock reservation.
            log.error("Failed to dispatch low-stock alert for customerId={}", request.customerId(), ex);
        }
    }
}

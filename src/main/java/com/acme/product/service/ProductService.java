package com.acme.product.service;

import com.acme.product.client.CustomerClient;
import com.acme.product.client.CustomerDto;
import com.acme.product.client.NotificationClient;
import com.acme.product.client.SendNotificationRequest;
import com.acme.product.domain.Product;
import com.acme.product.dto.ProductRequest;
import com.acme.product.dto.ProductResponse;
import com.acme.product.dto.ReserveStockRequest;
import com.acme.product.exception.DuplicateResourceException;
import com.acme.product.exception.InsufficientStockException;
import com.acme.product.exception.ResourceNotFoundException;
import com.acme.product.mapper.ProductMapper;
import com.acme.product.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductService.class);

    private final ProductRepository repository;
    private final ProductMapper mapper;
    private final CustomerClient customerClient;
    private final NotificationClient notificationClient;
    private final int lowStockThreshold;

    public ProductService(ProductRepository repository,
                          ProductMapper mapper,
                          CustomerClient customerClient,
                          NotificationClient notificationClient,
                          @Value("${product.low-stock-threshold:5}") int lowStockThreshold) {
        this.repository = repository;
        this.mapper = mapper;
        this.customerClient = customerClient;
        this.notificationClient = notificationClient;
        this.lowStockThreshold = lowStockThreshold;
    }

    @Transactional(readOnly = true)
    public ProductResponse getById(Long id) {
        log.debug("Fetching product id={}", id);
        return mapper.toResponse(findOrThrow(id));
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getAll() {
        return repository.findAll().stream().map(mapper::toResponse).toList();
    }

    /**
     * A listing page of products (like a Flipkart-style browse grid) - no single item's full
     * detail, just enough per item to render a page. Page numbers are zero-based.
     */
    @Transactional(readOnly = true)
    public Page<ProductResponse> getPage(int page, int size) {
        return repository.findAll(PageRequest.of(page, size)).map(mapper::toResponse);
    }

    @Transactional
    public ProductResponse create(ProductRequest request) {
        log.info("Creating product with sku={}", request.sku());
        if (repository.existsBySku(request.sku())) {
            throw new DuplicateResourceException("Product already exists with sku: " + request.sku());
        }
        Product saved = repository.save(mapper.toEntity(request));
        log.info("Created product id={}", saved.getId());
        return mapper.toResponse(saved);
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        log.info("Updating product id={}", id);
        Product product = findOrThrow(id);
        if (!product.getSku().equalsIgnoreCase(request.sku())
                && repository.existsBySku(request.sku())) {
            throw new DuplicateResourceException("Product already exists with sku: " + request.sku());
        }
        mapper.updateEntity(product, request);
        return mapper.toResponse(repository.save(product));
    }

    @Transactional
    public void delete(Long id) {
        log.info("Deleting product id={}", id);
        repository.delete(findOrThrow(id));
    }

    /**
     * Called by order-service when an order is placed. Decrements stock and, if the remaining
     * quantity drops to or below the low-stock threshold, emails the buying customer a heads-up
     * via notification-service (API v1 contract).
     */
    @Transactional
    public ProductResponse reserve(Long id, ReserveStockRequest request) {
        log.info("Reserving {} unit(s) of product id={} for customerId={}", request.quantity(), id, request.customerId());
        Product product = findOrThrow(id);
        if (product.getQuantity() < request.quantity()) {
            throw new InsufficientStockException(
                    "Insufficient stock for product id=" + id + ": requested " + request.quantity()
                            + ", available " + product.getQuantity());
        }
        product.setQuantity(product.getQuantity() - request.quantity());
        Product saved = repository.save(product);

        if (saved.getQuantity() <= lowStockThreshold) {
            CustomerDto customer = customerClient.getCustomer(request.customerId());
            notificationClient.sendLowStockAlert(new SendNotificationRequest(
                    customer.getId(),
                    customer.getEmail(),
                    "Limited stock: " + saved.getName(),
                    "Heads up " + customer.getFullName() + ", only " + saved.getQuantity()
                            + " unit(s) of " + saved.getName() + " remain in stock."
            ));
        }
        return mapper.toResponse(saved);
    }

    private Product findOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
    }
}

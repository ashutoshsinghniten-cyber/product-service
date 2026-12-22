package com.acme.product.controller;

import com.acme.product.dto.ProductRequest;
import com.acme.product.dto.ProductResponse;
import com.acme.product.dto.ReserveStockRequest;
import com.acme.product.service.ProductService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    private static final Logger log = LoggerFactory.getLogger(ProductController.class);

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    public ProductResponse getById(@PathVariable Long id) {
        log.info("GET /api/v1/products/{}", id);
        return service.getById(id);
    }

    @GetMapping
    public List<ProductResponse> getAll() {
        log.info("GET /api/v1/products");
        return service.getAll();
    }

    @GetMapping("/page")
    public Page<ProductResponse> getPage(@RequestParam(defaultValue = "0") int page,
                                          @RequestParam(defaultValue = "10") int size) {
        log.info("GET /api/v1/products/page?page={}&size={}", page, size);
        return service.getPage(page, size);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse create(@Valid @RequestBody ProductRequest request) {
        log.info("POST /api/v1/products");
        return service.create(request);
    }

    @PutMapping("/{id}")
    public ProductResponse update(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        log.info("PUT /api/v1/products/{}", id);
        return service.update(id, request);
    }

    @PostMapping("/{id}/reserve")
    public ProductResponse reserve(@PathVariable Long id, @Valid @RequestBody ReserveStockRequest request) {
        log.info("POST /api/v1/products/{}/reserve", id);
        return service.reserve(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        log.info("DELETE /api/v1/products/{}", id);
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}

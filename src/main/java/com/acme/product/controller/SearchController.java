package com.acme.product.controller;

import com.acme.product.dto.ProductResponse;
import com.acme.product.service.SearchService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
public class SearchController {

    private static final Logger log = LoggerFactory.getLogger(SearchController.class);

    private final SearchService service;

    public SearchController(SearchService service) {
        this.service = service;
    }

    @GetMapping("/search")
    public List<ProductResponse> search(@RequestParam(required = false) Long customerId,
                                         @RequestParam(required = false) String pattern,
                                         @RequestParam(required = false) String range,
                                         @RequestParam(defaultValue = "asc") String sort) {
        log.info("GET /api/v1/products/search?customerId={}&pattern={}&range={}&sort={}", customerId, pattern, range, sort);
        return service.search(customerId, pattern, range, sort);
    }

}

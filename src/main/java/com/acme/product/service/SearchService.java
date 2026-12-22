package com.acme.product.service;

import com.acme.product.client.CustomerClient;
import com.acme.product.dto.ProductResponse;
import com.acme.product.exception.InvalidSearchPatternException;
import com.acme.product.mapper.ProductMapper;
import com.acme.product.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

@Service
public class SearchService {

    private static final Logger log = LoggerFactory.getLogger(SearchService.class);

    private final ProductRepository repository;
    private final ProductMapper mapper;
    private final CustomerClient customerClient;

    public SearchService(ProductRepository repository, ProductMapper mapper, CustomerClient customerClient) {
        this.repository = repository;
        this.mapper = mapper;
        this.customerClient = customerClient;
    }

    private static final String MATCH_ALL_PATTERN = ".*";
    private static final BigDecimal UNBOUNDED_MIN = BigDecimal.ZERO;
    private static final BigDecimal UNBOUNDED_MAX = new BigDecimal("999999999999");

    /**
     * A customer searches the catalog with filters that can each be applied independently:
     * a regular expression matched against product name/description ("pattern"), a price range
     * such as "400-500" ("range"), and a sort direction, "asc" (low to high) or "desc" (high to
     * low). Any filter left out (null/blank pattern or range) is treated as "match everything"
     * for that dimension, so the same endpoint supports searching, then adding a range, then
     * changing sort, one step at a time. Search itself does not require being logged in; if a
     * customerId is supplied it is validated against customer-service (API v1 contract), but a
     * null customerId just skips that check.
     */

    @Transactional(readOnly = true)
    public List<ProductResponse> search(Long customerId, String pattern, String range, String sort) {
        log.info("Customer id={} searching products with pattern={}&range={}&sort={}", customerId, pattern, range, sort);
        if (customerId != null) {
            customerClient.getCustomer(customerId);
        }
        String effectivePattern = (pattern == null || pattern.isBlank()) ? MATCH_ALL_PATTERN : pattern;
        validatePattern(effectivePattern);
        BigDecimal[] bounds = parseRange(range);
        Comparator<ProductResponse> comparator = Comparator.comparing(ProductResponse::price);
        if ("desc".equalsIgnoreCase(sort)) {
            comparator = comparator.reversed();
        } else if (!"asc".equalsIgnoreCase(sort)) {
            throw new InvalidSearchPatternException("Invalid sort: expected 'asc' or 'desc'");
        }
        return repository.searchByPatternAndRange(effectivePattern, bounds[0], bounds[1])
                .stream()
                .map(mapper::toResponse)
                .sorted(comparator)
                .toList();
    }

    private static void validatePattern(String pattern) {
        try {
            Pattern.compile(pattern);
        } catch (PatternSyntaxException ex) {
            throw new InvalidSearchPatternException("Invalid regular expression: " + ex.getMessage());
        }
    }

    private static BigDecimal[] parseRange(String range) {
        if (range == null || range.isBlank()) {
            return new BigDecimal[] { UNBOUNDED_MIN, UNBOUNDED_MAX };
        }
        String[] parts = range.split("-", 2);
        if (parts.length != 2) {
            throw new InvalidSearchPatternException("Invalid range: expected format min-max, e.g. 400-500");
        }
        try {
            BigDecimal min = new BigDecimal(parts[0].trim());
            BigDecimal max = new BigDecimal(parts[1].trim());
            if (min.compareTo(max) > 0) {
                throw new InvalidSearchPatternException("Invalid range: min (" + min + ") must not exceed max (" + max + ")");
            }
            return new BigDecimal[] { min, max };
        } catch (NumberFormatException ex) {
            throw new InvalidSearchPatternException("Invalid range: expected format min-max, e.g. 400-500");
        }
    }


}

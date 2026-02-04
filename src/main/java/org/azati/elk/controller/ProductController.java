package org.azati.elk.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.azati.elk.dto.ProductDTO;
import org.azati.elk.service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@Slf4j
public class ProductController {

    private final ProductService productService;

    @GetMapping
    public ResponseEntity<List<ProductDTO>> getAllProducts() {
        log.info("RETURNED ALL RECORDS");
        return ResponseEntity
            .ok(productService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductDTO> getById(@PathVariable Long id) {
        var recordById = productService.getById(id);
        log.info("RETURN RECORD WITH ID: {} \n {}", id, recordById.toString());
        return ResponseEntity
            .ok(recordById);
    }

    @PostMapping("/create")
    public ResponseEntity<Void> create(@RequestBody ProductDTO productDTO) {
        productService.create(productDTO);
        log.info("CREATED RECORD \n {}", productDTO.toString());
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ProductDTO> update(@PathVariable Long id, @RequestBody ProductDTO productDTO) {
        var updatedRecord = productService.update(id, productDTO);
        log.info("UPDATED RECORD WITH ID: {} \n UPDATED RECORD: {}", id, updatedRecord);
        return ResponseEntity
            .ok(updatedRecord);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        productService.delete(id);
        log.info("DELETED RECOR WITH ID: {}", id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/reindex")
    public ResponseEntity<Void> reindex() {
        productService.reindex();
        log.info("REINDEX ELASTICSEARCH DB");
        return ResponseEntity.ok().build();
    }

    @GetMapping("/search")
    public ResponseEntity<List<ProductDTO>> search(
        @RequestParam("query") String query,
        @RequestParam(name = "page", defaultValue = "0") int page,
        @RequestParam(name = "size", defaultValue = "3") int size
    ) {
        log.info("SEARCH IN ELASTIC WITH GIVEN QUERY: {}", query);
        return ResponseEntity.ok(productService.getAllViaElastic(query, page, size));
    }
}

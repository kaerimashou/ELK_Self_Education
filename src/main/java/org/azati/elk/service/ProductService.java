package org.azati.elk.service;

import org.azati.elk.dto.ProductDTO;

import java.util.List;

public interface ProductService {
    List<ProductDTO> getAll();

    List<ProductDTO> getAllViaElastic(String searchQuery, int page, int size);

    ProductDTO getById(Long id);

    void create(ProductDTO productDTO);

    void delete(Long id);

    ProductDTO update(Long id, ProductDTO product);

    void reindex();
}

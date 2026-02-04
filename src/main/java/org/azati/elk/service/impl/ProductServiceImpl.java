package org.azati.elk.service.impl;

import lombok.RequiredArgsConstructor;
import org.azati.elk.dto.ProductDTO;
import org.azati.elk.mapper.ProductMapper;
import org.azati.elk.model.Product;
import org.azati.elk.model.ProductDoc;
import org.azati.elk.repository.ProductESRepository;
import org.azati.elk.repository.ProductRepository;
import org.azati.elk.service.ProductService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.IntStream;

import static java.util.Comparator.comparingInt;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository repo;

    private final ProductESRepository elasticRepo;

    private final ProductMapper mapper;

    @Override
    public List<ProductDTO> getAll() {
        return repo.findAll().stream()
            .map(mapper::entityToDTO)
            .toList();
    }

    @Override
    public List<ProductDTO> getAllViaElastic(String searchQuery, int page, int size) {
        Pageable pageable = Pageable.ofSize(size).withPage(page);
        Page<ProductDoc> searchResults = elasticRepo.searchByQuery(searchQuery, pageable);

        Map<Long, Integer> idMap = new HashMap<>();
        List<ProductDoc> productDocs = searchResults.getContent();
        IntStream.range(0, productDocs.size()).forEach(idx ->
            idMap.put(searchResults.getContent().get(idx).getId(), idx)
        );

        Set<Long> ids = idMap.keySet();
        List<Product> products = repo.findAllById(ids);
        products.sort(comparingInt(product -> idMap.get(product.getId())));

        return products.stream()
            .map(mapper::entityToDTO)
            .toList();
    }

    @Override
    public ProductDTO getById(Long id) {
        return mapper.entityToDTO(repo.findById(id).orElseThrow(NoSuchElementException::new));
    }

    @Override
    public void create(ProductDTO productDTO) {
        repo.save(mapper.dtoToEntity(productDTO));
    }

    @Override
    public void delete(Long id) {
        repo.deleteById(id);
    }

    @Override
    public ProductDTO update(Long id, ProductDTO productDTO) {
        Product product = repo.findById(id).orElseThrow(NoSuchElementException::new);
        mapper.updateEntity(productDTO, product);
        return mapper.entityToDTO(repo.save(product));
    }

    @Override
    @Transactional(readOnly = true)
    public void reindex() {
        List<Product> products = repo.findAll();

        elasticRepo.saveAll(
            products.stream()
                .map(p -> ProductDoc.builder()
                    .id(p.getId())
                    .title(p.getTitle())
                    .price(p.getPrice())
                    .description(p.getDescription())
                    .build()
                ).toList()
        );
    }
}

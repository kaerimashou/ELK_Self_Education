package org.azati.elk.mapper;

import org.azati.elk.dto.ProductDTO;
import org.azati.elk.model.Product;
import org.azati.elk.model.ProductDoc;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface ProductMapper {
    Product dtoToEntity(ProductDTO productDTO);
    ProductDTO entityToDTO(Product product);
    void updateEntity(ProductDTO productDTO, @MappingTarget Product product);
    ProductDTO docToDTO(ProductDoc productDoc);
}

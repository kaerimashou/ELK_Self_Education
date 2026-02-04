package org.azati.elk.dto;

public record ProductDTO(
    Long id,
    String title,
    Double price,
    String description
){}

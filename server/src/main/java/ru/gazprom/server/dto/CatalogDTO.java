package ru.gazprom.server.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CatalogDTO {
    private Long id;
    private String name;
    private String parentName;
    private List<CatalogDTO> children = new ArrayList<>();
    private List<FieldDTO> field1 = new ArrayList<>();
    private List<FieldDTO> field2 = new ArrayList<>();
}

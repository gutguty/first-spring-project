package ru.gazprom.server.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.gazprom.server.context.CatalogTreeContext;
import ru.gazprom.server.dto.CatalogDTO;
import ru.gazprom.server.dto.FieldDTO;
import ru.gazprom.server.exception.Response;
import ru.gazprom.server.mapper.CatalogMapper;
import ru.gazprom.server.model.Catalog;
import ru.gazprom.server.model.Field1;
import ru.gazprom.server.model.Field2;
import ru.gazprom.server.repository.CatalogRepository;
import ru.gazprom.server.repository.Field1Repository;
import ru.gazprom.server.repository.Field2Repository;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static ru.gazprom.server.utils.ResponseUtils.responseSuccess;

@Service
@RequiredArgsConstructor
public class CatalogService {
    private final CatalogRepository catalogRepository;
    private final Field1Repository field1Repository;
    private final Field2Repository field2Repository;
    private final CatalogMapper catalogMapper;

    public Response<List<CatalogDTO>> getTree() {
        List<Catalog> catalogs = catalogRepository.findAll();
        List<Field1> field1List = field1Repository.findAll();
        List<Field2> field2List = field2Repository.findAll();

        CatalogTreeContext catalogTreeContext = buildContext(catalogs, field1List, field2List);

        List<CatalogDTO> tree = new ArrayList<>();
        for (Catalog catalog: catalogs) {
            boolean isRoot = catalog.getParentId() == null && !catalogTreeContext.getInnerCatalogIds().contains(catalog.getId());

            if (isRoot) {
                tree.add(buildCatalog(catalog, catalogTreeContext));
            }
        }

        return responseSuccess("getTree", tree);
    }

    private CatalogTreeContext buildContext(List<Catalog> catalogs, List<Field1> field1List, List<Field2> field2List) {
        Map<Long, Catalog> catalogsById  = new HashMap<>();
        for (Catalog catalog: catalogs) {
            catalogsById.put(catalog.getId(), catalog);
        }

        Map<Long, List<Catalog>> catalogMap = catalogs.stream()
                .filter(el -> el.getParentId() != null)
                .collect(Collectors.groupingBy(Catalog::getParentId));

        Map<Long, List<Field1>> field1Map = field1List.stream()
                .collect(Collectors.groupingBy(Field1::getCatalogId));

        Map<Long, List<Field2>> field2Map = field2List.stream()
                .collect(Collectors.groupingBy(Field2::getCatalogId));


        Set<Long> innerCatalogIds = Stream.concat(
                        field1List.stream().map(Field1::getField1CatalogId),
                        field2List.stream().map(Field2::getField2CatalogId))
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());


        return new CatalogTreeContext(catalogsById, catalogMap, field1Map, field2Map, innerCatalogIds);
    }

    private CatalogDTO buildCatalog(Catalog catalog, CatalogTreeContext catalogTreeContext) {
        CatalogDTO dto = catalogMapper.catalogToDto(catalog);

        for (Catalog el: catalogTreeContext.getCatalogsByParent().getOrDefault(catalog.getId(), List.of())) {
            dto.getChildren().add(buildCatalog(el, catalogTreeContext));
        }

        for (Field1 el: catalogTreeContext.getFields1ByCatalog().getOrDefault(catalog.getId(), List.of())) {
            dto.getField1().add(buildField1(el, catalogTreeContext));
        }

        for (Field2 el: catalogTreeContext.getFields2ByCatalog().getOrDefault(catalog.getId(), List.of())) {
            dto.getField2().add(buildField2(el, catalogTreeContext));
        }

        return dto;
    }

    private FieldDTO buildField2(Field2 field, CatalogTreeContext catalogTreeContext) {
        FieldDTO dto = catalogMapper.field2ToDto(field);
        Catalog inner = catalogTreeContext.getCatalogsById().get(field.getField2CatalogId());
        if (inner != null) {
            dto.setCatalogDTO(buildCatalog(inner, catalogTreeContext));
        }

        return dto;
    }

    private FieldDTO buildField1(Field1 field, CatalogTreeContext catalogTreeContext) {
        FieldDTO dto = catalogMapper.field1ToDto(field);
        Catalog inner = catalogTreeContext.getCatalogsById().get(field.getField1CatalogId());
        if (inner != null) {
            dto.setCatalogDTO(buildCatalog(inner, catalogTreeContext));
        }

        return dto;
    }
}
package ru.gazprom.server.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.gazprom.server.dto.CatalogDTO;
import ru.gazprom.server.dto.FieldDTO;
import ru.gazprom.server.model.Catalog;
import ru.gazprom.server.model.Field1;
import ru.gazprom.server.model.Field2;

@Mapper(componentModel = "spring")
public interface CatalogMapper {

    @Mapping(target = "children", ignore = true)
    @Mapping(target = "field1", ignore = true)
    @Mapping(target = "field2", ignore = true)
    CatalogDTO catalogToDto(Catalog catalog);

    @Mapping(target = "catalogDTO", ignore = true)
    FieldDTO field1ToDto(Field1 field1);

    @Mapping(target = "catalogDTO", ignore = true)
    FieldDTO field2ToDto(Field2 field1);
}


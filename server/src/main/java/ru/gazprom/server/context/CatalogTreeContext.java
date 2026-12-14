package ru.gazprom.server.context;

import lombok.AllArgsConstructor;
import lombok.Getter;
import ru.gazprom.server.model.Catalog;
import ru.gazprom.server.model.Field1;
import ru.gazprom.server.model.Field2;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Getter
@AllArgsConstructor
public class CatalogTreeContext {
    private final Map<Long, Catalog> catalogsById;
    private final Map<Long, List<Catalog>> catalogsByParent;
    private final Map<Long, List<Field1>> fields1ByCatalog;
    private final Map<Long, List<Field2>> fields2ByCatalog;
    private final Set<Long> innerCatalogIds;
}
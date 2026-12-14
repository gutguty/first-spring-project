package ru.gazprom.server.controller;


import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.gazprom.server.dto.CatalogDTO;
import ru.gazprom.server.exception.Response;
import ru.gazprom.server.service.CatalogService;

import java.util.List;

@RestController
@RequestMapping("api/catalogs")
@RequiredArgsConstructor
public class CatalogController {

    private final CatalogService catalogService;

    @GetMapping("/tree")
    public Response<List<CatalogDTO>> getTree() {
        return catalogService.getTree();
    }
}

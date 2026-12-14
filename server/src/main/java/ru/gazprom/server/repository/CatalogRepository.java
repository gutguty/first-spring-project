package ru.gazprom.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.gazprom.server.model.Catalog;

@Repository
public interface CatalogRepository extends JpaRepository<Catalog, Long> {
}
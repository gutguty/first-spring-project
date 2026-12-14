package ru.gazprom.server.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "field1")
public class Field1 {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long catalogId;

    @Column(name = "field1_catalog_id")
    private Long field1CatalogId;

    @Column(nullable = false)
    private String name;
}

package com.example.shelfmaster.models;


import jakarta.persistence.*;
import lombok.*;

import java.util.*;

/**
 * Entity representing a product category.
 */
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Builder
@Table(name = "category")
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id_category")
    private UUID id;
    @Column(name = "name")
    private String name;
    @ManyToMany(mappedBy = "categories")
    private List<Product> products = new ArrayList<>();
}

package com.example.shelfmaster.models;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "stocks")
public class Stock {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id_stock")
    private UUID id;
    @Column(name = "warehouse_sector")
    private String warehouseSector;
    @Column(name = "quantity")
    private int quantity;

    @JoinColumn(name = "id_product")
    @OneToOne(fetch = FetchType.LAZY)
    private Product product;
}

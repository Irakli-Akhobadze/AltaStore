package com.example.altastore.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "brands")
@Getter
@Setter
@NoArgsConstructor
public class Brand {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long brandId;

    @Column(nullable = false, unique = true, length = 100)
    private String brandName;

    @Column(length = 500)
    private String description;

    @Column(length = 255)
    private String logoUrl;

    @Column(length = 255)
    private String websiteUrl;
}

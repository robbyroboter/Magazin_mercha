package xyz.demorgan.productservice.store.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.SQLRestriction;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "product")
@SQLRestriction("visible = true")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "category", nullable = false)
    private String category;

    @Column(name = "code")
    private Long code;

    @Column(name = "name")
    private String name;

    @Column(name = "price")
    private Double price;

    @ElementCollection
    @CollectionTable(name = "product_photos",
            joinColumns = @JoinColumn(name = "product_id"))
    @Column(name = "photo_url")
    private List<String> photo = new ArrayList<>();

    @Column(name = "description")
    private String description;

    @Column(name = "total_quantity", nullable = false, columnDefinition = "bigint default 0")
    private Long totalQuantity = 0L;

    @Column(name = "visible", nullable = false, columnDefinition = "boolean default true")
    private boolean visible = true;

}
package xyz.demorgan.userservice.store.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

@Entity
public class Role {
    @Id
    @GeneratedValue
    private Integer id;

    @Column(nullable = false)
    private String name; // "ADMIN", "EDITOR"
}
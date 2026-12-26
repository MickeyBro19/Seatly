package com.mickey.MovieApplication.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Entity
@Table(name = "theatres")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Theatre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 100, nullable = false)
    private String theatreName;

    @Column(length = 100, nullable = false)
    private String location;

    @Column(nullable = false)
    private Integer capacity;

    private String screenType;

    @OneToMany(mappedBy = "theatre", fetch = FetchType.LAZY)
    private List<Show> show;
}

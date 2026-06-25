package org.biblioteca.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Mapeia a tabela AUTOR.
 */

@Entity
@Table(name = "AUTOR")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Autor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "AUTOR_ID")
    private Long id;

    @Column(name = "NOME", nullable = false, length = 150)
    private String nome;

    @Override
    public String toString() {
        return nome;
    }
}

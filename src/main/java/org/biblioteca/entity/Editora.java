package org.biblioteca.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Mapeia a tabela EDITORA.
 */

@Entity
@Table(name = "EDITORA")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Editora {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "EDITORA_ID")
    private Long id;

    @Column(name = "NOME", nullable = false, length = 150)
    private String nome;

    @Override
    public String toString() {
        return nome;
    }
}

package org.biblioteca.entity;


import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

/**
 * Mapeia a tabela LIVRO com os dados do acervo da biblioteca.
 * Relacionamentos: {@link Autor} (M:N), {@link Editora} (N:1) e
 * auto-relacionamento para livros semelhantes (M:N).
 */

@Entity
@Table(name = "LIVRO")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Livro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "LIVRO_ID")
    private Long id;

    @Column(name = "TITULO", nullable = false, length = 150)
    private String titulo;

    @Column(name = "ISBN", unique = true, length = 20)
    private String isbn;

    @Column(name = "DATAPUBLICACAO")
    private LocalDate dataPublicacao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "EDITORA_ID")
    private Editora editora;

    @Builder.Default
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "LIVRO_AUTOR", joinColumns = @JoinColumn(name = "LIVRO_ID"), inverseJoinColumns = @JoinColumn(name = "AUTOR_ID"))
    private Set<Autor> autores = new HashSet<>();

    @Builder.Default
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "LIVRO_SEMELHANTE",
            joinColumns = @JoinColumn(name = "LIVRO_ID"),
            inverseJoinColumns = @JoinColumn(name = "LIVRO_SEMELHANTE_ID")
    )
    private Set<Livro> livrosSemelhantes = new HashSet<>();

    @Override
    public String toString() {
        return this.getTitulo();
    }
}

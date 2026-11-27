package com.critical_hit.usuario.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "jogo_adquirido")
@Getter
@Setter
@NoArgsConstructor
public class JogoAdquirido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @Column(name = "jogo_id", nullable = false)
    private Long jogoId;

    @Column(name = "data_aquisicao", nullable = false)
    private LocalDateTime dataAquisicao;
}

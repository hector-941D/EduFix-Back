package com.EduFix.Ticket.Model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Entity
@Table(name = "tickets")
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String titulo;

    @Column(nullable = false)
    private String ubicacion;

    @Column(nullable = false)
    private String descripcion;

    @Column(nullable = false)
    private String estado = "Pendiente";

    @Column(name = "imagen_uri", columnDefinition = "LONGTEXT")
    private String imagenUri;

    @Column(name = "creado_por")
    private String creadoPor;
}
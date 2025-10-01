package com.inventario.inventario.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Bodega {
    private int id;
    private String nombre;
    private String direccion;
    private int capacidad;
}
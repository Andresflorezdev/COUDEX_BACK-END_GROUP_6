package com.codex.biblioteca_api.model;

// Los nombres deben ser IGUALES a los valores del tipo ENUM categoria_libro en PostgreSQL.
// Una constante de Java no puede tener espacios, por eso el valor de la base de datos
// 'Literatura_infantil_y_Juvenil colombiana' se renombró con guion bajo.
public enum CategoriaLibro {
    literatura_colombiana,
    poesía_colombiana,
    Historia_y_Crónicas_de_Colombia,
    Literatura_infantil_y_Juvenil_colombiana,
    Literatura_contemporánea,
    Realismo_mágico
}

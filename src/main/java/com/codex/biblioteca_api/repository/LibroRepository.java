package com.codex.biblioteca_api.repository;

import com.codex.biblioteca_api.model.CategoriaLibro;
import com.codex.biblioteca_api.model.Libro;
import com.codex.biblioteca_api.model.RegionLibro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// JpaRepository<Libro, String>: el segundo tipo es el de la clave primaria (id_libro es varchar -> String).
// El CRUD básico (save, findById, findAll, existsById, deleteById) ya viene incluido.
// Spring arma las consultas a partir del NOMBRE de cada método.
public interface LibroRepository extends JpaRepository<Libro, String> {

    List<Libro> findByActivoTrue();

    List<Libro> findByCategoriaAndActivoTrue(CategoriaLibro categoria);

    List<Libro> findByRegionAndActivoTrue(RegionLibro region);

    List<Libro> findByCategoriaAndRegionAndActivoTrue(CategoriaLibro categoria, RegionLibro region);
}

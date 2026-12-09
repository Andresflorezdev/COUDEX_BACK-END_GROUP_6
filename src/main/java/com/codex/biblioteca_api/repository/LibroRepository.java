package com.codex.biblioteca_api.repository;

import com.codex.biblioteca_api.model.CategoriaLibro;
import com.codex.biblioteca_api.model.Libro;
import com.codex.biblioteca_api.model.RegionLibro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

import java.util.List;
import java.util.Optional;

// JpaRepository<Libro, String>: el segundo tipo es el de la clave primaria (id_libro es varchar -> String).
// El CRUD básico (save, findById, findAll, existsById, deleteById) ya viene incluido.
// Spring arma las consultas a partir del NOMBRE de cada método.
public interface LibroRepository extends JpaRepository<Libro, String>, JpaSpecificationExecutor<Libro> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select l from Libro l where l.idLibro = :idLibro")
    Optional<Libro> buscarPorIdConBloqueo(@Param("idLibro") String idLibro);

    List<Libro> findByActivoTrue();

    List<Libro> findByCategoriaAndActivoTrue(CategoriaLibro categoria);

    List<Libro> findByRegionAndActivoTrue(RegionLibro region);

    List<Libro> findByCategoriaAndRegionAndActivoTrue(CategoriaLibro categoria, RegionLibro region);

    List<Libro> findByCategoria(CategoriaLibro categoria);

    List<Libro> findByRegion(RegionLibro region);

    List<Libro> findByCategoriaAndRegion(CategoriaLibro categoria, RegionLibro region);
}

package com.codex.biblioteca_api.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "libro")
public class Libro {

    // El id es un varchar(10) que asigna quien crea el libro (ej. "L001"),
    // por eso NO lleva @GeneratedValue (a diferencia de Usuario o PedidoUsuario).
    @Id
    @Column(name = "id_libro", length = 10)
    private String idLibro;

    @Column(name = "titulo", nullable = false, length = 200)
    private String titulo;

    @Column(name = "autor", nullable = false, length = 150)
    private String autor;

    @Column(name = "descripcion", columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "editorial", length = 150)
    private String editorial;

    @Column(name = "formato", length = 80)
    private String formato;

    @Column(name = "paginas")
    private Integer paginas;

    @Column(name = "idioma", length = 60)
    private String idioma;

    @Column(name = "fecha_publicacion")
    private LocalDate fechaPublicacion;

    // Mismo patrón que el rol de Usuario: enum de Java + ENUM nativo de PostgreSQL.
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "categoria", nullable = false)
    private CategoriaLibro categoria;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "region", nullable = false)
    private RegionLibro region;

    // BigDecimal (y no double) para dinero: evita errores de redondeo.
    @Column(name = "precio", nullable = false, precision = 10, scale = 2)
    private BigDecimal precio;

    @Column(name = "stock", nullable = false)
    private Integer stock;

    // Imagen frontal (portada). Es la imagen principal y la única que tenían los libros antiguos.
    @Column(name = "imagen_url", columnDefinition = "TEXT")
    private String imagenUrl;

    // Fotografía del libro visto de lado. Opcional.
    @Column(name = "imagen_lateral_url", columnDefinition = "TEXT")
    private String imagenLateralUrl;

    // Fotografía del libro abierto, mostrando su interior. Opcional.
    @Column(name = "imagen_abierta_url", columnDefinition = "TEXT")
    private String imagenAbiertaUrl;

    @Column(name = "activo")
    private Boolean activo = true;

    @OneToMany(mappedBy = "libro")
    @JsonIgnore
    private List<DetallePedido> detallesPedido = new ArrayList<>();

    @PrePersist
    void antesDeGuardar() {
        if (activo == null) {
            activo = true;
        }
    }

    public Libro() {}

    // ---- Getters y setters ----
    public String getIdLibro() { return idLibro; }
    public void setIdLibro(String idLibro) { this.idLibro = idLibro; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getAutor() { return autor; }
    public void setAutor(String autor) { this.autor = autor; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getEditorial() { return editorial; }
    public void setEditorial(String editorial) { this.editorial = editorial; }

    public String getFormato() { return formato; }
    public void setFormato(String formato) { this.formato = formato; }

    public Integer getPaginas() { return paginas; }
    public void setPaginas(Integer paginas) { this.paginas = paginas; }

    public String getIdioma() { return idioma; }
    public void setIdioma(String idioma) { this.idioma = idioma; }

    public LocalDate getFechaPublicacion() { return fechaPublicacion; }
    public void setFechaPublicacion(LocalDate fechaPublicacion) { this.fechaPublicacion = fechaPublicacion; }

    public CategoriaLibro getCategoria() { return categoria; }
    public void setCategoria(CategoriaLibro categoria) { this.categoria = categoria; }

    public RegionLibro getRegion() { return region; }
    public void setRegion(RegionLibro region) { this.region = region; }

    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal precio) { this.precio = precio; }

    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }

    public String getImagenUrl() { return imagenUrl; }
    public void setImagenUrl(String imagenUrl) { this.imagenUrl = imagenUrl; }

    public String getImagenLateralUrl() { return imagenLateralUrl; }
    public void setImagenLateralUrl(String imagenLateralUrl) { this.imagenLateralUrl = imagenLateralUrl; }

    public String getImagenAbiertaUrl() { return imagenAbiertaUrl; }
    public void setImagenAbiertaUrl(String imagenAbiertaUrl) { this.imagenAbiertaUrl = imagenAbiertaUrl; }

    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }

    public List<DetallePedido> getDetallesPedido() { return detallesPedido; }
}

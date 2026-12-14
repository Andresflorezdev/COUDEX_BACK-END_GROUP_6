package com.codex.biblioteca_api.dto;

import com.codex.biblioteca_api.model.CategoriaLibro;
import com.codex.biblioteca_api.model.RegionLibro;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDate;

// Datos que la API devuelve al cliente (así no se expone la entidad directamente).
public class LibroResponseDTO {

    private String idLibro;
    private String titulo;
    private String autor;
    private String descripcion;
    private String editorial;
    private String formato;
    private Integer paginas;
    private String idioma;
    private LocalDate fechaPublicacion;
    private Integer anio;
    private CategoriaLibro categoria;
    private RegionLibro region;
    private BigDecimal precio;
    private Integer stock;
    private String imagenUrl;
    private String imagenLateralUrl;
    private String imagenAbiertaUrl;
    private Boolean activo;

    public LibroResponseDTO() {}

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

    @JsonProperty("año")
    public Integer getAnio() { return anio; }
    @JsonProperty("año")
    public void setAnio(Integer anio) { this.anio = anio; }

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
}

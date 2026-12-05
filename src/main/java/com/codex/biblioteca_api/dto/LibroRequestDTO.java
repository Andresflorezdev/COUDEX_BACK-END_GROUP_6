package com.codex.biblioteca_api.dto;

import com.codex.biblioteca_api.model.CategoriaLibro;
import com.codex.biblioteca_api.model.RegionLibro;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

// Datos que llegan en el cuerpo (JSON) al crear o actualizar un libro.
// Las anotaciones de validación se activan con @Valid en el controlador.
public class LibroRequestDTO {

    // Solo se usa al crear (POST). En el PUT se ignora: manda el id de la URL.
    private String idLibro;

    @NotBlank(message = "El título es obligatorio")
    @Size(max = 200, message = "El título no puede superar 200 caracteres")
    private String titulo;

    @NotBlank(message = "El autor es obligatorio")
    @Size(max = 150, message = "El autor no puede superar 150 caracteres")
    private String autor;

    private String descripcion;

    @Size(max = 150, message = "La editorial no puede superar 150 caracteres")
    private String editorial;

    @Size(max = 80, message = "El formato no puede superar 80 caracteres")
    private String formato;

    @Min(value = 1, message = "El número de páginas debe ser mayor que cero")
    private Integer paginas;

    @Size(max = 60, message = "El idioma no puede superar 60 caracteres")
    private String idioma;

    @Min(value = 1000, message = "El año debe ser válido")
    @Max(value = 9999, message = "El año debe ser válido")
    private Integer anio;

    private LocalDate fechaPublicacion;

    @NotNull(message = "La categoría es obligatoria")
    private CategoriaLibro categoria;

    @NotNull(message = "La región es obligatoria")
    private RegionLibro region;

    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.0", message = "El precio no puede ser negativo")
    private BigDecimal precio;

    @NotNull(message = "El stock es obligatorio")
    @Min(value = 0, message = "El stock no puede ser negativo")
    private Integer stock;

    private String imagenUrl;

    private Boolean activo;

    public LibroRequestDTO() {}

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

    @JsonProperty("año")
    public Integer getAnio() { return anio; }
    @JsonProperty("año")
    public void setAnio(Integer anio) { this.anio = anio; }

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

    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }
}

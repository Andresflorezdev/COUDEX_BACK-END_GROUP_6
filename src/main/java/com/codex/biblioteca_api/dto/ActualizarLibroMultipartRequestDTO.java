package com.codex.biblioteca_api.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.web.multipart.MultipartFile;

/** Formulario multipart para editar un libro y, opcionalmente, cambiar su portada. */
@Schema(description = "Datos del libro y archivo opcional de portada para actualizar un libro")
public class ActualizarLibroMultipartRequestDTO extends LibroRequestDTO {

    @Schema(type = "string", format = "binary", description = "Nueva portada opcional (PNG, JPEG, GIF, WebP, AVIF, HEIC, BMP, TIFF, ICO o SVG; máximo 5 MB)")
    private MultipartFile imagen;

    public MultipartFile getImagen() {
        return imagen;
    }

    public void setImagen(MultipartFile imagen) {
        this.imagen = imagen;
    }

    @Override
    @JsonIgnore
    @Schema(hidden = true)
    public String getImagenUrl() {
        return super.getImagenUrl();
    }
}

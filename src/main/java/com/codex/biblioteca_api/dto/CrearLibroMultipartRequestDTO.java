package com.codex.biblioteca_api.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.multipart.MultipartFile;

/** Formulario multipart para crear un libro con su portada. */
@Schema(description = "Datos del libro y archivo de portada para crear un libro")
public class CrearLibroMultipartRequestDTO extends LibroRequestDTO {

    @NotNull(message = "La imagen del libro es obligatoria")
    @Schema(type = "string", format = "binary", description = "Portada del libro (PNG, JPEG, GIF, WebP, AVIF, HEIC, BMP, TIFF, ICO o SVG; máximo 5 MB)", requiredMode = Schema.RequiredMode.REQUIRED)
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

package com.codex.biblioteca_api.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.multipart.MultipartFile;

/** Formulario multipart para crear un libro con su portada. */
@Schema(description = "Datos del libro y archivo de portada para crear un libro")
public class CrearLibroMultipartRequestDTO extends LibroRequestDTO {

    @NotNull(message = "La imagen del libro es obligatoria")
    @Schema(type = "string", format = "binary", description = "Imagen frontal / portada del libro (PNG, JPEG, GIF, WebP, AVIF, HEIC, BMP, TIFF, ICO o SVG; máximo 5 MB)", requiredMode = Schema.RequiredMode.REQUIRED)
    private MultipartFile imagen;

    @Schema(type = "string", format = "binary", description = "Fotografía lateral del libro (opcional; mismos formatos y máximo 5 MB)")
    private MultipartFile imagenLateral;

    @Schema(type = "string", format = "binary", description = "Fotografía del libro abierto (opcional; mismos formatos y máximo 5 MB)")
    private MultipartFile imagenAbierta;

    public MultipartFile getImagenLateral() {
        return imagenLateral;
    }

    public void setImagenLateral(MultipartFile imagenLateral) {
        this.imagenLateral = imagenLateral;
    }

    public MultipartFile getImagenAbierta() {
        return imagenAbierta;
    }

    public void setImagenAbierta(MultipartFile imagenAbierta) {
        this.imagenAbierta = imagenAbierta;
    }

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

    @Override
    @JsonIgnore
    @Schema(hidden = true)
    public String getImagenLateralUrl() {
        return super.getImagenLateralUrl();
    }

    @Override
    @JsonIgnore
    @Schema(hidden = true)
    public String getImagenAbiertaUrl() {
        return super.getImagenAbiertaUrl();
    }
}

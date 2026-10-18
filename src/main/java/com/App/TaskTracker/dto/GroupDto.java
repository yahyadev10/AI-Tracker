package com.App.TaskTracker.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "DTO pour un groupe d'activités")
public class GroupDto {

    @Schema(description = "ID unique du groupe", example = "1")
    private Long id;

    @NotBlank(message = "Le nom du groupe est obligatoire")
    @Schema(description = "Nom du groupe", example = "Travail", required = true)
    private String name;

    @NotBlank(message = "La couleur est obligatoire")
    @Schema(description = "Couleur hexadécimale du groupe", example = "#8B5CF6", required = true)
    private String color;

    @NotNull(message = "La priorité est obligatoire")
    @Min(value = 0, message = "La priorité doit être entre 0 et 1")
    @Max(value = 1, message = "La priorité doit être entre 0 et 1")
    @Schema(description = "Priorité du groupe (0-1)", example = "0.8", required = true)
    private Double priority;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "Date de création", example = "2024-01-15 10:30:00")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "Date de dernière modification", example = "2024-01-15 14:30:00")
    private LocalDateTime updatedAt;

    @Schema(description = "Nombre d'activités dans ce groupe", example = "5")
    private Long activityCount;

    @Schema(description = "Temps total en minutes pour ce groupe", example = "120")
    private Long totalDuration;
}
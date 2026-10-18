package com.App.TaskTracker.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Builder;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "DTO pour une activité")
public class ActivityDto {

    @Schema(description = "ID unique de l'activité", example = "1")
    private Long id;

    @NotBlank(message = "Le nom de l'activité est obligatoire")
    @Schema(description = "Nom de l'activité", example = "Développement web", required = true)
    private String name;

    @Schema(description = "Texte brut de l'activité", example = "2h développement web")
    private String rawText;

    @Schema(description = "Note/Commentaire personnel sur l'activité", example = "Très productif aujourd'hui")
    private String note;

    @NotNull(message = "La durée est obligatoire")
    @Min(value = 1, message = "La durée doit être au moins de 1 minute")
    @Schema(description = "Durée en minutes", example = "120", required = true)
    private Integer duration;


    @NotNull(message = "La date est obligatoire")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "Date de l'activité", example = "2024-01-15", required = true)
    private LocalDate date;

    @NotNull(message = "Le type d'activité (positive/négative) est obligatoire")
    @Schema(description = "Activité positive ou négative", example = "true", required = true)
    private Boolean isPositive;

    @NotNull(message = "La priorité est obligatoire")
    @Min(value = 0, message = "La priorité doit être entre 0 et 2")
    @Max(value = 2, message = "La priorité doit être entre 0 et 2")
    @Schema(description = "Taux/Priorité de l'activité (0-2) - Peut dépasser 1 selon système SDR", example = "1.25", required = true)
    private Double priority;

    @NotNull(message = "Le groupe est obligatoire")
    @Schema(description = "ID du groupe", example = "1", required = true)
    private Long groupId;

    @Schema(description = "Nom du groupe", example = "Travail")
    private String groupName;

    @Schema(description = "Couleur du groupe", example = "#8B5CF6")
    private String groupColor;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "Date de création", example = "2024-01-15 10:30:00")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "Date de dernière modification", example = "2024-01-15 14:30:00")
    private LocalDateTime updatedAt;
}
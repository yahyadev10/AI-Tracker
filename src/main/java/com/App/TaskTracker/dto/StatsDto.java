package com.App.TaskTracker.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Builder;

import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "DTO pour les statistiques")
public class StatsDto {

    @Schema(description = "Temps total en minutes", example = "480")
    private Long totalTime;

    @Schema(description = "Temps positif en minutes", example = "360")
    private Long positiveTime;

    @Schema(description = "Temps négatif en minutes", example = "120")
    private Long negativeTime;

    @Schema(description = "Ratio positif en pourcentage", example = "75.0")
    private Double ratio;

    @Schema(description = "Nombre total d'activités", example = "12")
    private Long totalActivities;

    @Schema(description = "Nombre d'activités positives", example = "9")
    private Long positiveActivities;

    @Schema(description = "Nombre d'activités négatives", example = "3")
    private Long negativeActivities;

    @Schema(description = "Statistiques par groupe")
    private Map<String, GroupStatsDto> groupStats;

    @Schema(description = "Statistiques par jour de la semaine")
    private List<WeekdayStatsDto> weekdayStats;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Statistiques d'un groupe")
    public static class GroupStatsDto {
        @Schema(description = "Temps total en minutes", example = "120")
        private Long totalTime;

        @Schema(description = "Nombre d'activités", example = "5")
        private Long activityCount;

        @Schema(description = "Ratio positif en pourcentage", example = "80.0")
        private Double ratio;

        @Schema(description = "Priorité moyenne", example = "0.8")
        private Double avgPriority;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Statistiques d'un jour de la semaine")
    public static class WeekdayStatsDto {
        @Schema(description = "Nom du jour", example = "Lundi")
        private String day;

        @Schema(description = "Temps total en heures", example = "8.5")
        private Double totalTime;

        @Schema(description = "Ratio positif en pourcentage", example = "75.0")
        private Double ratio;

        @Schema(description = "Nombre d'activités", example = "6")
        private Long activities;
    }
}
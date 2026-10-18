package com.App.TaskTracker.controller;

import com.App.TaskTracker.dto.ActivityDto;
import com.App.TaskTracker.dto.StatsDto;
import com.App.TaskTracker.service.ActivityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/activities")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Activities", description = "API de gestion des activités")
@CrossOrigin(origins = "*")
public class ActivityController {

    private final ActivityService activityService;

    // ==========================================
    // 🔴 SIMULATION ERREUR 500 - TEMPORAIRE POUR TEST
    // Mettre à false pour désactiver la simulation
    private static final boolean SIMULATE_ERROR_500 = false;
    // ==========================================

    @Operation(summary = "Créer une nouvelle activité")
    @PostMapping
    public ResponseEntity<ActivityDto> createActivity(@Valid @RequestBody ActivityDto activityDto) {
        log.info("Création d'une nouvelle activité: {}", activityDto.getName());
        ActivityDto createdActivity = activityService.createActivity(activityDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdActivity);
    }

    @Operation(summary = "Créer des activités à partir de texte")
    @PostMapping("/parse")
    public ResponseEntity<List<ActivityDto>> createActivitiesFromText(@RequestBody String text) {
        log.info("Création d'activités à partir de texte");
        List<ActivityDto> activities = activityService.createActivitiesFromText(text);
        return ResponseEntity.status(HttpStatus.CREATED).body(activities);
    }

    @Operation(summary = "Lister toutes les activités")
    @GetMapping
    public ResponseEntity<List<ActivityDto>> getAllActivities() {
        // 🔴 SIMULATION ERREUR 500 - À ENLEVER APRÈS TEST
        if (SIMULATE_ERROR_500) {
            log.error("🔴 SIMULATION: Retour d'erreur 500 pour test retry logic");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
        // FIN SIMULATION 🔴

        List<ActivityDto> activities = activityService.findAll();
        return ResponseEntity.ok(activities);
    }

    @Operation(summary = "Récupérer une activité par ID")
    @GetMapping("/{id}")
    public ResponseEntity<ActivityDto> getActivityById(@PathVariable Long id) {
        return activityService.findById(id)
                .map(activity -> ResponseEntity.ok(activity))
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Récupérer les activités d'aujourd'hui")
    @GetMapping("/today")
    public ResponseEntity<List<ActivityDto>> getTodayActivities() {
        List<ActivityDto> activities = activityService.findTodayActivities();
        return ResponseEntity.ok(activities);
    }

    @Operation(summary = "Récupérer les activités par date")
    @GetMapping("/date/{date}")
    public ResponseEntity<List<ActivityDto>> getActivitiesByDate(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<ActivityDto> activities = activityService.findByDate(date);
        return ResponseEntity.ok(activities);
    }

    @Operation(summary = "Récupérer les activités entre deux dates")
    @GetMapping("/period")
    public ResponseEntity<List<ActivityDto>> getActivitiesByPeriod(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<ActivityDto> activities = activityService.findByDateBetween(startDate, endDate);
        return ResponseEntity.ok(activities);
    }

    @Operation(summary = "Mettre à jour une activité")
    @PutMapping("/{id}")
    public ResponseEntity<ActivityDto> updateActivity(@PathVariable Long id, @Valid @RequestBody ActivityDto activityDto) {
        try {
            ActivityDto updatedActivity = activityService.updateActivity(id, activityDto);
            return ResponseEntity.ok(updatedActivity);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @Operation(summary = "Supprimer une activité")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteActivity(@PathVariable Long id) {
        try {
            activityService.deleteActivity(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @Operation(summary = "Statistiques d'aujourd'hui")
    @GetMapping("/stats/today")
    public ResponseEntity<StatsDto> getTodayStats() {
        StatsDto stats = activityService.getTodayStats();
        return ResponseEntity.ok(stats);
    }

    @Operation(summary = "Statistiques de la semaine")
    @GetMapping("/stats/week")
    public ResponseEntity<StatsDto> getWeekStats() {
        StatsDto stats = activityService.getWeekStats();
        return ResponseEntity.ok(stats);
    }

    @Operation(summary = "Statistiques du mois")
    @GetMapping("/stats/month")
    public ResponseEntity<StatsDto> getMonthStats() {
        StatsDto stats = activityService.getMonthStats();
        return ResponseEntity.ok(stats);
    }

    @Operation(summary = "Récupérer les activités par groupe", description = "Récupère toutes les activités d'un groupe")
    @ApiResponse(responseCode = "200", description = "Activités du groupe récupérées avec succès")
    @GetMapping("/group/{groupId}")
    public ResponseEntity<List<ActivityDto>> getActivitiesByGroup(
            @Parameter(description = "ID du groupe") @PathVariable Long groupId) {
        List<ActivityDto> activities = activityService.findByGroupId(groupId);
        return ResponseEntity.ok(activities);
    }

    @Operation(summary = "Récupérer les activités par type", description = "Récupère les activités positives ou négatives")
    @ApiResponse(responseCode = "200", description = "Activités récupérées avec succès")
    @GetMapping("/type/{isPositive}")
    public ResponseEntity<List<ActivityDto>> getActivitiesByType(
            @Parameter(description = "Type d'activité (true = positive, false = négative)") @PathVariable Boolean isPositive) {
        List<ActivityDto> activities = activityService.findByIsPositive(isPositive);
        return ResponseEntity.ok(activities);
    }

    @Operation(summary = "Rechercher des activités", description = "Recherche des activités par terme")
    @ApiResponse(responseCode = "200", description = "Résultats de recherche récupérés avec succès")
    @GetMapping("/search")
    public ResponseEntity<List<ActivityDto>> searchActivities(
            @Parameter(description = "Terme de recherche") @RequestParam String term) {
        List<ActivityDto> activities = activityService.searchActivities(term);
        return ResponseEntity.ok(activities);
    }

    @Operation(summary = "Statistiques personnalisées", description = "Récupère les statistiques pour une période donnée")
    @ApiResponse(responseCode = "200", description = "Statistiques récupérées avec succès")
    @GetMapping("/stats/custom")
    public ResponseEntity<StatsDto> getCustomStats(
            @Parameter(description = "Date de début (yyyy-MM-dd)") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "Date de fin (yyyy-MM-dd)") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        StatsDto stats = activityService.getGlobalStats(startDate, endDate);
        return ResponseEntity.ok(stats);
    }

    @Operation(summary = "Statistiques par jour de la semaine sur une période", description = "Récupère les stats par jour de la semaine pour une période donnée")
    @GetMapping("/weekday-stats")
    public ResponseEntity<List<Object[]>> getWeekdayStats(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) java.time.LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) java.time.LocalDate endDate) {
        return ResponseEntity.ok(activityService.getWeekdayStats(startDate, endDate));
    }

    @Operation(summary = "Évolution des groupes par période", description = "Récupère l'évolution des groupes (somme des durées par groupe) groupée par jour, semaine, mois ou année pour une période donnée")
    @GetMapping("/group-evolution-period")
    public ResponseEntity<List<Object[]>> getGroupEvolutionByPeriod(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam String period) {
        return ResponseEntity.ok(activityService.getGroupEvolutionByPeriod(startDate, endDate, period));
    }

    // Remplacer les anciens endpoints par un endpoint générique
    @Operation(summary = "Statistiques groupées par période", description = "Récupère les stats groupées par jour, semaine, mois ou année pour une période donnée")
    @GetMapping("/stats/period")
    public ResponseEntity<java.util.List<java.lang.Object[]>> getStatsByPeriod(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) java.time.LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) java.time.LocalDate endDate,
            @RequestParam String groupBy) {
        return ResponseEntity.ok(activityService.getStatsByPeriod(startDate, endDate, groupBy));
    }
    // Supprimer ou commenter les anciens endpoints getStatsByWeek et getStatsByMonth

    @Operation(summary = "Historique des activités filtré", description = "Récupère l'historique des activités avec filtrage par période et optionnellement par groupe")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Historique récupéré avec succès"),
        @ApiResponse(responseCode = "400", description = "Paramètres invalides")
    })
    @GetMapping("/history")
    public ResponseEntity<List<ActivityDto>> getActivityHistory(
            @Parameter(description = "Date de début (yyyy-MM-dd)") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "Date de fin (yyyy-MM-dd)") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @Parameter(description = "ID du groupe (optionnel)") @RequestParam(required = false) Long groupId,
            @Parameter(description = "Type d'activité (optionnel): true=positive, false=negative") @RequestParam(required = false) Boolean isPositive,
            @Parameter(description = "Limite de résultats (défaut: 100)") @RequestParam(defaultValue = "100") int limit) {

        // 🔴 SIMULATION ERREUR 500 - À ENLEVER APRÈS TEST
        if (SIMULATE_ERROR_500) {
            log.error("🔴 SIMULATION: Retour d'erreur 500 pour test retry logic sur /history");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
        // FIN SIMULATION 🔴

        log.info("Récupération de l'historique: {} à {}, groupId={}, isPositive={}, limit={}",
                startDate, endDate, groupId, isPositive, limit);

        List<ActivityDto> activities = activityService.getActivityHistory(startDate, endDate, groupId, isPositive, limit);
        return ResponseEntity.ok(activities);
    }
}
package com.App.TaskTracker.service;

import com.App.TaskTracker.dto.ActivityDto;
import com.App.TaskTracker.dto.StatsDto;
import com.App.TaskTracker.model.Activity;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ActivityService {

    /**
     * Créer une nouvelle activité
     */
    ActivityDto createActivity(ActivityDto activityDto);

    /**
     * Créer plusieurs activités à partir d'un texte parsé
     */
    List<ActivityDto> createActivitiesFromText(String text);

    /**
     * Mettre à jour une activité existante
     */
    ActivityDto updateActivity(Long id, ActivityDto activityDto);

    /**
     * Supprimer une activité par ID
     */
    void deleteActivity(Long id);

    /**
     * Trouver une activité par ID
     */
    Optional<ActivityDto> findById(Long id);

    /**
     * Lister toutes les activités
     */
    List<ActivityDto> findAll();

    /**
     * Trouver les activités d'une date donnée
     */
    List<ActivityDto> findByDate(LocalDate date);

    /**
     * Trouver les activités d'aujourd'hui
     */
    List<ActivityDto> findTodayActivities();

    /**
     * Trouver les activités entre deux dates
     */
    List<ActivityDto> findByDateBetween(LocalDate startDate, LocalDate endDate);

    /**
     * Trouver les activités d'un groupe
     */
    List<ActivityDto> findByGroupId(Long groupId);

    /**
     * Trouver les activités positives ou négatives
     */
    List<ActivityDto> findByIsPositive(Boolean isPositive);

    /**
     * Rechercher des activités par terme
     */
    List<ActivityDto> searchActivities(String searchTerm);

    /**
     * Obtenir les statistiques globales
     */
    StatsDto getGlobalStats(LocalDate startDate, LocalDate endDate);

    /**
     * Obtenir les statistiques d'aujourd'hui
     */
    StatsDto getTodayStats();

    /**
     * Obtenir les statistiques de la semaine
     */
    StatsDto getWeekStats();

    /**
     * Obtenir les statistiques du mois
     */
    StatsDto getMonthStats();

    /**
     * Parser un texte libre en activités
     */
    List<ActivityDto> parseTextToActivities(String text);

    /**
     * Convertir une entité en DTO
     */
    ActivityDto toDto(Activity activity);

    /**
     * Convertir un DTO en entité
     */
    Activity toEntity(ActivityDto activityDto);

    /**
     * Statistiques par jour de la semaine sur une période
     */
    java.util.List<java.lang.Object[]> getWeekdayStats(java.time.LocalDate startDate, java.time.LocalDate endDate);

    /**
     * Évolution des groupes sur une période
     */
    java.util.List<java.lang.Object[]> getGroupEvolution(java.time.LocalDate startDate, java.time.LocalDate endDate);

    /**
     * Évolution des groupes par période (jour, semaine, mois, année)
     */
    java.util.List<java.lang.Object[]> getGroupEvolutionByPeriod(java.time.LocalDate startDate, java.time.LocalDate endDate, String period);

    /**
     * Statistiques groupées par période (jour, semaine, mois, année)
     */
    java.util.List<java.lang.Object[]> getStatsByPeriod(java.time.LocalDate startDate, java.time.LocalDate endDate, String groupBy);

    /**
     * Récupérer l'historique des activités avec filtrage avancé
     * @param startDate Date de début
     * @param endDate Date de fin
     * @param groupId ID du groupe (optionnel)
     * @param isPositive Type d'activité (optionnel)
     * @param limit Limite de résultats
     * @return Liste des activités filtrées et triées par date décroissante
     */
    List<ActivityDto> getActivityHistory(java.time.LocalDate startDate, java.time.LocalDate endDate, Long groupId, Boolean isPositive, int limit);
}
package com.App.TaskTracker.repository;

import com.App.TaskTracker.model.Activity;
import com.App.TaskTracker.model.Group;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ActivityRepository extends JpaRepository<Activity, Long> {

    /**
     * Trouve toutes les activités d'une date donnée
     */
    List<Activity> findByDate(LocalDate date);

    /**
     * Trouve toutes les activités entre deux dates
     */
    List<Activity> findByDateBetween(LocalDate startDate, LocalDate endDate);

    /**
     * Trouve toutes les activités d'un groupe
     */
    List<Activity> findByGroup(Group group);

    /**
     * Trouve toutes les activités d'un groupe par ID
     */
    List<Activity> findByGroupId(Long groupId);

    /**
     * Trouve les activités positives ou négatives
     */
    List<Activity> findByIsPositive(Boolean isPositive);

    /**
     * Trouve les activités d'aujourd'hui
     */
    @Query("SELECT a FROM Activity a WHERE a.date = CURRENT_DATE ORDER BY a.createdAt DESC")
    List<Activity> findTodayActivities();

    /**
     * Trouve les activités d'une semaine donnée
     */
    @Query("SELECT a FROM Activity a WHERE a.date >= :startDate AND a.date <= :endDate ORDER BY a.date DESC, a.createdAt DESC")
    List<Activity> findActivitiesInWeek(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    /**
     * Calcule la somme des durées par groupe
     */
    @Query("SELECT a.group.name, SUM(a.duration) FROM Activity a GROUP BY a.group.id, a.group.name ORDER BY a.group.name")
    List<Object[]> sumDurationByGroup();

    /**
     * Calcule la somme des durées par groupe pour une période donnée
     */
    @Query("SELECT a.group.name, SUM(a.duration) FROM Activity a WHERE a.date >= :startDate AND a.date <= :endDate GROUP BY a.group.id, a.group.name ORDER BY a.group.name")
    List<Object[]> sumDurationByGroupBetweenDates(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    /**
     * Trouve les activités avec une priorité supérieure à la valeur donnée
     */
    List<Activity> findByPriorityGreaterThan(Double priority);

    /**
     * Statistiques par jour de la semaine (native PostgreSQL)
     */
    @Query(value = "SELECT EXTRACT(DOW FROM a.date) as dayOfWeek, " +
           "SUM(a.duration) as totalDuration, " +
           "SUM(CASE WHEN a.is_positive = true THEN a.duration ELSE 0 END) as positiveDuration, " +
           "COUNT(a.id) as activityCount " +
           "FROM activities a " +
           "WHERE a.date >= :startDate AND a.date <= :endDate " +
           "GROUP BY EXTRACT(DOW FROM a.date) " +
           "ORDER BY EXTRACT(DOW FROM a.date)",
           nativeQuery = true)
    List<Object[]> getWeekdayStats(@Param("startDate") java.time.LocalDate startDate, @Param("endDate") java.time.LocalDate endDate);

    /**
     * Statistiques globales pour une période
     */
    @Query("SELECT " +
           "COUNT(a) as totalActivities, " +
           "SUM(a.duration) as totalDuration, " +
           "SUM(CASE WHEN a.isPositive = true THEN a.duration ELSE 0 END) as positiveDuration, " +
           "SUM(CASE WHEN a.isPositive = false THEN a.duration ELSE 0 END) as negativeDuration, " +
           "COUNT(CASE WHEN a.isPositive = true THEN 1 END) as positiveCount, " +
           "COUNT(CASE WHEN a.isPositive = false THEN 1 END) as negativeCount " +
           "FROM Activity a " +
           "WHERE a.date >= :startDate AND a.date <= :endDate")
    List<Object[]> getGlobalStats(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    /**
     * Trouve les activités récentes avec pagination
     */
    @Query("SELECT a FROM Activity a ORDER BY a.date DESC, a.createdAt DESC")
    List<Activity> findRecentActivities();

    /**
     * Recherche dans le nom et rawText
     */
    @Query("SELECT a FROM Activity a WHERE " +
           "LOWER(a.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(a.rawText) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<Activity> searchActivities(@Param("searchTerm") String searchTerm);

    /**
     * Statistiques par jour sur une période (pour le frontend)
     */
    @Query(value = "SELECT a.date as day, " +
           "SUM(a.duration) as totalDuration, " +
           "SUM(CASE WHEN a.is_positive = true THEN a.duration ELSE 0 END) as positiveDuration, " +
           "COUNT(a.id) as activityCount " +
           "FROM activities a " +
           "WHERE a.date >= :startDate AND a.date <= :endDate " +
           "GROUP BY a.date ORDER BY a.date",
           nativeQuery = true)
    java.util.List<Object[]> getStatsByWeek(@Param("startDate") java.time.LocalDate startDate, @Param("endDate") java.time.LocalDate endDate);

    /**
     * Statistiques par mois sur une période
     */
    @Query(value = "SELECT DATE_TRUNC('month', a.date) as month, " +
           "SUM(a.duration) as totalDuration, " +
           "SUM(CASE WHEN a.is_positive = true THEN a.duration ELSE 0 END) as positiveDuration, " +
           "COUNT(a.id) as activityCount " +
           "FROM activities a " +
           "WHERE a.date >= :startDate AND a.date <= :endDate " +
           "GROUP BY month ORDER BY month",
           nativeQuery = true)
    java.util.List<Object[]> getStatsByMonth(@Param("startDate") java.time.LocalDate startDate, @Param("endDate") java.time.LocalDate endDate);

    /**
     * Statistiques groupées par période (jour, semaine, mois, année)
     */
    @Query(value = "SELECT " +
           "CASE WHEN :groupBy = 'day' THEN a.date " +
           "     WHEN :groupBy = 'week' THEN DATE_TRUNC('week', a.date) " +
           "     WHEN :groupBy = 'month' THEN DATE_TRUNC('month', a.date) " +
           "     WHEN :groupBy = 'year' THEN DATE_TRUNC('year', a.date) " +
           "END as period, " +
           "SUM(a.duration) as totalDuration, " +
           "SUM(CASE WHEN a.is_positive = true THEN a.duration ELSE 0 END) as positiveDuration, " +
           "COUNT(a.id) as activityCount " +
           "FROM activities a " +
           "WHERE a.date >= :startDate AND a.date <= :endDate " +
           "GROUP BY period ORDER BY period",
           nativeQuery = true)
    java.util.List<Object[]> getStatsByPeriod(@Param("startDate") java.time.LocalDate startDate, @Param("endDate") java.time.LocalDate endDate, @Param("groupBy") String groupBy);

    /**
     * Évolution des groupes par période (jour, semaine, mois, année)
     */
    @Query(value = "SELECT " +
            "CASE WHEN :period = 'day' THEN a.date " +
            "     WHEN :period = 'week' THEN DATE_TRUNC('week', a.date) " +
            "     WHEN :period = 'month' THEN DATE_TRUNC('month', a.date) " +
            "     WHEN :period = 'year' THEN DATE_TRUNC('year', a.date) " +
            "END as period, " +
            "a.group_id, g.name, g.color, " +
            "SUM(a.duration) as totalDuration, " +
            "SUM(CASE WHEN a.is_positive = true THEN a.duration ELSE 0 END) as positiveDuration, " +
            "COUNT(a.id) as activityCount " +
            "FROM activities a " +
            "JOIN groups g ON a.group_id = g.id " +
            "WHERE a.date >= :startDate AND a.date <= :endDate " +
            "GROUP BY period, a.group_id, g.name, g.color " +
            "ORDER BY period, g.name",
            nativeQuery = true)
    java.util.List<java.lang.Object[]> getGroupEvolutionByPeriod(@Param("startDate") java.time.LocalDate startDate, @Param("endDate") java.time.LocalDate endDate, @Param("period") String period);

    /**
     * Récupérer l'historique des activités avec filtrage avancé
     */
    @Query("SELECT a FROM Activity a " +
           "WHERE a.date >= :startDate AND a.date <= :endDate " +
           "AND (:groupId IS NULL OR a.group.id = :groupId) " +
           "AND (:isPositive IS NULL OR a.isPositive = :isPositive) " +
           "ORDER BY a.date DESC, a.createdAt DESC")
    List<Activity> findActivityHistory(@Param("startDate") java.time.LocalDate startDate,
                                     @Param("endDate") java.time.LocalDate endDate,
                                     @Param("groupId") Long groupId,
                                     @Param("isPositive") Boolean isPositive,
                                     Pageable pageable);
}
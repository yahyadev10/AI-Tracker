package com.App.TaskTracker.repository;

import com.App.TaskTracker.model.Group;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GroupRepository extends JpaRepository<Group, Long> {

    /**
     * Recherche un groupe par son nom (case insensitive)
     */
    Optional<Group> findByNameIgnoreCase(String name);

    /**
     * Vérifie si un groupe avec ce nom existe déjà
     */
    boolean existsByNameIgnoreCase(String name);

    /**
     * Trouve tous les groupes triés par priorité décroissante
     */
    List<Group> findAllByOrderByPriorityDesc();

    /**
     * Trouve tous les groupes triés par nom
     */
    List<Group> findAllByOrderByNameAsc();

    /**
     * Trouve les groupes avec une priorité supérieure à la valeur donnée
     */
    List<Group> findByPriorityGreaterThan(Double priority);

    /**
     * Compte le nombre d'activités par groupe
     */
    @Query("SELECT g.name, COUNT(a) FROM Group g LEFT JOIN g.activities a GROUP BY g.id, g.name ORDER BY g.name")
    List<Object[]> countActivitiesByGroup();

    /**
     * Trouve les groupes avec leurs statistiques d'activités
     */
    @Query("SELECT g, COUNT(a), COALESCE(SUM(a.duration), 0) FROM Group g LEFT JOIN g.activities a GROUP BY g")
    List<Object[]> findGroupsWithActivityStats();

    /**
     * Trouve un groupe avec toutes ses activités
     */
    @Query("SELECT g FROM Group g LEFT JOIN FETCH g.activities WHERE g.id = :id")
    Optional<Group> findByIdWithActivities(@Param("id") Long id);

    /**
     * Somme des durées par groupe sur une période donnée
     */
    @Query("SELECT g.name, COALESCE(SUM(a.duration), 0) FROM Group g LEFT JOIN g.activities a ON a.group = g AND a.date >= :startDate AND a.date <= :endDate GROUP BY g.id, g.name ORDER BY g.name")
    List<Object[]> sumDurationByGroupBetweenDates(@Param("startDate") java.time.LocalDate startDate, @Param("endDate") java.time.LocalDate endDate);
}
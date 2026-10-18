package com.App.TaskTracker.service;

import com.App.TaskTracker.dto.GroupDto;
import com.App.TaskTracker.model.Group;

import java.util.List;
import java.util.Optional;

public interface GroupService {

    /**
     * Créer un nouveau groupe
     */
    GroupDto createGroup(GroupDto groupDto);

    /**
     * Mettre à jour un groupe existant
     */
    GroupDto updateGroup(Long id, GroupDto groupDto);

    /**
     * Supprimer un groupe par ID
     */
    void deleteGroup(Long id);

    /**
     * Trouver un groupe par ID
     */
    Optional<GroupDto> findById(Long id);

    /**
     * Trouver un groupe par nom
     */
    Optional<GroupDto> findByName(String name);

    /**
     * Lister tous les groupes
     */
    List<GroupDto> findAll();

    /**
     * Lister tous les groupes triés par priorité
     */
    List<GroupDto> findAllByPriority();

    /**
     * Lister tous les groupes triés par nom
     */
    List<GroupDto> findAllByName();

    /**
     * Vérifier si un groupe existe par nom
     */
    boolean existsByName(String name);

    /**
     * Créer les groupes par défaut si aucun n'existe
     */
    void createDefaultGroups();

    /**
     * Obtenir les statistiques des groupes
     */
    List<GroupDto> getGroupsWithStats();

    /**
     * Obtenir les statistiques des groupes sur une période
     */
    java.util.List<com.App.TaskTracker.dto.GroupDto> getGroupsWithStatsPeriod(java.time.LocalDate startDate, java.time.LocalDate endDate);

    /**
     * Convertir une entité en DTO
     */
    GroupDto toDto(Group group);

    /**
     * Convertir un DTO en entité
     */
    Group toEntity(GroupDto groupDto);
}
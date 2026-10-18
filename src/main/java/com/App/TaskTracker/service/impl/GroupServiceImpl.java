package com.App.TaskTracker.service.impl;

import com.App.TaskTracker.dto.GroupDto;
import com.App.TaskTracker.model.Group;
import com.App.TaskTracker.repository.GroupRepository;
import com.App.TaskTracker.service.GroupService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class GroupServiceImpl implements GroupService {

    private final GroupRepository groupRepository;

    @Override
    public GroupDto createGroup(GroupDto groupDto) {
        log.info("Création d'un nouveau groupe: {}", groupDto.getName());

        if (existsByName(groupDto.getName())) {
            throw new IllegalArgumentException("Un groupe avec ce nom existe déjà: " + groupDto.getName());
        }

        Group group = toEntity(groupDto);
        group = groupRepository.save(group);

        log.info("Groupe créé avec succès: {}", group.getName());
        return toDto(group);
    }

    @Override
    public GroupDto updateGroup(Long id, GroupDto groupDto) {
        log.info("Mise à jour du groupe ID: {}", id);

        Group existingGroup = groupRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Groupe introuvable avec l'ID: " + id));

        if (!existingGroup.getName().equalsIgnoreCase(groupDto.getName()) &&
            existsByName(groupDto.getName())) {
            throw new IllegalArgumentException("Un groupe avec ce nom existe déjà: " + groupDto.getName());
        }

        existingGroup.setName(groupDto.getName());
        existingGroup.setColor(groupDto.getColor());
        existingGroup.setPriority(groupDto.getPriority());

        existingGroup = groupRepository.save(existingGroup);

        log.info("Groupe mis à jour avec succès: {}", existingGroup.getName());
        return toDto(existingGroup);
    }

    @Override
    public void deleteGroup(Long id) {
        log.info("Suppression du groupe ID: {}", id);

        Group group = groupRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Groupe introuvable avec l'ID: " + id));

        if (group.getActivities() != null && !group.getActivities().isEmpty()) {
            throw new IllegalStateException("Impossible de supprimer le groupe car il contient des activités");
        }

        groupRepository.delete(group);
        log.info("Groupe supprimé avec succès: {}", group.getName());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<GroupDto> findById(Long id) {
        return groupRepository.findById(id)
                .map(this::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<GroupDto> findByName(String name) {
        return groupRepository.findByNameIgnoreCase(name)
                .map(this::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<GroupDto> findAll() {
        return groupRepository.findAll()
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<GroupDto> findAllByPriority() {
        return groupRepository.findAllByOrderByPriorityDesc()
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<GroupDto> findAllByName() {
        return groupRepository.findAllByOrderByNameAsc()
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByName(String name) {
        return groupRepository.existsByNameIgnoreCase(name);
    }

    @Override
    @Transactional(readOnly = true)
    public List<GroupDto> getGroupsWithStats() {
        List<Object[]> results = groupRepository.findGroupsWithActivityStats();

        return results.stream()
                .map(result -> {
                    Group group = (Group) result[0];
                    Long activityCount = (Long) result[1];
                    Long totalDuration = (Long) result[2];

                    GroupDto dto = toDto(group);
                    dto.setActivityCount(activityCount);
                    dto.setTotalDuration(totalDuration);

                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<GroupDto> getGroupsWithStatsPeriod(java.time.LocalDate startDate, java.time.LocalDate endDate) {
        List<Object[]> results = groupRepository.sumDurationByGroupBetweenDates(startDate, endDate);
        List<Group> allGroups = groupRepository.findAll();
        return allGroups.stream().map(group -> {
            GroupDto dto = toDto(group);
            // Cherche les stats pour ce groupe
            Object[] stat = results.stream().filter(r -> r[0].equals(group.getName())).findFirst().orElse(null);
            if (stat != null) {
                dto.setTotalDuration(stat[1] != null ? ((Number) stat[1]).longValue() : 0L);
            } else {
                dto.setTotalDuration(0L);
            }
            // Optionnel: compter les activités sur la période
            long count = group.getActivities() != null ? group.getActivities().stream().filter(a -> !a.getDate().isBefore(startDate) && !a.getDate().isAfter(endDate)).count() : 0L;
            dto.setActivityCount(count);
            return dto;
        }).collect(java.util.stream.Collectors.toList());
    }

    @PostConstruct
    public void createDefaultGroups() {
        if (groupRepository.count() == 0) {
            log.info("Création des groupes par défaut");

            createDefaultGroup("Travail", "#8B5CF6", 1.0);
            createDefaultGroup("Religion", "#10B981", 1.0);
            createDefaultGroup("Sport", "#F59E0B", 0.8);
            createDefaultGroup("Famille", "#EF4444", 1.0);
            createDefaultGroup("Personnel", "#06B6D4", 0.6);
            createDefaultGroup("Apprentissage", "#8B5CF6", 1.0);
            createDefaultGroup("Loisirs", "#6B7280", 0.3);
            createDefaultGroup("Santé", "#10B981", 0.9);

            log.info("Groupes par défaut créés avec succès");
        }
    }

    private void createDefaultGroup(String name, String color, Double priority) {
        GroupDto groupDto = GroupDto.builder()
                .name(name)
                .color(color)
                .priority(priority)
                .build();
        createGroup(groupDto);
    }

    @Override
    public GroupDto toDto(Group group) {
        if (group == null) return null;

        return GroupDto.builder()
                .id(group.getId())
                .name(group.getName())
                .color(group.getColor())
                .priority(group.getPriority())
                .createdAt(group.getCreatedAt())
                .updatedAt(group.getUpdatedAt())
                .activityCount(group.getActivities() != null ? (long) group.getActivities().size() : 0L)
                .totalDuration(group.getActivities() != null ?
                    group.getActivities().stream()
                        .mapToLong(a -> a.getDuration())
                        .sum() : 0L)
                .build();
    }

    @Override
    public Group toEntity(GroupDto groupDto) {
        if (groupDto == null) return null;

        return Group.builder()
                .id(groupDto.getId())
                .name(groupDto.getName())
                .color(groupDto.getColor())
                .priority(groupDto.getPriority())
                .build();
    }
}
package com.App.TaskTracker.service.impl;

import com.App.TaskTracker.dto.ActivityDto;
import com.App.TaskTracker.dto.StatsDto;
import com.App.TaskTracker.model.Activity;
import com.App.TaskTracker.model.Group;
import com.App.TaskTracker.repository.ActivityRepository;
import com.App.TaskTracker.repository.GroupRepository;
import com.App.TaskTracker.service.ActivityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.ArrayList;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ActivityServiceImpl implements ActivityService {

    private final ActivityRepository activityRepository;
    private final GroupRepository groupRepository;

    @Override
    public ActivityDto createActivity(ActivityDto activityDto) {
        Group group = groupRepository.findById(activityDto.getGroupId())
                .orElseThrow(() -> new IllegalArgumentException("Groupe introuvable"));

        Activity activity = toEntity(activityDto);
        activity.setGroup(group);
        activity = activityRepository.save(activity);

        return toDto(activity);
    }

    @Override
    public List<ActivityDto> createActivitiesFromText(String text) {
        List<ActivityDto> activities = parseTextToActivities(text);
        return activities.stream()
                .map(this::createActivity)
                .collect(Collectors.toList());
    }

    @Override
    public ActivityDto updateActivity(Long id, ActivityDto activityDto) {
        Activity activity = activityRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Activité introuvable"));

        Group group = groupRepository.findById(activityDto.getGroupId())
                .orElseThrow(() -> new IllegalArgumentException("Groupe introuvable"));

        activity.setName(activityDto.getName());
        activity.setDuration(activityDto.getDuration());
        activity.setGroup(group);
        activity.setIsPositive(activityDto.getIsPositive());
        activity.setPriority(activityDto.getPriority());
        // Mettre à jour la date si elle est fournie
        if (activityDto.getDate() != null) {
            activity.setDate(activityDto.getDate());
        }

        return toDto(activityRepository.save(activity));
    }

    @Override
    public void deleteActivity(Long id) {
        activityRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ActivityDto> findById(Long id) {
        return activityRepository.findById(id).map(this::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ActivityDto> findAll() {
        return activityRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ActivityDto> findByDate(LocalDate date) {
        return activityRepository.findByDate(date).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ActivityDto> findTodayActivities() {
        return findByDate(LocalDate.now());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ActivityDto> findByDateBetween(LocalDate startDate, LocalDate endDate) {
        return activityRepository.findByDateBetween(startDate, endDate).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ActivityDto> findByGroupId(Long groupId) {
        return activityRepository.findByGroupId(groupId).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ActivityDto> findByIsPositive(Boolean isPositive) {
        return activityRepository.findByIsPositive(isPositive).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ActivityDto> searchActivities(String searchTerm) {
        return activityRepository.searchActivities(searchTerm).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public StatsDto getGlobalStats(LocalDate startDate, LocalDate endDate) {
        List<Activity> activities = activityRepository.findByDateBetween(startDate, endDate);

        long totalTime = activities.stream().mapToLong(Activity::getDuration).sum();
        long positiveTime = activities.stream()
                .filter(Activity::getIsPositive)
                .mapToLong(Activity::getDuration)
                .sum();

        return StatsDto.builder()
                .totalTime(totalTime)
                .positiveTime(positiveTime)
                .negativeTime(totalTime - positiveTime)
                .ratio(totalTime > 0 ? (positiveTime * 100.0 / totalTime) : 0.0)
                .totalActivities((long) activities.size())
                .positiveActivities(activities.stream().filter(Activity::getIsPositive).count())
                .negativeActivities(activities.stream().filter(a -> !a.getIsPositive()).count())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public StatsDto getTodayStats() {
        LocalDate today = LocalDate.now();
        return getGlobalStats(today, today);
    }

    @Override
    @Transactional(readOnly = true)
    public StatsDto getWeekStats() {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(7);
        return getGlobalStats(startDate, endDate);
    }

    @Override
    @Transactional(readOnly = true)
    public StatsDto getMonthStats() {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(30);
        return getGlobalStats(startDate, endDate);
    }

    @Override
    public List<ActivityDto> parseTextToActivities(String text) {
        // Implémentation simplifiée du parsing
        List<ActivityDto> activities = new ArrayList<>();
        String[] lines = text.split("\n");

        Group defaultGroup = groupRepository.findByNameIgnoreCase("Personnel")
                .orElse(groupRepository.findAll().get(0));

        for (String line : lines) {
            if (line.trim().isEmpty() || !line.contains("min")) continue;

            try {
                String[] parts = line.split(" ");
                int duration = Integer.parseInt(parts[0].replace("min", ""));
                String name = line.substring(line.indexOf(" ") + 1);

                activities.add(ActivityDto.builder()
                        .name(name)
                        .rawText(line)
                        .duration(duration)
                        .date(LocalDate.now())
                        .isPositive(true)
                        .priority(0.5)
                        .groupId(defaultGroup.getId())
                        .build());
            } catch (Exception e) {
                log.warn("Erreur parsing ligne: {}", line);
            }
        }

        return activities;
    }

    @Override
    public ActivityDto toDto(Activity activity) {
        return ActivityDto.builder()
                .id(activity.getId())
                .name(activity.getName())
                .rawText(activity.getRawText())
                .note(activity.getNote())
                .duration(activity.getDuration())
                .date(activity.getDate())
                .isPositive(activity.getIsPositive())
                .priority(activity.getPriority())
                .groupId(activity.getGroup().getId())
                .groupName(activity.getGroup().getName())
                .groupColor(activity.getGroup().getColor())
                .createdAt(activity.getCreatedAt())
                .updatedAt(activity.getUpdatedAt())
                .build();
    }

    @Override
    public Activity toEntity(ActivityDto activityDto) {
        return Activity.builder()
                .id(activityDto.getId())
                .name(activityDto.getName())
                .rawText(activityDto.getRawText())
                .note(activityDto.getNote())
                .duration(activityDto.getDuration())
                .date(activityDto.getDate())
                .isPositive(activityDto.getIsPositive())
                .priority(activityDto.getPriority())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public java.util.List<java.lang.Object[]> getWeekdayStats(java.time.LocalDate startDate, java.time.LocalDate endDate) {
        return activityRepository.getWeekdayStats(startDate, endDate);
    }

    @Override
    @Transactional(readOnly = true)
    public java.util.List<java.lang.Object[]> getGroupEvolution(java.time.LocalDate startDate, java.time.LocalDate endDate) {
        return activityRepository.sumDurationByGroupBetweenDates(startDate, endDate);
    }

    @Override
    @Transactional(readOnly = true)
    public java.util.List<java.lang.Object[]> getStatsByPeriod(java.time.LocalDate startDate, java.time.LocalDate endDate, String groupBy) {
        return activityRepository.getStatsByPeriod(startDate, endDate, groupBy);
    }

    @Override
    @Transactional(readOnly = true)
    public java.util.List<java.lang.Object[]> getGroupEvolutionByPeriod(java.time.LocalDate startDate, java.time.LocalDate endDate, String period) {
        return activityRepository.getGroupEvolutionByPeriod(startDate, endDate, period);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ActivityDto> getActivityHistory(java.time.LocalDate startDate, java.time.LocalDate endDate, Long groupId, Boolean isPositive, int limit) {
        log.debug("Récupération de l'historique des activités: {} à {}, groupId={}, isPositive={}, limit={}",
                startDate, endDate, groupId, isPositive, limit);

        Pageable pageable = PageRequest.of(0, Math.max(1, Math.min(limit, 1000))); // Limite entre 1 et 1000

        List<Activity> activities = activityRepository.findActivityHistory(startDate, endDate, groupId, isPositive, pageable);

        List<ActivityDto> result = activities.stream()
                .map(this::toDto)
                .collect(Collectors.toList());

        log.debug("Trouvé {} activités dans l'historique", result.size());
        return result;
    }
}
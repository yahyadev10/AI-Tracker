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
        if (activities.isEmpty()) {
            throw new IllegalArgumentException("Aucune activité valide trouvée. Utilisez par exemple : 90min Lecture ou 1h30 Réunion");
        }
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
        if (activityDto.getRawText() != null) {
            activity.setRawText(activityDto.getRawText());
        }
        activity.setNote(activityDto.getNote());
        activity.setDuration(activityDto.getDuration());
        activity.setGroup(group);
        activity.setIsPositive(activityDto.getIsPositive());
        activity.setPriority(activityDto.getPriority());
        if (activityDto.getDate() != null) {
            activity.setDate(activityDto.getDate());
        }

        return toDto(activityRepository.save(activity));
    }

    @Override
    public void deleteActivity(Long id) {
        Activity activity = activityRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Activité introuvable"));
        activityRepository.delete(activity);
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
        LocalDate startDate = endDate.minusDays(6);
        return getGlobalStats(startDate, endDate);
    }

    @Override
    @Transactional(readOnly = true)
    public StatsDto getMonthStats() {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(29);
        return getGlobalStats(startDate, endDate);
    }

    @Override
    public List<ActivityDto> parseTextToActivities(String text) {
        List<ActivityDto> activities = new ArrayList<>();
        Group defaultGroup = groupRepository.findByNameIgnoreCase("Divers")
                .orElseGet(() -> groupRepository.findAllByOrderByNameAsc().stream()
                        .findFirst()
                        .orElseThrow(() -> new IllegalArgumentException("Créez d'abord une catégorie")));

        java.util.regex.Pattern durationPattern = java.util.regex.Pattern.compile(
                "^\\s*(?:(\\d+(?:[.,]\\d+)?)\\s*h(?:\\s*(\\d{1,2})\\s*(?:min|m)?)?|(\\d+)\\s*(?:min|m))\\s*(?:[-:–]\\s*)?(.+?)\\s*$",
                java.util.regex.Pattern.CASE_INSENSITIVE);

        for (String line : text.split("\\R")) {
            if (line.isBlank()) {
                continue;
            }

            java.util.regex.Matcher matcher = durationPattern.matcher(line);
            if (!matcher.matches()) {
                log.warn("Ligne d'import ignorée: durée ou nom manquant");
                continue;
            }

            int duration = matcher.group(3) != null
                    ? Integer.parseInt(matcher.group(3))
                    : (int) Math.round(Double.parseDouble(matcher.group(1).replace(',', '.')) * 60)
                        + (matcher.group(2) != null ? Integer.parseInt(matcher.group(2)) : 0);

            if (duration < 1) {
                continue;
            }

            activities.add(ActivityDto.builder()
                    .name(matcher.group(4))
                    .rawText(line)
                    .duration(duration)
                    .date(LocalDate.now())
                    .isPositive(true)
                    .priority(1.0)
                    .groupId(defaultGroup.getId())
                    .build());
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
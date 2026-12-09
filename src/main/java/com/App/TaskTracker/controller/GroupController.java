package com.App.TaskTracker.controller;

import com.App.TaskTracker.dto.GroupDto;
import com.App.TaskTracker.service.GroupService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/groups")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Groups", description = "API de gestion des catégories d'activités")
public class GroupController {

    private final GroupService groupService;

    @Operation(summary = "Créer un nouveau groupe", description = "Crée un nouveau groupe d'activités")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Groupe créé avec succès"),
        @ApiResponse(responseCode = "400", description = "Données invalides"),
        @ApiResponse(responseCode = "409", description = "Un groupe avec ce nom existe déjà")
    })
    @PostMapping
    public ResponseEntity<GroupDto> createGroup(
            @Valid @RequestBody GroupDto groupDto) {
        log.info("Création d'un nouveau groupe: {}", groupDto.getName());
        GroupDto createdGroup = groupService.createGroup(groupDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdGroup);
    }

    @Operation(summary = "Lister tous les groupes", description = "Récupère la liste de tous les groupes")
    @ApiResponse(responseCode = "200", description = "Liste des groupes récupérée avec succès")
    @GetMapping
    public ResponseEntity<List<GroupDto>> getAllGroups(
            @Parameter(description = "Tri par priorité") @RequestParam(value = "sortByPriority", defaultValue = "false") boolean sortByPriority) {
        List<GroupDto> groups = sortByPriority ?
            groupService.findAllByPriority() :
            groupService.findAllByName();
        return ResponseEntity.ok(groups);
    }

    @Operation(summary = "Récupérer un groupe par ID", description = "Récupère un groupe spécifique par son ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Groupe trouvé"),
        @ApiResponse(responseCode = "404", description = "Groupe non trouvé")
    })
    @GetMapping("/{id}")
    public ResponseEntity<GroupDto> getGroupById(
            @Parameter(description = "ID du groupe") @PathVariable Long id) {
        return groupService.findById(id)
                .map(group -> ResponseEntity.ok(group))
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Récupérer un groupe par nom", description = "Récupère un groupe spécifique par son nom")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Groupe trouvé"),
        @ApiResponse(responseCode = "404", description = "Groupe non trouvé")
    })
    @GetMapping("/name/{name}")
    public ResponseEntity<GroupDto> getGroupByName(
            @Parameter(description = "Nom du groupe") @PathVariable String name) {
        return groupService.findByName(name)
                .map(group -> ResponseEntity.ok(group))
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Mettre à jour un groupe", description = "Met à jour un groupe existant")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Groupe mis à jour avec succès"),
        @ApiResponse(responseCode = "404", description = "Groupe non trouvé"),
        @ApiResponse(responseCode = "400", description = "Données invalides")
    })
    @PutMapping("/{id}")
    public ResponseEntity<GroupDto> updateGroup(
            @Parameter(description = "ID du groupe") @PathVariable Long id,
            @Valid @RequestBody GroupDto groupDto) {
        log.info("Mise à jour du groupe ID: {}", id);
        GroupDto updatedGroup = groupService.updateGroup(id, groupDto);
        return ResponseEntity.ok(updatedGroup);
    }

    @Operation(summary = "Supprimer un groupe", description = "Supprime un groupe par son ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Groupe supprimé avec succès"),
        @ApiResponse(responseCode = "404", description = "Groupe non trouvé"),
        @ApiResponse(responseCode = "409", description = "Groupe contient des activités")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGroup(
            @Parameter(description = "ID du groupe") @PathVariable Long id) {
        log.info("Suppression du groupe ID: {}", id);
        groupService.deleteGroup(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Récupérer les groupes avec statistiques sur une période", description = "Récupère tous les groupes avec leurs statistiques pour une période donnée")
    @ApiResponse(responseCode = "200", description = "Groupes avec statistiques récupérés avec succès")
    @GetMapping("/stats")
    public ResponseEntity<List<GroupDto>> getGroupsWithStatsPeriod(
            @RequestParam(value = "startDate", required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) java.time.LocalDate startDate,
            @RequestParam(value = "endDate", required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) java.time.LocalDate endDate) {
        if (startDate != null && endDate != null) {
            return ResponseEntity.ok(groupService.getGroupsWithStatsPeriod(startDate, endDate));
        } else {
            return ResponseEntity.ok(groupService.getGroupsWithStats());
        }
    }

    @Operation(summary = "Vérifier l'existence d'un groupe", description = "Vérifie si un groupe avec ce nom existe")
    @ApiResponse(responseCode = "200", description = "Vérification effectuée")
    @GetMapping("/exists/{name}")
    public ResponseEntity<Boolean> groupExists(
            @Parameter(description = "Nom du groupe") @PathVariable String name) {
        boolean exists = groupService.existsByName(name);
        return ResponseEntity.ok(exists);
    }
}
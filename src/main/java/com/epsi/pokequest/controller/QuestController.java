package com.epsi.pokequest.controller;


import com.epsi.pokequest.entity.Quest;
import com.epsi.pokequest.enums.Difficulty;
import com.epsi.pokequest.enums.QuestStatus;
import com.epsi.pokequest.service.QuestService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/quests")
public class QuestController {

    @Autowired
    private final QuestService questService;

    /**
     * Récupérer toutes les quêtes
     * GET /api/quests
     */
    @GetMapping
    public ResponseEntity<List<Quest>> findAll() {
        return ResponseEntity.ok(questService.findAll());
    }

    /**
     * Récupérer une quête par son identifiant
     * GET /api/quests/1
     */
    @GetMapping("/{id}")
    public ResponseEntity<Quest> findById(@PathVariable Long id) {
        return ResponseEntity.ok(questService.findById(id));
    }

    /**
     * Filtrer les quêtes par statut
     * GET /api/quests/status/AVAILABLE
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Quest>> findByStatus(
            @PathVariable QuestStatus status) {

        return ResponseEntity.ok(
                questService.findByStatus(status)
        );
    }

    /**
     * Filtrer les quêtes par difficulté
     * GET /api/quests/difficulty/HARD
     */
    @GetMapping("/difficulty/{difficulty}")
    public ResponseEntity<List<Quest>> findByDifficulty(
            @PathVariable Difficulty difficulty) {

        return ResponseEntity.ok(
                questService.findByDifficulty(difficulty)
        );
    }

    /**
     * Créer une nouvelle quête
     * POST /api/quests
     */
    @PostMapping
    public ResponseEntity<Quest> create(@RequestBody Quest quest) {

        Quest createdQuest = questService.save(quest);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(createdQuest);
    }

    /**
     * Modifier une quête
     * PUT /api/quests/1
     */
    @PutMapping("/{id}")
    public ResponseEntity<Quest> update(
            @PathVariable Long id,
            @RequestBody Quest quest) {

        return ResponseEntity.ok(
                questService.update(id, quest)
        );
    }

    /**
     * Supprimer une quête
     * DELETE /api/quests/1
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {

        questService.delete(id);

        return ResponseEntity.noContent().build();
    }

    /**
     * Ajouter un Pokémon à une quête
     * POST /api/quests/1/pokemons/25
     */
    @PostMapping("/{questId}/pokemons/{pokemonId}")
    public ResponseEntity<Quest> addPokemon(
            @PathVariable Long questId,
            @PathVariable Long pokemonId) {

        return ResponseEntity.ok(
                questService.addPokemon(questId, pokemonId)
        );
    }

    /**
     * Retirer un Pokémon d'une quête
     * DELETE /api/quests/1/pokemons/25
     */
    @DeleteMapping("/{questId}/pokemons/{pokemonId}")
    public ResponseEntity<Quest> removePokemon(
            @PathVariable Long questId,
            @PathVariable Long pokemonId) {

        return ResponseEntity.ok(
                questService.removePokemon(questId, pokemonId)
        );
    }
}

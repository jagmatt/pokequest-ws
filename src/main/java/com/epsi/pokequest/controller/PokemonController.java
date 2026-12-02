package com.epsi.pokequest.controller;

import com.epsi.pokequest.entity.Pokemon;
import com.epsi.pokequest.service.PokemonService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/pokemons")
public class PokemonController {

    private final PokemonService pokemonService;

    /**
     * Récupérer tous les Pokémon (BDD uniquement)
     * GET /api/pokemons
     */
    @GetMapping
    public ResponseEntity<List<Pokemon>> findAll() {
        return ResponseEntity.ok(pokemonService.findAll());
    }

    /**
     * Récupérer un Pokémon par son identifiant
     * GET /api/pokemons/1
     */
    @GetMapping("/{id}")
    public ResponseEntity<Pokemon> findById(@PathVariable Long id) {
        return ResponseEntity.ok(pokemonService.findById(id));
    }

    /**
     * Rechercher un Pokémon par nom (BDD, sinon PokeAPI + persist)
     * GET /api/pokemons/search?name=ditto
     */
    @GetMapping("/search")
    public ResponseEntity<Pokemon> searchByName(@RequestParam String name) {
        return ResponseEntity.ok(pokemonService.findOrFetchByName(name));
    }

    /**
     * Créer un Pokémon
     * POST /api/pokemons
     */
    @PostMapping
    public ResponseEntity<Pokemon> create(@RequestBody Pokemon pokemon) {
        Pokemon createdPokemon = pokemonService.save(pokemon);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(createdPokemon);
    }

    /**
     * Modifier un Pokémon
     * PUT /api/pokemons/1
     */
    @PutMapping("/{id}")
    public ResponseEntity<Pokemon> update(
            @PathVariable Long id,
            @RequestBody Pokemon pokemon) {

        return ResponseEntity.ok(pokemonService.update(id, pokemon));
    }

    /**
     * Supprimer un Pokémon
     * DELETE /api/pokemons/1
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        pokemonService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

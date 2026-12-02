package com.epsi.pokequest.service;

import com.epsi.pokequest.dto.PokeApiPokemonDTO;
import com.epsi.pokequest.entity.Pokemon;
import com.epsi.pokequest.repository.PokemonRepository;
import com.epsi.pokequest.repository.QuestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PokemonService {

    private final PokemonRepository pokemonRepository;
    private final QuestRepository questRepository;
    private final PokeApiService pokeApiService;

    public List<Pokemon> findAll() {
        return pokemonRepository.findAll();
    }

    public Optional<Pokemon> findByExternalId(Integer externalId) {
        return pokemonRepository.findByExternalId(externalId);
    }

    public Pokemon findById(Long id) {
        return pokemonRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Pokémon introuvable : " + id));
    }

    /**
     * Cherche en BDD par nom exact (ignore case).
     * Si absent, récupère depuis PokeAPI, persiste, puis renvoie.
     */
    public Pokemon findOrFetchByName(String name) {
        return pokemonRepository.findByNameIgnoreCase(name)
                .orElseGet(() -> fetchAndSave(name));
    }

    public List<Pokemon> searchByName(String name) {
        return pokemonRepository.findByNameContainingIgnoreCase(name);
    }

    public Pokemon save(Pokemon pokemon) {
        if (pokemonRepository.existsByExternalId(pokemon.getExternalId())) {
            throw new IllegalArgumentException(
                    "Ce Pokémon existe déjà dans la base de données"
            );
        }

        validatePokemon(pokemon);

        return pokemonRepository.save(pokemon);
    }

    public Pokemon update(Long id, Pokemon pokemonData) {
        Pokemon pokemon = findById(id);

        validatePokemon(pokemonData);

        pokemon.setName(pokemonData.getName());
        pokemon.setType(pokemonData.getType());
        pokemon.setImageUrl(pokemonData.getImageUrl());
        pokemon.setShinyImageUrl(pokemonData.getShinyImageUrl());

        return pokemonRepository.save(pokemon);
    }

    public void delete(Long id) {
        Pokemon pokemon = findById(id);

        if (questRepository.existsByPokemons_Id(id)) {
            throw new IllegalStateException(
                    "Impossible de supprimer ce Pokémon : il est associé à une quête"
            );
        }

        pokemonRepository.delete(pokemon);
    }

    private Pokemon fetchAndSave(String name) {
        PokeApiPokemonDTO dto;
        try {
            dto = pokeApiService.searchPokemon(name).block();
        } catch (WebClientResponseException.NotFound e) {
            throw new RuntimeException("Pokémon introuvable sur PokeAPI : " + name);
        }

        if (dto == null || dto.id() == null) {
            throw new RuntimeException("Réponse PokeAPI invalide pour : " + name);
        }

        return pokemonRepository.findByExternalId(dto.id())
                .orElseGet(() -> pokemonRepository.save(toEntity(dto)));
    }

    private Pokemon toEntity(PokeApiPokemonDTO dto) {
        Pokemon pokemon = new Pokemon();
        pokemon.setExternalId(dto.id());
        pokemon.setName(dto.name());
        pokemon.setType(extractPrimaryType(dto));
        pokemon.setImageUrl(extractImageUrl(dto));
        pokemon.setShinyImageUrl(extractShinyImageUrl(dto));
        return pokemon;
    }

    private String extractPrimaryType(PokeApiPokemonDTO dto) {
        if (dto.types() == null || dto.types().isEmpty()) {
            return null;
        }
        PokeApiPokemonDTO.TypeSlot slot = dto.types().getFirst();
        return slot.type() != null ? slot.type().name() : null;
    }

    private PokeApiPokemonDTO.OfficialArtwork extractOfficialArtwork(PokeApiPokemonDTO dto) {
        if (dto.sprites() == null || dto.sprites().other() == null) {
            return null;
        }
        return dto.sprites().other().officialArtwork();
    }

    private String extractImageUrl(PokeApiPokemonDTO dto) {
        PokeApiPokemonDTO.OfficialArtwork artwork = extractOfficialArtwork(dto);
        return artwork != null ? artwork.front_default() : null;
    }

    private String extractShinyImageUrl(PokeApiPokemonDTO dto) {
        PokeApiPokemonDTO.OfficialArtwork artwork = extractOfficialArtwork(dto);
        return artwork != null ? artwork.front_shiny() : null;
    }

    private void validatePokemon(Pokemon pokemon) {
        if (pokemon.getName() == null || pokemon.getName().isBlank()) {
            throw new IllegalArgumentException(
                    "Le nom du Pokémon est obligatoire"
            );
        }

        if (pokemon.getExternalId() == null || pokemon.getExternalId() <= 0) {
            throw new IllegalArgumentException(
                    "L'identifiant externe du Pokémon est invalide"
            );
        }
    }
}

package com.epsi.pokequest.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record PokeApiPokemonDTO(
        Integer id,
        String name,
        Integer height,
        List<TypeSlot> types,
        Sprites sprites
) {
    public record TypeSlot(Integer slot, TypeInfo type) {
    }

    public record TypeInfo(String name, String url) {
    }

    public record Sprites(OtherSprites other) {
    }

    public record OtherSprites(
            @JsonProperty("official-artwork") OfficialArtwork officialArtwork
    ) {
    }

    public record OfficialArtwork(
            String front_default,
            String front_shiny
    ) {
    }
}

package com.epsi.pokequest.service;

import com.epsi.pokequest.dto.PokeApiPokemonDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
@Service
public class PokeApiService {

    private final WebClient webClient;

    public Mono<PokeApiPokemonDTO> searchPokemon(String name) {
        return webClient.get()
                .uri("/pokemon/{name}", name.toLowerCase())
                .retrieve()
                .bodyToMono(PokeApiPokemonDTO.class);
    }
}

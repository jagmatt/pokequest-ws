package com.epsi.pokequest.repository;

import com.epsi.pokequest.entity.Pokemon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PokemonRepository extends JpaRepository<Pokemon, Long> {

    Optional<Pokemon> findByExternalId(Integer externalId);

    Optional<Pokemon> findByNameIgnoreCase(String name);

    List<Pokemon> findByNameContainingIgnoreCase(String name);

    boolean existsByExternalId(Integer externalId);
}


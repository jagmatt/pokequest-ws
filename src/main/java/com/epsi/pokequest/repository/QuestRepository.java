package com.epsi.pokequest.repository;

import com.epsi.pokequest.entity.Quest;
import com.epsi.pokequest.enums.Difficulty;
import com.epsi.pokequest.enums.QuestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestRepository extends JpaRepository<Quest, Long> {

    List<Quest> findByStatus(QuestStatus status);

    List<Quest> findByDifficulty(Difficulty difficulty);

    List<Quest> findByStatusAndDifficulty(
            QuestStatus status,
            Difficulty difficulty
    );

    boolean existsByPokemons_Id(Long pokemonId);
}


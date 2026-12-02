package com.epsi.b3.repository;

import com.epsi.b3.entity.Quest;
import com.epsi.b3.enums.Difficulty;
import com.epsi.b3.enums.QuestStatus;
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


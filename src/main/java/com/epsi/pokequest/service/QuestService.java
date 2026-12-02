package com.epsi.pokequest.service;

import com.epsi.pokequest.entity.Pokemon;
import com.epsi.pokequest.entity.Quest;
import com.epsi.pokequest.enums.Difficulty;
import com.epsi.pokequest.enums.QuestStatus;
import com.epsi.pokequest.repository.PokemonRepository;
import com.epsi.pokequest.repository.QuestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class QuestService {

    private final QuestRepository questRepository;
    private final PokemonRepository pokemonRepository;

    private final PokemonService pokemonService;

    public List<Quest> findAll() {
        return questRepository.findAll();
    }

    public Quest findById(Long id) {
        return questRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Quête introuvable : " + id));
    }

    public List<Quest> findByStatus(QuestStatus status) {
        return questRepository.findByStatus(status);
    }

    public List<Quest> findByDifficulty(Difficulty difficulty) {
        return questRepository.findByDifficulty(difficulty);
    }

    public Quest save(Quest quest) {
        validateReward(quest.getRewardPoints());
        return questRepository.save(quest);
    }

    public Quest update(Long id, Quest questData) {
        Quest quest = findById(id);

        validateReward(questData.getRewardPoints());

        quest.setTitle(questData.getTitle());
        quest.setDescription(questData.getDescription());
        quest.setDifficulty(questData.getDifficulty());
        quest.setStatus(questData.getStatus());
        quest.setRewardPoints(questData.getRewardPoints());

        return questRepository.save(quest);
    }

    public void delete(Long id) {
        Quest quest = findById(id);
        questRepository.delete(quest);
    }

    public Quest addPokemon(Long questId, Long pokemonId) {
        Quest quest = findById(questId);
        Pokemon pokemon = pokemonService.findById(pokemonId);

        quest.getPokemons().add(pokemon);

        return questRepository.save(quest);
    }

    public Quest removePokemon(Long questId, Long pokemonId) {
        Quest quest = findById(questId);
        Pokemon pokemon = pokemonService.findById(pokemonId);

        quest.getPokemons().remove(pokemon);

        return questRepository.save(quest);
    }

    private void validateReward(Integer rewardPoints) {
        if (rewardPoints == null || rewardPoints < 0) {
            throw new IllegalArgumentException(
                    "Les points de récompense doivent être positifs ou nuls"
            );
        }
    }
}

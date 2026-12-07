package com.game.repository;

import com.game.entity.Player;

import java.util.List;
import java.util.Optional;

public interface Repository {

    List<Player> getPlayers(int pageNumber, int pageSize);

    int getPlayerCount();

    Player save(Player player);

    Player update(Player player);

    Optional<Player> findById(long id);

    void delete(Player player);
}

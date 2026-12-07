package com.game.repository;

import com.game.entity.Player;
import jakarta.annotation.PreDestroy;

import java.util.List;
import java.util.Optional;

public class PlayerRepositoryDB implements Repository {

    @Override
    public List<Player> getPlayers(int pageNumber, int pageSize) {
        return null;
    }

    @Override
    public int getPlayerCount() {
        return 0;
    }

    @Override
    public Player save(Player player) {
        return null;
    }

    @Override
    public Player update(Player player) {
        return null;
    }

    @Override
    public Optional<Player> findById(long id) {
        return Optional.empty();
    }

    @Override
    public void delete(Player player) {

    }

    @PreDestroy
    public void beforeStop() {

    }
}

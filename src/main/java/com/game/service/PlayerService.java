package com.game.service;

import com.game.common.annotation.Component;
import com.game.dto.CreatePlayerDto;
import com.game.dto.EditPlayerDto;
import com.game.dto.PlayerDto;
import com.game.entity.Player;
import com.game.mapper.PlayerMapper;
import com.game.repository.PlayerRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;

@Component
@RequiredArgsConstructor
public class PlayerService {
    private final PlayerRepository playerRepository;
    private final PlayerMapper playerMapper;

    public List<PlayerDto> getPlayers(Integer pageNumber, Integer pageSize) {
        List<Player> players = playerRepository.findAll(pageNumber, pageSize);
        return playerMapper.toDtoList(players);
    }

    public Long getPlayerCount() {
        return playerRepository.getCount();
    }

    public PlayerDto createPlayer(CreatePlayerDto playerDto) {
        Player player = playerMapper.toEntity(playerDto);
        player = playerRepository.save(player);
        return playerMapper.toDto(player);
    }

    public PlayerDto updatePlayer(Long id, EditPlayerDto playerDto) {
        Player player = playerRepository.findById(id).orElse(null);

        player.setName(playerDto.getName());
        player.setTitle(playerDto.getTitle());
        player.setRace(playerDto.getRace());
        player.setProfession(playerDto.getProfession());
        player.setBanned(playerDto.getBanned());

        player = playerRepository.save(player);
        return playerMapper.toDto(player);
    }

    public void deletePlayer(Long id) {
        Player player = playerRepository.findById(id).orElse(null);
        playerRepository.delete(player);
    }
}

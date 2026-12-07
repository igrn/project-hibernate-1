package com.game.mapper;

import com.game.dto.CreatePlayerDto;
import com.game.dto.PlayerDto;
import com.game.entity.Player;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper
public interface PlayerMapper {

    @Mapping(target = "birthday",
             expression = "java(player.getBirthday().getTime())")
    PlayerDto toDto(Player player);

    List<PlayerDto> toDtoList(List<Player> players);

    @Mapping(target = "birthday",
             expression = "java(new Date(playerDto.getBirthday()))")
    Player toEntity(CreatePlayerDto playerDto);
}

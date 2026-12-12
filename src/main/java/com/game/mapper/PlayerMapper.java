package com.game.mapper;

import com.game.dto.CreatePlayerDto;
import com.game.dto.EditPlayerDto;
import com.game.dto.PlayerDto;
import com.game.entity.Player;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.Date;
import java.util.List;

@Mapper
public interface PlayerMapper {

    PlayerDto toDto(Player player);

    List<PlayerDto> toDtoList(List<Player> players);

    @Mapping(target = "id", ignore = true)
    Player toEntity(CreatePlayerDto dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "birthday", ignore = true)
    @Mapping(target = "level", ignore = true)
    void updateEntity(EditPlayerDto dto, @MappingTarget Player player);

    default Long toTimestamp(Date birthday) {
        return birthday == null ? null : birthday.getTime();
    }

    default Date toDate(Long birthday) {
        return birthday == null ? null : new Date(birthday);
    }
}

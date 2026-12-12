package com.game.dto;

import com.game.entity.Profession;
import com.game.entity.Race;

public record PlayerDto(
        Long id,
        String name,
        String title,
        Race race,
        Profession profession,
        Long birthday,
        Boolean banned,
        Integer level
) {}

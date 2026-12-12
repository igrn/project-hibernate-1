package com.game.dto;

import com.game.entity.Profession;
import com.game.entity.Race;

public record EditPlayerDto(
        String name,
        String title,
        Race race,
        Profession profession,
        Boolean banned
) {}

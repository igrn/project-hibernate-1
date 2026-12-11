package com.game.controller;

import com.game.common.annotation.Servlet;
import com.game.controller.base.BaseServlet;
import com.game.dto.EditPlayerDto;
import com.game.dto.PlayerDto;
import com.game.service.PlayerService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

import java.io.IOException;

@Servlet("/players/edit")
@RequiredArgsConstructor
public class PlayerEditServlet extends BaseServlet {
    private final PlayerService playerService;

    @Override
    protected void doPost(HttpServletRequest req,
                          HttpServletResponse resp) throws IOException {
        Long id = Long.valueOf(req.getParameter("id"));
        EditPlayerDto playerDto = readJson(req, EditPlayerDto.class);

        PlayerDto player = playerService.updatePlayer(id, playerDto);
        writeJson(resp, player);
    }

    @Override
    protected void doDelete(HttpServletRequest req,
                            HttpServletResponse resp) {
        Long id = Long.valueOf(req.getParameter("id"));
        playerService.deletePlayer(id);
    }
}

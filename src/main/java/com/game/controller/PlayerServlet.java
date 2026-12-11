package com.game.controller;

import com.game.common.annotation.Servlet;
import com.game.controller.base.BaseServlet;
import com.game.dto.CreatePlayerDto;
import com.game.dto.PlayerDto;
import com.game.service.PlayerService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

import java.io.IOException;
import java.util.List;

@Servlet("/players")
@RequiredArgsConstructor
public class PlayerServlet extends BaseServlet {
    private final PlayerService playerService;

    @Override
    protected void doGet(HttpServletRequest req,
                         HttpServletResponse resp) throws IOException {
        int pageNumber = Integer.parseInt(req.getParameter("pageNumber"));
        int pageSize = Integer.parseInt(req.getParameter("pageSize"));

        List<PlayerDto> players = playerService.getPlayers(pageNumber, pageSize);
        writeJson(resp, players);
    }

    @Override
    protected void doPost(HttpServletRequest req,
                          HttpServletResponse resp) throws IOException {
        CreatePlayerDto playerDto = readJson(req, CreatePlayerDto.class);
        PlayerDto player = playerService.createPlayer(playerDto);
        writeJson(resp, player);
    }
}

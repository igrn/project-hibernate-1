package com.game.controller;

import com.game.common.annotation.Servlet;
import com.game.controller.base.BaseServlet;
import com.game.service.PlayerService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

import java.io.IOException;

@Servlet("/players/count")
@RequiredArgsConstructor
public class PlayerCountServlet extends BaseServlet {
    private final PlayerService playerService;

    @Override
    protected void doGet(HttpServletRequest req,
                         HttpServletResponse resp) throws IOException {
        writeText(resp, playerService.getPlayerCount());
    }
}

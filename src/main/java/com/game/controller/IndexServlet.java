package com.game.controller;

import com.game.common.annotation.Servlet;
import com.game.controller.base.BaseServlet;
import com.game.entity.Profession;
import com.game.entity.Race;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

import static com.game.constant.Message.*;

@Servlet("")
public class IndexServlet extends BaseServlet {
    private String racesJson;
    private String professionsJson;

    @Override
    public void init() throws ServletException {
        try {
            racesJson = toJson(Race.values());
            professionsJson = toJson(Profession.values());
        } catch (IOException e) {
            throw new ServletException(CANNOT_SERIALIZE_ENUMS, e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest req,
                         HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("racesJson", racesJson);
        req.setAttribute("professionsJson", professionsJson);
        req.getRequestDispatcher("/WEB-INF/index.jsp").forward(req, resp);
    }
}

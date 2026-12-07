package com.game.controller.base;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public abstract class BaseServlet extends HttpServlet {
    protected static final ObjectMapper MAPPER = new ObjectMapper();

    protected String toJson(Object data) throws IOException {
        return MAPPER.writeValueAsString(data);
    }

    protected <T> T readJson(HttpServletRequest req, Class<T> type) throws IOException {
        return MAPPER.readValue(req.getReader(), type);
    }

    protected void writeJson(HttpServletResponse resp, Object data) throws IOException {
        resp.setContentType("application/json; charset=UTF-8");
        MAPPER.writeValue(resp.getWriter(), data);
    }

    protected void writeText(HttpServletResponse resp, Object data) throws IOException {
        resp.setContentType("text/plain; charset=UTF-8");
        resp.getWriter().print(data);
    }
}

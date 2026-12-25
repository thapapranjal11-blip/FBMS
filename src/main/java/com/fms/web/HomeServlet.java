package com.fms.web;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public class HomeServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String body = """
                <section><h2>Welcome</h2><p>Manage football teams, players, matches and reports through this web interface.</p></section>
                <div class="grid">
                    <section><h2>Teams</h2><p>Create teams and view their players.</p><a href="/teams">Open Teams</a></section>
                    <section><h2>Players</h2><p>Add and view players assigned to teams.</p><a href="/players">Open Players</a></section>
                    <section><h2>Matches</h2><p>Schedule matches and record results.</p><a href="/matches">Open Matches</a></section>
                    <section><h2>Reports</h2><p>View standings and player statistics.</p><a href="/statistics">Open Reports</a></section>
                </div>
                """;
        WebHtml.page(response, "FBMS Home", body);
    }
}

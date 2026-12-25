package com.fms.web;

import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

final class WebHtml {
    private WebHtml() {
    }

    static void page(HttpServletResponse response, String title, String body) throws IOException {
        response.setContentType("text/html;charset=UTF-8");
        response.getWriter().print("""
                <!doctype html>
                <html lang="en">
                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1">
                    <title>%s</title>
                    <style>
                        body { font-family: Arial, sans-serif; margin: 0; background: #f4f7f9; color: #24313a; }
                        header { background: #17324d; color: white; padding: 20px 8%%; }
                        nav a { color: white; margin-right: 18px; text-decoration: none; }
                        main { max-width: 1100px; margin: 30px auto; padding: 0 20px; }
                        section { background: white; padding: 20px; margin-bottom: 20px; border-radius: 8px; box-shadow: 0 1px 4px #ccd4da; }
                        h1, h2 { color: #17324d; } header h1 { color: white; }
                        table { width: 100%%; border-collapse: collapse; margin-top: 12px; }
                        th, td { border: 1px solid #d6e1e8; padding: 9px; text-align: left; }
                        th { background: #17324d; color: white; }
                        tr:nth-child(even) { background: #f1f5f8; }
                        input, select { padding: 8px; margin: 5px 0 12px; width: 100%%; box-sizing: border-box; }
                        button { background: #2e7d63; color: white; border: 0; padding: 9px 15px; border-radius: 4px; cursor: pointer; }
                        .grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(220px, 1fr)); gap: 15px; }
                        .error { color: #b3261e; background: #fff0ef; padding: 10px; }
                    </style>
                </head>
                <body>
                    <header><h1>Football Management System</h1>
                    <nav><a href="/">Home</a><a href="/teams">Teams</a><a href="/players">Players</a><a href="/matches">Matches</a><a href="/statistics">Statistics</a></nav>
                    </header><main>%s</main>
                </body></html>
                """.formatted(escape(title), body));
    }

    static String escape(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;");
    }
}

package com.zenda.payment;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.MediaType;

@RestController
public class HomeController {

    @GetMapping(value = "/", produces = MediaType.TEXT_HTML_VALUE)
    public String home() {
        return """
                <!DOCTYPE html>
                <html>
                <head>
                    <title>Zenda Payment Service</title>
                    <meta name="viewport" content="width=device-width, initial-scale=1">
                    <style>
                        body {
                            font-family: Arial, sans-serif;
                            background: #f1f5f9;
                            text-align: center;
                            padding: 60px 20px;
                        }
                        .card {
                            background: white;
                            max-width: 650px;
                            margin: auto;
                            padding: 35px;
                            border-radius: 12px;
                            box-shadow: 0 4px 15px #0002;
                        }
                        h1 { color: #173b68; }
                        .status { color: #16803c; font-weight: bold; }
                        a { color: #1769aa; }
                    </style>
                </head>
                <body>
                    <div class="card">
                        <h1>Zenda Payment Service</h1>
                        <h2>Application Dashboard</h2>
                        <p class="status">Application Status: RUNNING</p>
                        <p>Spring Boot REST API is running successfully.</p>
                        <p><a href="/api/health">Check API Health</a></p>
                        <p><a href="/api/v1/students">View Students API</a></p>
                        <p><a href="/api/v1/payments">View Payments API</a></p>
                    </div>
                </body>
                </html>
                """;
    }
}

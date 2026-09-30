package com.example.lab1;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.rmi.server.ExportException;

public class DesktopApp {

    public static void main(String[] args){

        String url = "http://localhost:8080/Lab1_war_exploded/controller?pageOption=2";

        try{
            System.out.println("Sending request to: " + url);

            HttpClient Application = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("User-Agent", "DesktopApp")
                    .GET()
                    .build();

            // Fac un catch aici ptr a nu mai da erroare send, acel catch e generic pe orice exceptie posibila
            HttpResponse<String> response = Application.send(request, HttpResponse.BodyHandlers.ofString());

            System.out.println("HTTP Status Code: " + response.statusCode());
            System.out.println("Response Body: " + response.body());
        } catch(Exception e){
            e.printStackTrace();
        }
    }
}

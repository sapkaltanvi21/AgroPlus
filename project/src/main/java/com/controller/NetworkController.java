package com.controller;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class NetworkController {
    
    public String getTask(){

        HttpClient client = HttpClient.newHttpClient();
        HttpResponse<String> response = null;
        HttpRequest request = null;

        URI uri = URI.create("https://jsonplaceholder.typicode.com");
        request = HttpRequest.newBuilder().uri(uri).build();

        try{
            response = client.send(request,HttpResponse.BodyHandlers.ofString());
             return response.body();
        } catch(Exception e){
            e.printStackTrace();
        }
                return null;
    }
}


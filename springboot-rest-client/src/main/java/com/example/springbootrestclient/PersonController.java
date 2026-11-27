package com.example.springbootrestclient;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class PersonController {
    private final PersonSearchClient client;

    public PersonController(PersonSearchClient client) {
        this.client = client;
    }

    @GetMapping("/persons")
    public List<String> persons(@RequestParam String lastName) {
        return client.searchByLastName(lastName).stream()
            .map(p -> p.getPersonNumber() + ": " + p.getFirstName() + " " + p.getLastName())
            .toList();
    }
}

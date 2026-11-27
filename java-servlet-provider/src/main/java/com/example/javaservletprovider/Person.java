package com.example.javaservletprovider;

import java.time.LocalDate;

public record Person(long personNumber, String lastName, String firstName, LocalDate dateOfBirth) {}

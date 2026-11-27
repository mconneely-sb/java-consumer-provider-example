package com.example.springbootrestclient;

import au.com.dius.pact.consumer.MockServer;
import au.com.dius.pact.consumer.dsl.PactDslWithProvider;
import au.com.dius.pact.consumer.junit5.PactConsumerTestExt;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.consumer.xml.PactXmlBuilder;
import au.com.dius.pact.core.model.PactSpecVersion;
import au.com.dius.pact.core.model.RequestResponsePact;
import au.com.dius.pact.core.model.annotations.Pact;
import com.example.springbootrestclient.xml.PersonSearchResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.List;
import java.util.Map;

import static au.com.dius.pact.consumer.dsl.Matchers.date;
import static au.com.dius.pact.consumer.dsl.Matchers.integer;
import static au.com.dius.pact.consumer.dsl.Matchers.string;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(PactConsumerTestExt.class)
@PactTestFor(providerName = "java-servlet-provider", pactVersion = PactSpecVersion.V3)
class PersonSearchClientPactTest {
    private static final Map<String, String> XML = Map.of("Content-Type", "application/xml");
    private static final String PATH = "/person-search";

    /** One person element is the example; the matcher accepts one or more of them. */
    private static PactXmlBuilder persons(int examples) {
        return new PactXmlBuilder("PersonSearchResponse").build(root ->
            root.eachLike("Person", examples, Map.of(), person -> {
                person.appendElement("PersonNumber", Map.of(), integer(1001L));
                person.appendElement("LastName", Map.of(), string("Smith"));
                person.appendElement("FirstName", Map.of(), string("John"));
                person.appendElement("DateOfBirth", Map.of(), date("yyyy-MM-dd", "1980-01-01"));
            }));
    }

    @Pact(consumer = "springboot-rest-client")
    RequestResponsePact matches(PactDslWithProvider builder) {
        return builder
            .given("persons named Smith exist")
            .uponReceiving("a search by LastName that has matches")
                .path(PATH).method("GET").query("lastName=Smith")
            .willRespondWith().status(200).headers(XML).body(persons(2))
            .toPact();
    }

    @Pact(consumer = "springboot-rest-client")
    RequestResponsePact noMatches(PactDslWithProvider builder) {
        return builder
            .given("no persons named Nowhere exist")
            .uponReceiving("a search by LastName that has no matches")
                .path(PATH).method("GET").query("lastName=Nowhere")
            .willRespondWith().status(200).headers(XML)
                .body(new PactXmlBuilder("PersonSearchResponse").build(root -> { }))
            .toPact();
    }

    @Pact(consumer = "springboot-rest-client")
    RequestResponsePact personExists(PactDslWithProvider builder) {
        return builder
            .given("person with number 1001 exists")
            .uponReceiving("a search by PersonNumber for an existing person")
                .path(PATH).method("GET").query("personNumber=1001")
            .willRespondWith().status(200).headers(XML).body(persons(1))
            .toPact();
    }

    @Test
    @PactTestFor(pactMethod = "matches")
    void searchReturnsMatches(MockServer server) {
        List<PersonSearchResponse.Person> result = new PersonSearchClient(server.getUrl()).searchByLastName("Smith");
        assertEquals(2, result.size());
        assertEquals("Smith", result.get(0).getLastName());
    }

    @Test
    @PactTestFor(pactMethod = "noMatches")
    void searchReturnsNoMatches(MockServer server) {
        assertTrue(new PersonSearchClient(server.getUrl()).searchByLastName("Nowhere").isEmpty());
    }

    @Test
    @PactTestFor(pactMethod = "personExists")
    void searchByPersonNumberFindsPerson(MockServer server) {
        assertTrue(new PersonSearchClient(server.getUrl()).personExists(1001));
    }
}

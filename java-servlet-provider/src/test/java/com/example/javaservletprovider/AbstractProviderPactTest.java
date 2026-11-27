package com.example.javaservletprovider;

import au.com.dius.pact.provider.junit5.HttpTestTarget;
import au.com.dius.pact.provider.junit5.PactVerificationContext;
import au.com.dius.pact.provider.junit5.PactVerificationInvocationContextProvider;
import au.com.dius.pact.provider.junitsupport.State;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.server.ServerConnector;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestTemplate;
import org.junit.jupiter.api.extension.ExtendWith;

import java.time.LocalDate;
import java.util.List;

/**
 * Shared provider verification logic: starts the servlet container and defines the
 * provider states. Subclasses only choose where the pacts come from.
 */
abstract class AbstractProviderPactTest {
    static final PersonRepository repository = new PersonRepository();
    static Server server;

    @BeforeAll
    static void start() throws Exception {
        server = ProviderServer.create(0, repository);
        server.start();
    }

    @AfterAll
    static void stop() throws Exception {
        server.stop();
    }

    @BeforeEach
    void target(PactVerificationContext context) {
        int port = ((ServerConnector) server.getConnectors()[0]).getLocalPort();
        context.setTarget(new HttpTestTarget("localhost", port));
    }

    @TestTemplate
    @ExtendWith(PactVerificationInvocationContextProvider.class)
    void verify(PactVerificationContext context) {
        context.verifyInteraction();
    }

    @State("persons named Smith exist")
    void smithsExist() {
        repository.replaceAll(List.of(
            new Person(1001, "Smith", "John", LocalDate.of(1980, 1, 1)),
            new Person(1002, "Smith", "Jane", LocalDate.of(1985, 5, 5))));
    }

    @State("no persons named Nowhere exist")
    void noneExist() {
        repository.replaceAll(List.of());
    }

    @State("person with number 1001 exists")
    void person1001() {
        repository.replaceAll(List.of(new Person(1001, "Smith", "John", LocalDate.of(1980, 1, 1))));
    }
}

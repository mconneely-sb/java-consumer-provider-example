package com.example.javaservletprovider;

import au.com.dius.pact.provider.junitsupport.Provider;
import au.com.dius.pact.provider.junitsupport.loader.PactFolder;

/** Verifies the pact file produced locally by springboot-rest-client (run springboot-rest-client's tests first). */
@Provider("java-servlet-provider")
@PactFolder("../springboot-rest-client/target/pacts")
class ProviderPactFileTest extends AbstractProviderPactTest {
}

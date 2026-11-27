package com.example.javaservletprovider;

import au.com.dius.pact.provider.junitsupport.Provider;
import au.com.dius.pact.provider.junitsupport.loader.PactBroker;
import au.com.dius.pact.provider.junitsupport.loader.PactBrokerAuth;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

/**
 * Pulls the pacts for java-servlet-provider from a PactFlow (Pact Broker) instance and verifies them.
 * Only runs when -Dpactbroker.url is set; otherwise it is skipped.
 *
 * Settings (system properties, passed with -D):
 *   pactbroker.url             PactFlow base URL, e.g. https://your-tenant.pactflow.io
 *   pactbroker.auth.token      PactFlow read/write API token
 *   pact.provider.version      provider version to report results under (required to publish results)
 *   pact.verifier.publishResults  true to publish verification results back to PactFlow
 *   pact.provider.branch       optional provider branch to report results under
 */
@Provider("java-servlet-provider")
@PactBroker(
    url = "${pactbroker.url}",
    authentication = @PactBrokerAuth(token = "${pactbroker.auth.token}"))
@EnabledIfSystemProperty(named = "pactbroker.url", matches = ".+")
class ProviderPactFlowTest extends AbstractProviderPactTest {
}

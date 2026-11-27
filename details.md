The goal is to create a minimal, yet realistic, setup for contract testing between springboot-rest-client and java-servlet-provider.

The setup should be simple enough to understand quickly, but still reflect the real-world architecture and interactions between the consumer and provider.

The pilot contract. The consumer is springboot-rest-client and the provider is java-servlet-provider. The first interface is the PersonSearch (person search) endpoint, part of the provider API. They picked it on purpose:

Build two small apps that look like a scaled-down version of their world, so their developers can see their own code in it. These should be able to run locally without much effort

The provider should be a plain Java Servlet (not Spring).

The provider should run on an embedded Jetty or Tomcat (but if there is a simpler way to do this locally, use that), exposing a PersonSearch endpoint that takes search criteria and returns an XML list of matching persons. Generate the payload classes from a small XSD with JAXB, since that's almost certainly how they work today. Seed it with an in-memory repository so provider states have something to switch.
The provider side can use the Pact-JVM JUnit 5 provider verification with @State methods that set the repository's data, starting the servlet container in the test.

The consumer should be a Spring Boot app mirroring springboot-rest-client, with one PersonSearchClient class that makes the HTTP call.. 

Cover a few interactions rather than many. A good set is: search returns one or more matches (with type matchers and eachLike on the repeated person element), search returns no matches, and an "exists" check or "no persons match". Use clearly fake names and data throughout, since this is person-search data, which is sensitive.




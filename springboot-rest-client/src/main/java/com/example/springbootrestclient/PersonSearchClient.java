package com.example.springbootrestclient;

import com.example.springbootrestclient.xml.PersonSearchResponse;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.io.StringReader;
import java.util.List;

/** Calls the java-servlet-provideronline PersonSearch endpoint. */
@Component
public class PersonSearchClient {
    private final RestClient restClient;
    private final JAXBContext context;

    public PersonSearchClient(@Value("${provider.base-url:http://localhost:8081}") String baseUrl) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
        try {
            this.context = JAXBContext.newInstance(PersonSearchResponse.class);
        } catch (JAXBException e) {
            throw new IllegalStateException(e);
        }
    }

    public List<PersonSearchResponse.Person> searchByLastName(String lastName) {
        return search(lastName, null);
    }

    public boolean personExists(long personNumber) {
        return !search(null, personNumber).isEmpty();
    }

    private List<PersonSearchResponse.Person> search(String lastName, Long personNumber) {
        String xml = restClient.get()
            .uri(b -> {
                b.path("/person-search");
                if (lastName != null) b.queryParam("lastName", lastName);
                if (personNumber != null) b.queryParam("personNumber", personNumber);
                return b.build();
            })
            .accept(MediaType.APPLICATION_XML)
            .retrieve()
            .body(String.class);
        try {
            return ((PersonSearchResponse) context.createUnmarshaller().unmarshal(new StringReader(xml))).getPerson();
        } catch (JAXBException e) {
            throw new IllegalStateException("Invalid PersonSearch response", e);
        }
    }
}

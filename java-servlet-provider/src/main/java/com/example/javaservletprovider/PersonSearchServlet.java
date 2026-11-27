package com.example.javaservletprovider;

import com.example.javaservletprovider.xml.ObjectFactory;
import com.example.javaservletprovider.xml.PersonSearchResponse;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;

import javax.xml.datatype.DatatypeFactory;
import java.io.IOException;

/** GET /person-search?lastName=&amp;firstName=&amp;personNumber= */
public class PersonSearchServlet extends HttpServlet {
    private final PersonRepository repository;
    private final JAXBContext context;

    public PersonSearchServlet(PersonRepository repository) {
        this.repository = repository;
        try {
            this.context = JAXBContext.newInstance(PersonSearchResponse.class);
        } catch (JAXBException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String pn = req.getParameter("personNumber");
        Long personNumber;
        try {
            personNumber = pn == null ? null : Long.valueOf(pn);
        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "personNumber must be numeric");
            return;
        }
        try {
            ObjectFactory of = new ObjectFactory();
            PersonSearchResponse response = of.createPersonSearchResponse();
            DatatypeFactory df = DatatypeFactory.newInstance();
            for (Person p : repository.search(req.getParameter("lastName"), req.getParameter("firstName"), personNumber)) {
                PersonSearchResponse.Person x = of.createPersonSearchResponsePerson();
                x.setPersonNumber(p.personNumber());
                x.setLastName(p.lastName());
                x.setFirstName(p.firstName());
                x.setDateOfBirth(df.newXMLGregorianCalendar(p.dateOfBirth().toString()));
                response.getPerson().add(x);
            }
            resp.setContentType("application/xml");
            resp.setCharacterEncoding("UTF-8");
            Marshaller m = context.createMarshaller();
            m.marshal(response, resp.getOutputStream());
        } catch (Exception e) {
            throw new IOException(e);
        }
    }
}

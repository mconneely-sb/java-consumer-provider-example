package com.example.javaservletprovider;

import org.eclipse.jetty.ee10.servlet.ServletContextHandler;
import org.eclipse.jetty.ee10.servlet.ServletHolder;
import org.eclipse.jetty.server.Server;

/** Embedded Jetty hosting the PersonSearch servlet. */
public class ProviderServer {
    public static Server create(int port, PersonRepository repository) {
        Server server = new Server(port);
        ServletContextHandler ctx = new ServletContextHandler();
        ctx.setContextPath("/");
        ctx.addServlet(new ServletHolder(new PersonSearchServlet(repository)), "/person-search");
        server.setHandler(ctx);
        return server;
    }

    public static void main(String[] args) throws Exception {
        int port = Integer.getInteger("port", 8081);
        Server s = create(port, PersonRepository.seeded());
        s.start();
        System.out.println("java-servlet-provider running: http://localhost:" + port + "/person-search?lastName=Smith");
        s.join();
    }
}


package com.distribuida.books;


import io.helidon.logging.common.LogConfig;
import io.helidon.config.Config;
import io.helidon.webserver.WebServer;
import io.helidon.webserver.http.HttpRouting;
import io.helidon.webserver.observe.ObserveFeature;
import io.helidon.webserver.observe.health.HealthObserver;
import io.helidon.dbclient.health.DbClientHealthCheck;
import io.helidon.common.context.Contexts;
import io.helidon.dbclient.DbClient;
import com.distribuida.books.health.CustomLivenessCheck;
import com.distribuida.books.service.ConsulRegistrationService;




/**
 * The application main class.
 */
public class Main {


    /**
     * Cannot be instantiated.
     */
    private Main() {
    }


    /**
     * Application main entry point.
     * @param args command line arguments.
     */
    public static void main(String[] args) {
        
        // load logging configuration
        LogConfig.configureRuntime();

        // initialize global config from default configuration
        Config config = Config.create();
        Config.global(config);

        
        DbClient dbClient = DbClient.create(config.get("db"));
        Contexts.globalContext().register(dbClient);

        // Health checks
        ObserveFeature observe = ObserveFeature.builder()
        .addObserver(HealthObserver.builder()
                             .addCheck(DbClientHealthCheck.create(dbClient, config.get("db.health-check")))
                             .addCheck(new CustomLivenessCheck())
                             .build())
        .build();

        WebServer server = WebServer.builder()
                .config(config.get("server"))
                .addFeature(observe)
                .routing(Main::routing)
                .build()
                .start();

        // Register with Consul if enabled
        boolean consulEnabled = config.get("consul.enabled").asBoolean().orElse(false);
        ConsulRegistrationService consulService = null;
        if (consulEnabled) {
            consulService = new ConsulRegistrationService(config);
            consulService.register();
        }

        System.out.println("WEB server is up! http://localhost:" + server.port() + "/books");
        
        // Deregister from Consul on shutdown
        final ConsulRegistrationService finalConsulService = consulService;
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Shutting down...");
            if (finalConsulService != null) {
                finalConsulService.deregister();
            }
        }));

    }


    /**
     * Updates HTTP Routing.
     */
    static void routing(HttpRouting.Builder routing) {
        Config config = Config.global();
        String authorsUrl = config.get("app.authors-url").asString().orElse("http://localhost:8070");
        String customersUrl = config.get("app.customers-url").asString().orElse("http://localhost:8090");
        
        routing
               .register("/books", new BookService(authorsUrl, customersUrl))
               .register("/ping", new PingService())
               .get("/simple-greet", (req, res) -> res.send("Hello World!")); 
    }
}
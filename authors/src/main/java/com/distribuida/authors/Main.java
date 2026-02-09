
package com.distribuida.authors;


import com.distribuida.authors.repo.AuthorRepository;
import com.distribuida.authors.rest.AuthorService;
import com.distribuida.authors.rest.CustomLivenessCheck;
import com.distribuida.authors.rest.PingService;
import com.distribuida.authors.servicios.AuthorsLifecycle;
import io.helidon.logging.common.LogConfig;
import io.helidon.config.Config;
import io.helidon.webserver.WebServer;
import io.helidon.webserver.http.HttpRouting;
import io.helidon.webserver.observe.ObserveFeature;
import io.helidon.webserver.observe.health.HealthObserver;
import io.helidon.dbclient.health.DbClientHealthCheck;
import io.helidon.common.context.Contexts;
import io.helidon.dbclient.DbClient;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.configuration.FluentConfiguration;

import javax.sql.DataSource;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;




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

        // Run Flyway migrations if active
        if (config.get("flyway.active").asBoolean().orElse(false)) {
            runFlywayMigrations(config);
        }
        
        DbClient dbClient = DbClient.create(config.get("db"));
        Contexts.globalContext().register(dbClient);

        // Initialize AuthorRepository
        AuthorRepository authorRepository = new AuthorRepository(dbClient);

        // Initialize Consul lifecycle
        AuthorsLifecycle authorsLifecycle = new AuthorsLifecycle(config);
        
        // Register shutdown hook
        Runtime.getRuntime().addShutdownHook(new Thread(authorsLifecycle::stop));

        ObserveFeature observe = ObserveFeature.builder()
        .addObserver(HealthObserver.builder()
                             .addCheck(DbClientHealthCheck.create(dbClient, config.get("db.health-check")))
                             .addCheck(new CustomLivenessCheck())
                             .build())
        .build();

        WebServer server = WebServer.builder()
                .config(config.get("server"))
                .addFeature(observe)
                .routing(builder -> routing(builder, authorRepository, config))
                .build()
                .start();

        // Register with Consul after server starts
        authorsLifecycle.init();

        System.out.println("WEB server is up! http://localhost:" + server.port() + "/authors");

    }

    /**
     * Run Flyway database migrations.
     */
    private static void runFlywayMigrations(Config config) {
        try {
            String url = config.get("db.connection.url").asString()
                    .orElseThrow(() -> new IllegalStateException("Database URL not configured"));
            String username = config.get("db.connection.username").asString()
                    .orElseThrow(() -> new IllegalStateException("Database username not configured"));
            String password = config.get("db.connection.password").asString()
                    .orElseThrow(() -> new IllegalStateException("Database password not configured"));

            // Create HikariCP DataSource
            HikariConfig hikariConfig = new HikariConfig();
            hikariConfig.setJdbcUrl(url);
            hikariConfig.setUsername(username);
            hikariConfig.setPassword(password);
            hikariConfig.setMaximumPoolSize(5);
            
            DataSource dataSource = new HikariDataSource(hikariConfig);

            boolean baselineOnMigrate = config.get("flyway.baseline-on-migrate").asBoolean().orElse(true);

            FluentConfiguration flywayConfig = Flyway.configure()
                    .dataSource(dataSource)
                    .locations("classpath:db/migration")
                    .baselineOnMigrate(baselineOnMigrate);

            Flyway flyway = flywayConfig.load();
            flyway.migrate();

            System.out.println("Flyway migrations completed successfully");
        } catch (Exception e) {
            System.err.println("Failed to run Flyway migrations: " + e.getMessage());
            e.printStackTrace();
        }
    }


    /**
     * Updates HTTP Routing - for tests.
     */
    static void routing(HttpRouting.Builder routing) {
        Config config = Config.global();
        DbClient dbClient = Contexts.globalContext().get(DbClient.class)
                .orElseGet(() -> DbClient.create(config.get("db")));
        AuthorRepository authorRepository = new AuthorRepository(dbClient);
        routing(routing, authorRepository, config);
    }

    /**
     * Updates HTTP Routing.
     */
    static void routing(HttpRouting.Builder routing, AuthorRepository authorRepository, Config config) {
        routing
               .register("/greet", new GreetService())
               .register("/authors", new AuthorService(authorRepository, config))
               .register("/ping", new PingService())
               .get("/simple-greet", (req, res) -> res.send("Hello World!")); 
    }
}
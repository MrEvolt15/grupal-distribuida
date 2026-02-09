package com.distribuida.authors.servicios;

import io.helidon.config.Config;
import io.vertx.core.Vertx;
import io.vertx.ext.consul.CheckOptions;
import io.vertx.ext.consul.ConsulClient;
import io.vertx.ext.consul.ConsulClientOptions;
import io.vertx.ext.consul.ServiceOptions;

import java.net.InetAddress;
import java.util.List;
import java.util.UUID;
import java.util.logging.Logger;

/**
 * Manages Consul service registration and deregistration.
 */
public class AuthorsLifecycle {
    
    private static final Logger LOGGER = Logger.getLogger(AuthorsLifecycle.class.getName());
    
    private final String consulHost;
    private final Integer consulPort;
    private final Integer appPort;
    private String serviceId;
    private final Vertx vertx;

    public AuthorsLifecycle(Config config) {
        this.consulHost = config.get("consul.host").asString().orElse("127.0.0.1");
        this.consulPort = config.get("consul.port").asInt().orElse(8500);
        this.appPort = config.get("server.port").asInt().orElse(8070);
        this.vertx = Vertx.vertx();
    }

    /**
     * Register service with Consul on startup.
     */
    public void init() {
        LOGGER.info("*************************AuthorsLifecycle.init()");
        
        try {
            ConsulClientOptions options = new ConsulClientOptions()
                    .setHost(consulHost)
                    .setPort(consulPort);
            ConsulClient client = ConsulClient.create(vertx, options);

            serviceId = UUID.randomUUID().toString();
            String ipAddress = InetAddress.getLocalHost().getHostAddress();

            String urlCheck = String.format("http://%s:%d/ping", ipAddress, appPort);
            CheckOptions checkOptions = new CheckOptions()
                    .setHttp(urlCheck)
                    .setInterval("10s")
                    .setDeregisterAfter("10s");

            List<String> tags = List.of(
                    "traefik.enable=true",
                    "traefik.http.routers.authors.rule=PathPrefix(`/app-authors`)",
                    "traefik.http.middlewares.authors-stripprefix.stripPrefix.prefixes=/app-authors",
                    "traefik.http.routers.authors.middlewares=authors-stripprefix"
            );

            ServiceOptions serviceOptions = new ServiceOptions()
                    .setName("app-authors")
                    .setId(serviceId)
                    .setAddress(ipAddress)
                    .setPort(appPort)
                    .setCheckOptions(checkOptions)
                    .setTags(tags);

            client.registerService(serviceOptions)
                    .onSuccess(it -> LOGGER.info("Authors Registered service: " + serviceId))
                    .onFailure(err -> LOGGER.severe("Failed to register service: " + err.getMessage()));

        } catch (Exception e) {
            LOGGER.severe("Error during service registration: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Deregister service from Consul on shutdown.
     */
    public void stop() {
        LOGGER.info("*************************AuthorsLifecycle.stop()");
        
        // Only deregister if service was successfully registered
        if (serviceId == null) {
            LOGGER.warning("Service ID is null, skipping deregistration");
            if (vertx != null) {
                vertx.close();
            }
            return;
        }
        
        try {
            ConsulClientOptions options = new ConsulClientOptions()
                    .setHost(consulHost)
                    .setPort(consulPort);
            ConsulClient client = ConsulClient.create(vertx, options);

            client.deregisterService(serviceId)
                    .onSuccess(it -> LOGGER.info("Authors service deregistered: " + serviceId))
                    .onFailure(err -> LOGGER.severe("Failed to deregister service: " + err.getMessage()));
                    
        } catch (Exception e) {
            LOGGER.severe("Error during service deregistration: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (vertx != null) {
                vertx.close();
            }
        }
    }
}

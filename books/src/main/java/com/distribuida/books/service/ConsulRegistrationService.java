package com.distribuida.books.service;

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
 * Service for registering and deregistering from Consul using Vert.x
 */
public class ConsulRegistrationService {
    
    private static final Logger LOGGER = Logger.getLogger(ConsulRegistrationService.class.getName());
    
    private final String consulHost;
    private final Integer consulPort;
    private final Integer appPort;
    private String serviceId;
    private final Vertx vertx;
    
    public ConsulRegistrationService(Config config) {
        this.consulHost = config.get("consul.host").asString().orElse("127.0.0.1");
        this.consulPort = config.get("consul.port").asInt().orElse(8500);
        this.appPort = config.get("server.port").asInt().orElse(8070);
        this.vertx = Vertx.vertx();
    }
    
    /**
     * Register the service with Consul
     */
    public void register() {
        LOGGER.info("*************************ConsulRegistrationService.register()");
        
        try {
            ConsulClientOptions options = new ConsulClientOptions()
                    .setHost(consulHost)
                    .setPort(consulPort);
            ConsulClient client = ConsulClient.create(vertx, options);

            serviceId = UUID.randomUUID().toString();
            String ipAddress = InetAddress.getLocalHost().getHostAddress();

            String urlCheck = String.format("http://%s:%d/ping", ipAddress, appPort);
            LOGGER.info("Registering service at Consul: " + consulHost + ":" + consulPort);
            LOGGER.info("Service ID: " + serviceId + ", Address: " + ipAddress + ":" + appPort);
            LOGGER.info("Health check URL: " + urlCheck);
            
            CheckOptions checkOptions = new CheckOptions()
                    .setHttp(urlCheck)
                    .setInterval("10s")
                    .setDeregisterAfter("10s");

            List<String> tags = List.of(
                    "traefik.enable=true",
                    "traefik.http.routers.books.rule=PathPrefix(`/app-books`)",
                    "traefik.http.middlewares.books-stripprefix.stripPrefix.prefixes=/app-books",
                    "traefik.http.routers.books.middlewares=books-stripprefix"
            );

            ServiceOptions serviceOptions = new ServiceOptions()
                    .setName("app-books")
                    .setId(serviceId)
                    .setAddress(ipAddress)
                    .setPort(appPort)
                    .setCheckOptions(checkOptions)
                    .setTags(tags);

            client.registerService(serviceOptions)
                    .onSuccess(it -> LOGGER.info("Books service registered with Consul: " + serviceId))
                    .onFailure(err -> {
                        LOGGER.severe("Failed to register service: " + err.getMessage());
                        err.printStackTrace();
                    });

        } catch (Exception e) {
            LOGGER.severe("Error registering service with Consul: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Deregister the service from Consul
     */
    public void deregister() {
        LOGGER.info("*************************ConsulRegistrationService.deregister()");
        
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
                    .onSuccess(it -> LOGGER.info("Books service deregistered from Consul: " + serviceId))
                    .onFailure(err -> {
                        LOGGER.severe("Failed to deregister service: " + err.getMessage());
                        err.printStackTrace();
                    });
                    
        } catch (Exception e) {
            LOGGER.severe("Error deregistering service from Consul: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (vertx != null) {
                vertx.close();
            }
        }
    }
    
    public String getServiceId() {
        return serviceId;
    }
}

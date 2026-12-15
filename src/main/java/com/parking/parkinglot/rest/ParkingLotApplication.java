package com.parking.parkinglot.rest;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

import java.util.Map;

/**
 * Base path for all the REST endpoints of the application, e.g. /ParkingLot/resources/cars
 */
@ApplicationPath("/resources")
public class ParkingLotApplication extends Application {

    /**
     * GlassFish uses Jersey for REST. Jersey ignores @RolesAllowed on plain REST resources unless its
     * RolesAllowedDynamicFeature is registered, so without this anyone (even not logged in) could read the cars.
     * The class is registered by name to avoid a compile-time dependency on Jersey.
     */
    @Override
    public Map<String, Object> getProperties() {
        return Map.of("jersey.config.server.provider.classnames",
                "org.glassfish.jersey.server.filter.RolesAllowedDynamicFeature");
    }
}

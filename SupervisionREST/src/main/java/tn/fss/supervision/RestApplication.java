package tn.fss.supervision;

import org.glassfish.jersey.server.ResourceConfig;

/** Configuration JAX-RS : Jersey cherche les ressources dans ce package. */
public class RestApplication extends ResourceConfig {
    public RestApplication() {
        packages("tn.fss.supervision");
    }
}

package tn.fss.supervision;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.PathParam;

import java.util.List;
import java.util.Map;

/** Ressource REST (équivalent de CalculRest dans le TP). */
@Path("/supervision")
@Produces(MediaType.APPLICATION_JSON)
public class SupervisionRest {

    private final Supervision supervision = new Supervision();

    // GET /api/supervision/serveurs
    @GET
    @Path("/serveurs")
    public List<StatutServeur> tous() {
        return supervision.verifierTous();
    }

    // GET /api/supervision/verifier?hote=localhost&port=8080
    @GET
    @Path("/verifier")
    public Response verifier(@QueryParam("hote") String hote,
                             @QueryParam("port") int port) {
        if (hote == null || hote.isBlank() || port < 1 || port > 65535) {
            return erreur("Paramètres obligatoires : hote et port (1 à 65535)");
        }
        return Response.ok(supervision.verifier(hote, hote, port)).build();
    }

    // GET /api/supervision/statistiques
    @GET
    @Path("/statistiques")
    public Map<String, Object> statistiques() {
        return supervision.statistiques();
    }

    // POST /api/supervision/serveurs   (corps JSON : nom, hote, port)
    @POST
    @Path("/serveurs")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response ajouter(Serveur serveur) {
        if (serveur == null || serveur.getNom() == null || serveur.getNom().isBlank()
                || serveur.getHote() == null || serveur.getHote().isBlank()
                || serveur.getPort() < 1 || serveur.getPort() > 65535) {
            return erreur("Corps JSON attendu : nom, hote et port (1 à 65535)");
        }
        supervision.ajouter(serveur);
        return Response.status(Response.Status.CREATED).entity(serveur).build();
    }

    private Response erreur(String message) {
        return Response.status(Response.Status.BAD_REQUEST)
                .entity(Map.of("erreur", message))
                .build();
    }
    // DELETE /api/supervision/serveurs/{nom}
    @DELETE
    @Path("/serveurs/{nom}")
    public Response supprimer(@PathParam("nom") String nom) {
        if (supervision.supprimer(nom)) {
            return Response.ok(Map.of("message", "Serveur supprimé : " + nom)).build();
        }
        return Response.status(Response.Status.NOT_FOUND)
                .entity(Map.of("erreur", "Serveur introuvable : " + nom))
                .build();
    }
}

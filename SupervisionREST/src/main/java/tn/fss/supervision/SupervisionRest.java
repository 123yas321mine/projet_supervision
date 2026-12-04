package tn.fss.supervision;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
import java.util.Map;

/** Ressource REST : les serveurs sont stockés dans MySQL (table serveurs). */
@Path("/supervision")
@Produces(MediaType.APPLICATION_JSON)
public class SupervisionRest {

    private final Supervision supervision = new Supervision();

    // GET /api/supervision/serveurs : état (UP ou DOWN) de chaque serveur de la base
    @GET
    @Path("/serveurs")
    public List<StatutServeur> tous() {
        return supervision.verifierTous();
    }

    // GET /api/supervision/liste : le contenu de la table serveurs (avec les id)
    @GET
    @Path("/liste")
    public List<Serveur> liste() {
        return supervision.lister();
    }

    // GET /api/supervision/verifier?hote=localhost&port=8080
    @GET
    @Path("/verifier")
    public Response verifier(@QueryParam("hote") String hote,
                             @QueryParam("port") int port) {
        if (hote == null || hote.isBlank() || port < 1 || port > 65535) {
            return erreur(Response.Status.BAD_REQUEST, "Paramètres obligatoires : hote et port (1 à 65535)");
        }
        return Response.ok(supervision.verifier(hote, hote, port)).build();
    }

    // GET /api/supervision/statistiques
    @GET
    @Path("/statistiques")
    public Map<String, Object> statistiques() {
        return supervision.statistiques();
    }

    // POST /api/supervision/serveurs   (corps JSON : nom, hote, port) = INSERT
    @POST
    @Path("/serveurs")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response ajouter(Serveur serveur) {
        if (serveur == null || serveur.getNom() == null || serveur.getNom().isBlank()
                || serveur.getHote() == null || serveur.getHote().isBlank()
                || serveur.getPort() < 1 || serveur.getPort() > 65535) {
            return erreur(Response.Status.BAD_REQUEST, "Corps JSON attendu : nom, hote et port (1 à 65535)");
        }
        if (supervision.existe(serveur.getNom())) {
            return erreur(Response.Status.CONFLICT, "Un serveur nommé « " + serveur.getNom() + " » existe déjà");
        }
        serveur.setId(null); // l'id est généré par MySQL
        supervision.ajouter(serveur);
        return Response.status(Response.Status.CREATED).entity(serveur).build();
    }

    // DELETE /api/supervision/serveurs/{nom} = DELETE
    @DELETE
    @Path("/serveurs/{nom}")
    public Response supprimer(@PathParam("nom") String nom) {
        if (supervision.supprimer(nom)) {
            return Response.ok(Map.of("message", "Serveur supprimé : " + nom)).build();
        }
        return erreur(Response.Status.NOT_FOUND, "Serveur introuvable : " + nom);
    }

    private Response erreur(Response.Status statut, String message) {
        return Response.status(statut).entity(Map.of("erreur", message)).build();
    }
}

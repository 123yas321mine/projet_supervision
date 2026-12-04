package tn.fss.supervision;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Assistant IA : envoie l'état actuel des serveurs à l'API Claude et renvoie sa réponse.
 * La clé d'API est lue dans la variable d'environnement ANTHROPIC_API_KEY (jamais dans le code).
 */
@Path("/assistant")
@Produces(MediaType.APPLICATION_JSON)
public class AssistantRest {

    private static final String API_URL = "https://api.anthropic.com/v1/messages";
    private static final String MODELE = "claude-haiku-5-5"; // à vérifier dans la documentation de l'API
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10)).build();

    private final Supervision supervision = new Supervision();

    /** Corps JSON attendu : { "question": "..." } (vide = résumé général). */
    public static class Question {
        private String question;
        public String getQuestion() { return question; }
        public void setQuestion(String question) { this.question = question; }
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response demander(Question q) {
        String cle = System.getenv("ANTHROPIC_API_KEY");
        if (cle == null || cle.isBlank()) {
            return erreur(503, "Assistant IA non configuré : la variable ANTHROPIC_API_KEY est absente.");
        }
        String question = (q == null || q.getQuestion() == null || q.getQuestion().isBlank())
                ? "Fais un résumé de l'état du data center et dis ce qui demande une action."
                : q.getQuestion();
        if (question.length() > 500) {
            question = question.substring(0, 500);
        }
        try {
            List<StatutServeur> etat = supervision.verifierTous();
            Map<String, Object> corps = new LinkedHashMap<>();
            corps.put("model", MODELE);
            corps.put("max_tokens", 500);
            corps.put("system", "Tu es l'assistant du tableau de bord de supervision d'un data center. "
                    + "Réponds en français, en 5 phrases maximum, sans inventer de données. "
                    + "Voici l'état actuel des serveurs en JSON (UP = répond, DOWN = ne répond pas, "
                    + "latenceMs = temps de connexion TCP, -1 si DOWN) : " + MAPPER.writeValueAsString(etat));
            corps.put("messages", List.of(Map.of("role", "user", "content", question)));

            HttpRequest requete = HttpRequest.newBuilder(URI.create(API_URL))
                    .timeout(Duration.ofSeconds(40))
                    .header("x-api-key", cle)
                    .header("anthropic-version", "2023-06-01")
                    .header("content-type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(MAPPER.writeValueAsString(corps)))
                    .build();
            HttpResponse<String> reponse = HTTP.send(requete, HttpResponse.BodyHandlers.ofString());
            JsonNode racine = MAPPER.readTree(reponse.body());
            if (reponse.statusCode() != 200) {
                return erreur(502, "L'API a répondu : "
                        + racine.path("error").path("message").asText("erreur " + reponse.statusCode()));
            }
            String texte = racine.path("content").path(0).path("text").asText("");
            return Response.ok(Map.of("reponse", texte)).build();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return erreur(502, "Appel interrompu");
        } catch (Exception e) {
            return erreur(502, "Appel à l'API impossible : " + e.getMessage());
        }
    }

    private Response erreur(int statut, String message) {
        return Response.status(statut).entity(Map.of("erreur", message)).build();
    }
}

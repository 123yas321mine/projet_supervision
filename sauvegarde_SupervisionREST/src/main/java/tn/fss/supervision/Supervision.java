package tn.fss.supervision;

import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

/** Classe métier (équivalent de Calculatrice dans le TP). */
public class Supervision {

    // static : Jersey crée une instance de la ressource par requête,
    // la liste doit donc être partagée entre toutes les requêtes.
    private static final List<Serveur> SERVEURS = new CopyOnWriteArrayList<>();

    static {
        SERVEURS.add(new Serveur("Tomcat (cette API)", "localhost", 8080));
        SERVEURS.add(new Serveur("Service SOAP", "localhost", 8081));
        SERVEURS.add(new Serveur("Serveur inexistant", "localhost", 9999));
        SERVEURS.add(new Serveur("DNS Google", "8.8.8.8", 53));
    }

    public StatutServeur verifier(String nom, String hote, int port) {
        long debut = System.nanoTime();
        try (Socket s = new Socket()) {
            s.connect(new InetSocketAddress(hote, port), 2000);
            long ms = (System.nanoTime() - debut) / 1_000_000;
            return new StatutServeur(nom, hote, port, "UP", ms);
        } catch (Exception e) {
            return new StatutServeur(nom, hote, port, "DOWN", -1);
        }
    }
    public boolean supprimer(String nom) {
        return SERVEURS.removeIf(s -> s.getNom().equalsIgnoreCase(nom));
    }

    public List<StatutServeur> verifierTous() {
        return SERVEURS.parallelStream()
                .map(s -> verifier(s.getNom(), s.getHote(), s.getPort()))
                .collect(Collectors.toList());
    }

    public Serveur ajouter(Serveur serveur) {
        SERVEURS.add(serveur);
        return serveur;
    }

    public Map<String, Object> statistiques() {
        List<StatutServeur> liste = verifierTous();
        long up = liste.stream().filter(s -> "UP".equals(s.getEtat())).count();
        int total = liste.size();
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("total", total);
        m.put("up", up);
        m.put("down", total - up);
        m.put("disponibilite", (total == 0 ? 0 : up * 100 / total) + "%");
        return m;
    }
}

package tn.fss.supervision;

import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Classe métier : vérifie les serveurs enregistrés dans MySQL. */
public class Supervision {

    private final ServeurDAO dao = new ServeurDAO();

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

    public List<StatutServeur> verifierTous() {
        return dao.findAll().parallelStream()
                .map(s -> verifier(s.getNom(), s.getHote(), s.getPort()))
                .collect(Collectors.toList());
    }

    public List<Serveur> lister() {
        return dao.findAll();
    }

    public boolean existe(String nom) {
        return dao.findByNom(nom) != null;
    }

    public Serveur ajouter(Serveur serveur) {
        dao.save(serveur);
        return serveur;
    }

    public boolean supprimer(String nom) {
        return dao.deleteByNom(nom);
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

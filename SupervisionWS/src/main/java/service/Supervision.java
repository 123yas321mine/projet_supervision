package service;

import jakarta.jws.WebService;

import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.List;
import java.util.stream.Collectors;

@WebService(endpointInterface = "service.ISupervision",
        serviceName = "SupervisionWS",
        portName = "SupervisionPort",
        targetNamespace = "http://service/")
public class Supervision implements ISupervision {

    // Les serveurs sont stockés dans MySQL (table serveurs, base datacenterdb)
    private final ServeurDAO dao = new ServeurDAO();

    @Override
    public StatutServeur verifierServeur(String hote, int port) {
        return tester(hote, hote, port);
    }

    @Override
    public List<StatutServeur> verifierTous() {
        return dao.findAll().parallelStream()
                .map(s -> tester(s.getNom(), s.getHote(), s.getPort()))
                .collect(Collectors.toList());
    }

    @Override
    public void ajouterServeur(String nom, String hote, int port) {
        if (dao.findByNom(nom) != null) {
            // devient un SOAP Fault côté client
            throw new IllegalArgumentException("Un serveur nommé « " + nom + " » existe déjà");
        }
        dao.save(new Serveur(nom, hote, port));
    }

    @Override
    public boolean supprimerServeur(String nom) {
        return dao.deleteByNom(nom);
    }

    private StatutServeur tester(String nom, String hote, int port) {
        long debut = System.nanoTime();
        try (Socket s = new Socket()) {
            s.connect(new InetSocketAddress(hote, port), 2000);
            long ms = (System.nanoTime() - debut) / 1_000_000;
            return new StatutServeur(nom, hote, port, "UP", ms);
        } catch (Exception e) {
            return new StatutServeur(nom, hote, port, "DOWN", -1);
        }
    }
}

package service;

import jakarta.jws.WebService;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

@WebService(endpointInterface = "service.ISupervision",
        serviceName = "SupervisionWS",
        portName = "SupervisionPort",
        targetNamespace = "http://service/")
public class Supervision implements ISupervision {

    private record Cible(String nom, String hote, int port) { }

    private final List<Cible> cibles = new CopyOnWriteArrayList<>();

    public Supervision() {
        cibles.add(new Cible("Service SOAP (celui-ci)", "localhost", 8081));
        cibles.add(new Cible("Tomcat", "localhost", 8080));
        cibles.add(new Cible("Serveur inexistant", "localhost", 9999));
        cibles.add(new Cible("DNS Google", "8.8.8.8", 53));
    }
    @Override
    public boolean supprimerServeur(String nom) {
        return cibles.removeIf(c -> c.nom().equalsIgnoreCase(nom));
    }
    @Override
    public StatutServeur verifierServeur(String hote, int port) {
        return tester(hote, hote, port);
    }

    @Override
    public List<StatutServeur> verifierTous() {
        return cibles.parallelStream()
                .map(c -> tester(c.nom(), c.hote(), c.port()))
                .collect(Collectors.toList());
    }

    @Override
    public void ajouterServeur(String nom, String hote, int port) {
        cibles.add(new Cible(nom, hote, port));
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
package serveur;
import jakarta.xml.ws.Endpoint;
import service.Supervision;
public class ServeurJWS {
    public static void main(String[] args) {
        String url = "http://localhost:8081/supervision";
        Endpoint.publish(url, new Supervision());
        System.out.println("Service publié : " + url + "?wsdl");
    }
}
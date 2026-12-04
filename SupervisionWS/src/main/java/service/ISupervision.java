package service;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebService;
import java.util.List;

@WebService(name = "ISupervision", targetNamespace = "http://service/")
public interface ISupervision {
    @WebMethod(operationName = "supprimerServeur")
    boolean supprimerServeur(@WebParam(name = "nom") String nom);

    @WebMethod(operationName = "verifierServeur")
    StatutServeur verifierServeur(@WebParam(name = "hote") String hote,
                                  @WebParam(name = "port") int port);

    @WebMethod(operationName = "verifierTous")
    List<StatutServeur> verifierTous();

    @WebMethod(operationName = "ajouterServeur")
    void ajouterServeur(@WebParam(name = "nom") String nom,
                        @WebParam(name = "hote") String hote,
                        @WebParam(name = "port") int port);
}
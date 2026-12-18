package Exceptions;

public abstract class RegraDeNegocioException extends Exception {
    public RegraDeNegocioException(String message) {
        super(message);
    }

    public  String getCategoria(){
        return "Regra de Negocio";
    }
}

package Exceptions;

public class OperacaoInvalidaException extends RegraDeNegocioException {
    public OperacaoInvalidaException(String message) {
        super(message);
    }

    @Override
    public String getCategoria() {
        return "Operação invalida";
    }
}

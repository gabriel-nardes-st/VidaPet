package Exceptions;

public class AgendamentoInvalidoException extends RegraDeNegocioException {
    public AgendamentoInvalidoException(String message) {
        super(message);
    }

    @Override
    public String getCategoria(){
        return "Agendamento invalido";
    }
}

package desafio.projeto.desafio.exception;

public class DuplicateVoteException extends RuntimeException {

    public DuplicateVoteException() {
        super("Usuário já votou nesta pauta");
    }

    public DuplicateVoteException(String message) {
        super(message);
    }
}


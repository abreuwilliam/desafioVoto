package desafio.projeto.desafio.component;

import org.springframework.stereotype.Component;

import java.util.Random;

@Component
public class CpfValidatorClient {

    private final Random random = new Random();

    public CpfValidationResponse validarCpf(String cpf) {
        boolean cpfValido = random.nextDouble() < 0.8;

        if (!cpfValido) {
            return new CpfValidationResponse(cpf, false, null);
        }

        boolean podeVotar = random.nextBoolean();

        return new CpfValidationResponse(
                cpf,
                true,
                podeVotar ? StatusVoto.ABLE_TO_VOTE : StatusVoto.UNABLE_TO_VOTE
        );
    }

    public record CpfValidationResponse(String cpf, boolean valido, StatusVoto status) {}

    public enum StatusVoto {
        ABLE_TO_VOTE, UNABLE_TO_VOTE
    }
}

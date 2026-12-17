package br.com.academiadosdevs.javaquest.servico;

import org.springframework.stereotype.Component;

/**
 * Usuário fixo do MVP: sempre o id 1 (criado pela migração {@code V2__usuario_padrao.sql}).
 * Quando houver autenticação, esta classe é a única que muda.
 */
@Component
public class UsuarioFixo implements UsuarioAtual {

    private static final Long ID_PADRAO = 1L;

    @Override
    public Long id() {
        return ID_PADRAO;
    }
}

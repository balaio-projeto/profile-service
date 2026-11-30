package br.com.balaio.profile.account.application;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.balaio.profile.account.application.port.in.CadastrarContaPublicaUseCase;
import br.com.balaio.profile.account.application.port.out.CodificarSenhaPort;
import br.com.balaio.profile.account.application.port.out.ContasPort;
import br.com.balaio.profile.account.application.port.out.CriarPerfilInicialPort;
import br.com.balaio.profile.account.domain.Conta;
import br.com.balaio.profile.account.domain.Email;
import br.com.balaio.profile.account.domain.EmailJaCadastradoException;
import br.com.balaio.profile.account.domain.Papel;
import br.com.balaio.profile.account.domain.PoliticaSenha;
import br.com.balaio.profile.account.domain.SenhaFacilDeAdivinharException;

@Service
public class CadastrarContaPublicaService implements CadastrarContaPublicaUseCase {
    private final ContasPort contas;
    private final CodificarSenhaPort senhas;
    private final CriarPerfilInicialPort perfisIniciais;

    public CadastrarContaPublicaService(ContasPort contas, CodificarSenhaPort senhas,
                                        CriarPerfilInicialPort perfisIniciais) {
        this.contas = contas;
        this.senhas = senhas;
        this.perfisIniciais = perfisIniciais;
    }

    @Override
    @Transactional
    public ContaPublicaCadastrada cadastrar(CadastrarContaPublicaComando comando) {
        if (comando == null) {
            throw new CadastroPublicoInvalidoException();
        }
        String nome;
        Email email;
        Papel papel;
        try {
            nome = Conta.normalizarNome(comando.nome());
            email = new Email(comando.email());
            PoliticaSenha.validar(comando.senha());
            papel = papelPublico(comando.papelSolicitado());
        } catch (SenhaFacilDeAdivinharException exception) {
            throw exception;
        } catch (IllegalArgumentException exception) {
            throw new CadastroPublicoInvalidoException();
        }

        try {
            if (contas.buscarPorEmail(email).isPresent()) {
                throw new EmailJaCadastradoException();
            }

            var conta = new Conta(UUID.randomUUID(), nome, email,
                    senhas.codificar(comando.senha()), papel, false);
            contas.salvar(conta);
            if (papel == Papel.ARTESAO) {
                perfisIniciais.criarParaConta(conta);
            }
            return new ContaPublicaCadastrada(conta.id(), conta.nome(), conta.email().valor(), conta.papel());
        } catch (EmailJaCadastradoException exception) {
            throw exception;
        } catch (RuntimeException exception) {
            throw new CadastroPublicoException();
        }
    }

    private Papel papelPublico(String papelSolicitado) {
        if (papelSolicitado == null) {
            return Papel.COMPRADOR;
        }
        return switch (papelSolicitado) {
            case "comprador" -> Papel.COMPRADOR;
            case "artesao" -> Papel.ARTESAO;
            default -> throw new CadastroPublicoInvalidoException();
        };
    }
}

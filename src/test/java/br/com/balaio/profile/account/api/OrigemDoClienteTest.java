package br.com.balaio.profile.account.api;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.mock.web.MockHttpServletRequest;

class OrigemDoClienteTest {
    @ParameterizedTest
    @ValueSource(strings = { "198.51.100.7", "2001:db8::10", " 203.0.113.5 " })
    void usaOEnderecoInjetadoPeloGateway(String endereco) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr("10.0.0.2");
        request.addHeader(OrigemDoCliente.CABECALHO_DO_GATEWAY, endereco);

        assertThat(OrigemDoCliente.de(request)).isEqualTo(endereco.strip());
    }

    @ParameterizedTest
    @ValueSource(strings = { "", "desconhecido", "198.51.100.7, 10.0.0.1", "<script>" })
    void ignoraValorQueNaoEhEnderecoIpEUsaAConexao(String valor) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr("10.0.0.2");
        request.addHeader(OrigemDoCliente.CABECALHO_DO_GATEWAY, valor);

        assertThat(OrigemDoCliente.de(request)).isEqualTo("10.0.0.2");
    }

    @Test
    void semCabecalhoUsaOEnderecoDaConexao() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr("127.0.0.1");

        assertThat(OrigemDoCliente.de(request)).isEqualTo("127.0.0.1");
    }
}

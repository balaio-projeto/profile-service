package br.com.balaio.profile.account.api;

import java.util.regex.Pattern;

import jakarta.servlet.http.HttpServletRequest;

public final class OrigemDoCliente {
    public static final String CABECALHO_DO_GATEWAY = "X-Balaio-Client-Ip";
    private static final Pattern ENDERECO_IP = Pattern.compile("[0-9A-Fa-f:.]{2,45}");

    private OrigemDoCliente() {
    }

    public static String de(HttpServletRequest request) {
        String informadaPeloGateway = request.getHeader(CABECALHO_DO_GATEWAY);
        if (informadaPeloGateway != null && ENDERECO_IP.matcher(informadaPeloGateway.strip()).matches()) {
            return informadaPeloGateway.strip();
        }
        return request.getRemoteAddr();
    }
}

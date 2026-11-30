package br.com.balaio.profile.account.domain;

public class UltimoAdministradorException extends RuntimeException {
    public UltimoAdministradorException() {
        super("Esta é a única conta de administrador. Defina outro administrador antes de alterar este papel.");
    }
}

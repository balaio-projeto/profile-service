package br.com.balaio.profile.artisan.media;

public class MidiaException extends RuntimeException {
    public enum Motivo { ARQUIVO_INVALIDO, ARQUIVO_MUITO_GRANDE, FORMATO_NAO_SUPORTADO,
        STORAGE_INDISPONIVEL, MIDIA_NAO_ENCONTRADA, CONFLITO }
    private final Motivo motivo;

    public MidiaException(Motivo motivo) {
        super(switch (motivo) {
            case ARQUIVO_INVALIDO -> "Envie uma imagem JPEG, PNG ou WebP de até 2 MB.";
            case ARQUIVO_MUITO_GRANDE -> "A imagem deve ter no máximo 2 MB. Escolha um arquivo menor.";
            case FORMATO_NAO_SUPORTADO -> "Envie uma imagem JPEG, PNG ou WebP.";
            case STORAGE_INDISPONIVEL -> "O envio de imagens está temporariamente indisponível. Tente novamente em alguns instantes.";
            case MIDIA_NAO_ENCONTRADA -> "Não encontramos esta imagem.";
            case CONFLITO -> "A imagem foi atualizada enquanto você fazia a alteração. Atualize a página e tente novamente.";
        });
        this.motivo = motivo;
    }
    public Motivo motivo() { return motivo; }
}

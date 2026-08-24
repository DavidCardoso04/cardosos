package com.cardosos.integrations.web;

import com.cardosos.integrations.oauth.OAuthProvider;
import com.cardosos.integrations.oauth.OAuthTokenClient;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * A autorizacao inicial destes servicos e manual e feita uma unica vez (§720). Tres
 * endpoints tornam-na praticavel sem scripts avulsos:
 *
 *  - authorize-url: devolve o URL a abrir no browser (so admin);
 *  - callback: recebe o redirect do proprio servico e troca o codigo por tokens;
 *  - exchange: a mesma troca, a mao, para quando o callback nao for possivel.
 *
 * O callback **nao pode** exigir token: quem o chama e o browser vindo do Spotify, sem
 * cabecalho nenhum. Fica protegido pelo `state`: um valor aleatorio gerado no
 * authorize-url, guardado aqui por dez minutos e verificado a chegada. Sem isso, qualquer
 * pessoa podia mandar um codigo da conta dela e ligar este site a essa conta.
 */
@RestController
@RequestMapping("/api/v1/admin/oauth")
class OAuthAdminController {

    private static final Map<OAuthProvider, String> SCOPES = Map.of(
            OAuthProvider.SPOTIFY, "user-read-currently-playing user-top-read");

    private static final Duration VALIDADE_DO_ESTADO = Duration.ofMinutes(10);

    private record EstadoPendente(String valor, Instant expiraEm) {
    }

    private final Map<OAuthProvider, EstadoPendente> estados = new ConcurrentHashMap<>();

    private final OAuthTokenClient tokenClient;
    private final String spotifyAuthorizeUrl;

    OAuthAdminController(OAuthTokenClient tokenClient,
                         @Value("${spotify.authorize-url}") String spotifyAuthorizeUrl) {
        this.tokenClient = tokenClient;
        this.spotifyAuthorizeUrl = spotifyAuthorizeUrl;
    }

    record ExchangeRequest(@NotBlank String code) {
    }

    @GetMapping("/{provider}/authorize-url")
    Map<String, String> authorizeUrl(@PathVariable String provider) {
        OAuthProvider p = parse(provider);
        String state = UUID.randomUUID().toString();
        estados.put(p, new EstadoPendente(state, Instant.now().plus(VALIDADE_DO_ESTADO)));

        return Map.of("url", tokenClient.authorizeUrl(p, spotifyAuthorizeUrl, SCOPES.get(p), state));
    }

    /** Para onde o servico redireciona o browser depois do "Autorizar". */
    @GetMapping(value = "/{provider}/callback", produces = MediaType.TEXT_HTML_VALUE)
    ResponseEntity<String> callback(@PathVariable String provider,
                                    @RequestParam(required = false) String code,
                                    @RequestParam(required = false) String state,
                                    @RequestParam(required = false) String error) {
        OAuthProvider p = parse(provider);

        if (error != null) {
            // O utilizador carregou em "Cancelar", ou o servico recusou.
            return pagina(HttpStatus.BAD_REQUEST, "Autorizacao recusada: " + error);
        }
        if (code == null || state == null || !estadoValido(p, state)) {
            // Estado que nao bate certo: ou expirou, ou o pedido nao veio deste site.
            return pagina(HttpStatus.BAD_REQUEST, "Pedido invalido ou expirado. Gerar o URL outra vez.");
        }

        estados.remove(p);
        tokenClient.exchangeCode(p, code);
        return pagina(HttpStatus.OK, p.name() + " ligado. Ja podes fechar esta pagina.");
    }

    @PostMapping("/{provider}/exchange")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void exchange(@PathVariable String provider, @RequestBody ExchangeRequest request) {
        tokenClient.exchangeCode(parse(provider), request.code());
    }

    private boolean estadoValido(OAuthProvider provider, String state) {
        EstadoPendente pendente = estados.get(provider);
        return pendente != null
                && pendente.expiraEm().isAfter(Instant.now())
                && java.security.MessageDigest.isEqual(
                        pendente.valor().getBytes(java.nio.charset.StandardCharsets.UTF_8),
                        state.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    private static ResponseEntity<String> pagina(HttpStatus estado, String mensagem) {
        return ResponseEntity.status(estado)
                .contentType(MediaType.TEXT_HTML)
                .body("<!doctype html><meta charset=\"utf-8\"><title>CardosOS</title>"
                        + "<body style=\"font-family:system-ui;padding:40px\"><p>" + mensagem + "</p></body>");
    }

    private static OAuthProvider parse(String provider) {
        try {
            return OAuthProvider.from(provider);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Provider desconhecido: " + provider);
        }
    }
}

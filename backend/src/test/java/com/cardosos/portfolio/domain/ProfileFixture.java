package com.cardosos.portfolio.domain;

/**
 * Vive neste pacote de proposito: o construtor do Profile e protegido (exigencia do JPA), e
 * so aqui se lhe chega sem o tornar publico so por causa dos testes.
 */
public final class ProfileFixture {

    private ProfileFixture() {
    }

    public static Profile perfilDeTeste() {
        Profile perfil = new Profile();
        perfil.applyEdit(new ProfileEdit(
                "Suporte Aplicacional", "Application Support",
                "linha pt", "line en",
                "bio pt", "bio en",
                "lead pt", "lead en",
                "Lisboa, Portugal", "Lisbon, Portugal",
                "Aberto a propostas", "Open to offers",
                "Portugues nativo", "Portuguese native",
                "legenda pt", "caption en",
                "alt pt", "alt en",
                "https://github.com/x", "https://linkedin.com/in/x",
                "Pessoa de Teste", "SiteDeTeste", "https://exemplo.invalid",
                "Pessoa de Teste — Suporte", "Test Person — Support",
                "descricao meta pt", "meta description en",
                "Gosto de sistemas que se aguentam.\nPrefiro código que se lê.", null,
                "música e corrida", null));
        return perfil;
    }
}

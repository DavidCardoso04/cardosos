# ADR-003: Autenticação com JWT próprio, sem Keycloak

> Extraído do `CardosOS-Documento-Tecnico.md` §5 sem alterações de conteúdo.

**Estado:** Aceite

**Contexto.** Existe exatamente **um** utilizador administrador. Não há registo público nem federação de identidade.

**Decisão.** Spring Security + JWT assinado com HMAC-SHA256, access token de 15 min, refresh token opaco (hash em BD) de 7 dias, rotativo.

**Porquê.** Keycloak seria mais um container de 500+ MB e várias horas de configuração para gerir um único utilizador. OAuth2 completo teria a mesma desproporção. O JWT próprio é ~150 linhas de código, demonstra domínio de Spring Security, e é adequado ao problema. Escolher a solução proporcional **é** a competência a demonstrar.

**Consequências.** Sem SSO nem MFA. Se algum dia houver mais utilizadores ou requisitos de conformidade, migra-se para um IdP.

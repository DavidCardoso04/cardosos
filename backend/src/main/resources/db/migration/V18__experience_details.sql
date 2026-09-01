-- Campos que faltavam para gerir o percurso no painel, e os proprios das certificacoes.
--
-- expires_at e coluna propria e nao end_date: "quando sai" e "quando caduca" sao ideias
-- diferentes, e mistura-las fazia a duracao mentir.
alter table portfolio_experience
    add column organization_url text,
    add column technologies     varchar(300),
    add column credential_id    varchar(120),
    add column credential_url   text,
    add column expires_at       date;

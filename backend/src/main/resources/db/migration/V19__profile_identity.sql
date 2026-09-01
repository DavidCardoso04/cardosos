-- A identidade sai do codigo e passa a viver aqui: o nome, o nome do site, o dominio e
-- os metadados. Ate agora estavam escritos em catorze ficheiros do front-end e no prompt
-- do assistente, e quem clonasse o projeto tinha de os cacar um a um.
alter table portfolio_profile
    add column owner_name           varchar(120) not null default 'David Cardoso',
    add column site_name            varchar(80),
    add column site_url             text,
    add column meta_title_pt        varchar(200),
    add column meta_title_en        varchar(200),
    add column meta_description_pt  text,
    add column meta_description_en  text;

-- Copiado a letra do que estava no codigo: depois desta migracao o site tem de mostrar
-- exatamente o mesmo texto.
update portfolio_profile set
    site_name           = 'CardosOS',
    site_url            = 'https://cardosos.dev',
    meta_title_pt       = 'David Cardoso — Suporte e Desenvolvimento Aplicacional',
    meta_title_en       = 'David Cardoso — Application Support & Development',
    meta_description_pt = $desc_pt$Portfólio que se lê a si próprio: os projetos, as linguagens e o percurso vêm do GitHub e da base de dados, não de texto escrito há seis meses.$desc_pt$,
    meta_description_en = $desc_en$A portfolio that reads itself: the projects, languages and track record come from GitHub and the database, not from text written six months ago.$desc_en$
where id = 1;

-- O default existia so para a coluna poder nascer not null com a linha ja criada. Sai
-- agora: um nome escondido no esquema e a proxima pessoa a perguntar de onde vem.
alter table portfolio_profile alter column owner_name drop default;

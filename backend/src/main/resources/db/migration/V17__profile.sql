-- O texto que o site diz sobre o David vivia no dicionario i18n do front-end: mudar a
-- disponibilidade exigia commit, build e deploy. Passa para aqui, com PT e EN.
--
-- Linha unica garantida pela base de dados, nao por convencao: o check impede que alguem
-- insira um segundo perfil e o site passe a ter duas verdades.
create table portfolio_profile (
    id                smallint primary key default 1 check (id = 1),
    role_pt           varchar(160) not null,
    role_en           varchar(160) not null,
    hero_line_pt      text         not null,
    hero_line_en      text         not null,
    bio_pt            text         not null,
    bio_en            text         not null,
    about_lead_pt     text         not null,
    about_lead_en     text         not null,
    base_pt           varchar(120) not null,
    base_en           varchar(120) not null,
    availability_pt   varchar(160) not null,
    availability_en   varchar(160) not null,
    languages_pt      varchar(160) not null,
    languages_en      varchar(160) not null,
    photo_caption_pt  varchar(160) not null,
    photo_caption_en  varchar(160) not null,
    photo_alt_pt      varchar(200) not null,
    photo_alt_en      varchar(200) not null,
    github_url        text         not null,
    linkedin_url      text         not null,
    updated_at        timestamptz  not null default now()
);

-- Copiado a letra do dictionary.ts: depois desta migracao o site tem de mostrar texto
-- indistinguivel do de antes.
insert into portfolio_profile (
    id, role_pt, role_en, hero_line_pt, hero_line_en, bio_pt, bio_en,
    about_lead_pt, about_lead_en, base_pt, base_en, availability_pt, availability_en,
    languages_pt, languages_en, photo_caption_pt, photo_caption_en,
    photo_alt_pt, photo_alt_en, github_url, linkedin_url
) values (
    1,
    'Application Support & Development',
    'Application Support & Development',
    'Mantenho aplicações de pé num banco e construo as ferramentas internas que faltam. Back-end com Java é onde me sinto melhor.',
    'I keep applications running at a bank and build the internal tools that are missing. Back-end with Java is where I am most at home.',
    $bio$Estudante do 3.º ano de Gestão de Sistemas e Computação, em horário pós-laboral. A experiência prática veio do percurso académico, de dois estágios e de uma academia de desenvolvimento.

Hoje faço suporte e desenvolvimento aplicacional em contexto bancário — diagnosticar o que falhou, corrigir, e perceber porque aconteceu. O meu forte é back-end com Java, e procuro projetos que me obriguem a consolidar o que sei.

Este site é um desses projetos. Não é uma página estática: lê-se a si próprio — os projetos, as linguagens e o percurso vêm de APIs e da base de dados, não de texto que escrevi há seis meses.$bio$,
    $bioen$Third-year student of Systems Management and Computing, studying in the evenings. The hands-on experience came from coursework, two internships and a development academy.

Today I do application support and development in banking — diagnose what broke, fix it, and understand why it happened. Back-end with Java is my strength, and I look for projects that force me to consolidate what I know.

This site is one of those projects. It is not a static page: it reads itself — the projects, the languages and the track record come from APIs and the database, not from copy I wrote six months ago.$bioen$,
    'Estudante de Gestão de Sistemas e Computação. Back-end com Java, e suporte aplicacional em contexto bancário.',
    'Systems Management and Computing student. Back-end with Java, and application support in banking.',
    'Lisboa, Portugal', 'Lisbon, Portugal',
    'Aberto a conversas e propostas', 'Open to conversations and offers',
    'Português nativo · Inglês C1', 'Portuguese native · English C1',
    'david cardoso · lisboa', 'david cardoso · lisbon',
    'Retrato de David Cardoso', 'Portrait of David Cardoso',
    'https://github.com/DavidCardoso04',
    'https://www.linkedin.com/in/david-cardoso04'
);

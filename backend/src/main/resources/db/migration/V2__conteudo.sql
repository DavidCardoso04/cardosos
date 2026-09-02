-- Conteudo do CardosOS: o perfil, o percurso e a stack.
--
-- Separado do esquema de proposito. O V1 cria as tabelas e nao escreve nada la dentro;
-- este escreve e nao cria nada. Uma migracao nao faz as duas coisas.
--
-- Extraido a 2026-09-02 do estado real da base de dados, e nao das migracoes antigas:
-- as duas certificacoes, os campos technologies e a ordem da stack tinham sido escritos
-- pelo painel de administracao e nunca chegaram a estar em migracao nenhuma. Vinham em
-- migracoes antigas apenas cinco experiencias das sete.
--
-- ONDE FALTA INFORMACAO, O CAMPO FICA NULL. Nunca preencher por deducao: o chatbot
-- responde a partir daqui, e inventar aqui e mentir a quem pergunta.
--
-- Os projetos nao estao aqui. Vem do GitHub pela sincronizacao, e numa base vazia o
-- site nao tem projetos ate a primeira correr.


-- ---------------------------------------------------------------------------
-- Perfil: uma linha so, id fixo a 1
-- ---------------------------------------------------------------------------

insert into portfolio_profile (
    id, owner_name, role_pt, role_en,
    hero_line_pt, hero_line_en,
    bio_pt,
    bio_en,
    about_lead_pt,
    about_lead_en,
    base_pt, base_en, availability_pt, availability_en, languages_pt, languages_en,
    photo_caption_pt, photo_caption_en, photo_alt_pt, photo_alt_en, github_url, linkedin_url,
    site_name, site_url, meta_title_pt, meta_title_en, meta_description_pt, meta_description_en
) values (
    1, 'David Cardoso', 'Application Support & Development', 'Application Support & Development',
    'Mantenho aplicações de pé num banco e construo as ferramentas internas que faltam. Back-end com Java é onde me sinto melhor.', 'I keep applications running at a bank and build the internal tools that are missing. Back-end with Java is where I am most at home.',
    'Estudante do 3.º ano de Gestão de Sistemas e Computação, em horário pós-laboral. A experiência prática veio do percurso académico, de dois estágios e de uma academia de desenvolvimento.

Hoje faço suporte e desenvolvimento aplicacional em contexto bancário, diagnosticar o que falhou, corrigir, e perceber porque aconteceu. O meu forte é back-end com Java, e procuro projetos que me obriguem a consolidar o que sei.

Este site é um desses projetos. Não é uma página estática: lê-se a si próprio, os projetos, as linguagens e o percurso vêm de APIs e da base de dados, não de texto que escrevi há seis meses.',
    'Third-year student of Systems Management and Computing, studying in the evenings. The hands-on experience came from coursework, two internships and a development academy.

Today I do application support and development in banking, diagnose what broke, fix it, and understand why it happened. Back-end with Java is my strength, and I look for projects that force me to consolidate what I know.

This site is one of those projects. It is not a static page: it reads itself, the projects, the languages and the track record come from APIs and the database, not from copy I wrote six months ago.',
    'Estudante de Gestão de Sistemas e Computação. Back-end com Java, e suporte aplicacional em contexto bancário.',
    'Systems Management and Computing student. Back-end with Java, and application support in banking.',
    'Lisboa, Portugal', 'Lisbon, Portugal', 'Aberto a conversas e propostas', 'Open to conversations and offers', 'Português nativo · Inglês C1', 'Portuguese native · English C1',
    'david cardoso · lisboa', 'david cardoso · lisbon', 'Retrato de David Cardoso', 'Portrait of David Cardoso', 'https://github.com/DavidCardoso04', 'https://www.linkedin.com/in/david-cardoso04',
    'CardosOS', 'https://cardosos.dev', 'David Cardoso — Suporte e Desenvolvimento Aplicacional', 'David Cardoso — Application Support & Development', 'Portfólio que se lê a si próprio: os projetos, as linguagens e o percurso vêm do GitHub e da base de dados, não de texto escrito há seis meses.', 'A portfolio that reads itself: the projects, languages and track record come from GitHub and the database, not from text written six months ago.'
);


-- ---------------------------------------------------------------------------
-- Percurso: trabalho, estagios, formacao e certificacoes
-- ---------------------------------------------------------------------------

insert into portfolio_experience
    (id, kind, organization, organization_url, role, location, start_date, end_date,
     description_pt, description_en, technologies, credential_id, credential_url,
     expires_at, sort_order)
values
    (gen_random_uuid(), 'INTERNSHIP', 'Haitong Bank', 'https://www.haitongib.com/pt/', 'IT Development & Application Support', 'Lisboa, Portugal', '2025-10-01', NULL, 'Suporte aplicacional em contexto bancário, com triagem, investigação e resolução de 70-100 tickets mensais. Forte utilização de SQL Server / T-SQL para análise de incidentes, validação de dados, automatizações, stored procedures, views e table-valued functions. Responsável pela gestão de configuração de uma aplicação bancária, incluindo utilizadores, grupos, permissões e conformidade com políticas internas. Colaboração com equipas de Finanças, Risco e outras áreas de negócio no desenvolvimento de alertas por email para deteção de anomalias de dados. Desenvolvimento e melhoria de ferramentas e processos internos com C#, ASP.NET Core e Active Directory, incluindo documentação técnica e procedimentos de suporte.', NULL, 'SQL, .NET, Linux', NULL, NULL, NULL, 0),
    (gen_random_uuid(), 'CERTIFICATION', 'Udemy', 'https://www.udemy.com', 'The Complete Java Certification Course', NULL, '2023-11-09', NULL, NULL, NULL, 'Java', 'UC-d92b32a5-282f-429c-b0b2-d3a1455c605e', 'https://www.udemy.com/certificate/UC-d92b32a5-282f-429c-b0b2-d3a1455c605e/', NULL, 0),
    (gen_random_uuid(), 'CERTIFICATION', 'EF Standard English Test (EF SET) ', 'https://www.efset.org', 'EFSET English Certificate (C1 Advanced)', NULL, '2023-08-25', NULL, NULL, NULL, NULL, 'FxTsPv', 'https://cert.efset.org/FxTsPv', NULL, 0),
    (gen_random_uuid(), 'WORK', 'Infinite Digital', 'https://infinite-digital.eu', 'Junior Developer', 'Lisboa, Portugal', '2024-11-01', '2025-04-01', 'Participação em projetos formativos de desenvolvimento back-end, front-end e full-stack, com contacto prático com Java, JavaScript, Python e C. Integração em equipas com metodologias ágeis, incluindo planeamento de tarefas, acompanhamento de progresso e colaboração em ambiente técnico. Apoio na implementação de pequenas funcionalidades, testes e integração com bases de dados, reforçando bases de desenvolvimento de software.', NULL, 'Java, Python, C, MySQL, MongoDB', NULL, NULL, NULL, 1),
    (gen_random_uuid(), 'EDUCATION', 'Universidade Atlântica', 'https://uatlantica.pt', 'Licenciatura em Gestão de Sistemas e Computação', 'Lisboa, Oeiras', '2023-10-01', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 2),
    (gen_random_uuid(), 'INTERNSHIP', 'Infinite Digital', 'https://infinite-digital.eu', 'Junior Java Developer', 'Lisboa, Portugal', '2023-05-01', '2023-08-01', 'Estágio curricular. Desenvolvimento do back-end da aplicação Conversa-Amiga com Java 17 e Spring Boot 3, utilizando uma arquitetura baseada em microserviços. Criação de REST APIs para comunicação entre serviços, organização de dados e suporte às funcionalidades principais da aplicação. Configuração de componentes como API Gateway, Eureka e Zipkin para gestão de tráfego, descoberta de serviços e rastreabilidade de logs. Implementação de melhorias de pesquisa e estruturação de dados, contribuindo para respostas mais rápidas e melhor acesso à informação.', NULL, 'Java, Spring Boot, PostgreSQL', NULL, NULL, NULL, 3),
    (gen_random_uuid(), 'EDUCATION', 'Escola Profissional de Artes, Tecnologias e Desporto (EPAD)', 'https://www.epad.edu.pt', 'Técnico de Gestão e Programação de Sistemas Informáticos', 'Lisboa, Picoas', '2019-09-01', '2023-08-01', 'Durante três anos, concentrei-me na concepção e desenvolvimento de diversas aplicações, APIs, websites e apps móveis, trabalhando com uma variedade de linguagens de programação voltadas para o desenvolvimento de APIs, programas móveis e web. Estas experiências deram-me aptidões e proporcionaram-me um acesso expandido ao vasto mundo tecnológico, aprofundando ainda mais a minha dedicação a este campo.', NULL, NULL, NULL, NULL, NULL, 4);


-- ---------------------------------------------------------------------------
-- Stack: editorial, nao derivada do GitHub
--
-- O sort_order negativo poe os destacados primeiro dentro de cada categoria.
-- ---------------------------------------------------------------------------

insert into portfolio_tech_stack (id, name, category, sort_order, is_visible, is_featured)
values
    (gen_random_uuid(), 'SQL Server', 'DATABASE', -1, true, true),
    (gen_random_uuid(), 'PostgreSQL', 'DATABASE', 0, true, true),
    (gen_random_uuid(), 'Spring Boot', 'FRAMEWORK', -1, true, true),
    (gen_random_uuid(), 'ASP.NET Core', 'FRAMEWORK', 7, true, false),
    (gen_random_uuid(), 'Next.js', 'FRAMEWORK', 8, true, false),
    (gen_random_uuid(), 'Java', 'LANGUAGE', 0, true, true),
    (gen_random_uuid(), 'SQL / T-SQL', 'LANGUAGE', 0, true, true),
    (gen_random_uuid(), 'C#', 'LANGUAGE', 1, true, false),
    (gen_random_uuid(), 'JavaScript', 'LANGUAGE', 3, true, false),
    (gen_random_uuid(), 'Python', 'LANGUAGE', 4, true, false),
    (gen_random_uuid(), 'C', 'LANGUAGE', 5, true, false),
    (gen_random_uuid(), 'Docker', 'TOOL', 0, true, true),
    (gen_random_uuid(), 'Active Directory', 'TOOL', 12, true, false);

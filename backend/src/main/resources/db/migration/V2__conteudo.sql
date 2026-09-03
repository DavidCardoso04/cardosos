-- Conteudo do CardosOS: o perfil, o percurso e a stack.
--
-- Separado do esquema de proposito. O V1 cria as tabelas e nao escreve nada la dentro;
-- este escreve e nao cria nada. Uma migracao nao faz as duas coisas.
--
-- Extraido do estado real da base de dados, e nao das migracoes antigas: as duas
-- certificacoes, os campos technologies e a ordem da stack tinham sido escritos pelo
-- painel de administracao e nunca chegaram a estar em migracao nenhuma.
--
-- Texto reescrito a 2026-09-02 a partir das notas do David. As descricoes anteriores
-- estavam construidas a volta de substantivos, sem sujeito e sem um facto verificavel
-- ("Forte utilizacao de SQL Server", "Participacao em projetos formativos"), e o chatbot
-- respondia a partir delas. As descricoes em ingles nao existiam de todo: a versao /en
-- do site mostrava o percurso sem descricao nenhuma.
--
-- ONDE FALTA INFORMACAO, O CAMPO FICA NULL. Nunca preencher por deducao: o chatbot
-- responde a partir daqui, e inventar aqui e mentir a quem pergunta. E por isso que a
-- licenciatura e as duas certificacoes continuam sem descricao.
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
    site_name, site_url, meta_title_pt, meta_title_en, meta_description_pt, meta_description_en,
    motivations_pt, motivations_en, beyond_code_pt, beyond_code_en
) values (
    1, 'David Cardoso', 'Application Support & Development', 'Application Support & Development',
    'Mantenho aplicações de pé num banco e construo as ferramentas internas que faltam. Back-end em Java, e dados a sério por baixo.', 'I keep applications running at a bank and build the internal tools that are missing. Back end in Java, with real data underneath.',
    'Estudante do 3.º ano de Gestão de Sistemas e Computação, em horário pós-laboral. De dia trabalho num banco, em suporte e desenvolvimento aplicacional.

Cheguei aqui pelos jogos. Escolhi back-end porque é onde gosto de estar: dados, transações, segurança, e o que acontece entre um pedido e a resposta. O que me prende é o detalhe pequeno que ainda não deu problema. Gosto de o encontrar antes de dar, e de perceber porquê. Cada coisa por resolver é um enigma, e eu gosto de pensar.',
    'Third-year student of Systems Management and Computing, studying in the evenings. By day I work at a bank, in application support and development.

I got here through games. I chose back end because it is where I like to be: data, transactions, security, and what happens between a request and its answer. What holds my attention is the small detail that has not caused trouble yet. I like finding it before it does, and understanding why. Anything unsolved is a puzzle, and I like to think.',
    'Estudante de Gestão de Sistemas e Computação. De dia, suporte e desenvolvimento aplicacional num banco. O resto do tempo, empreendedor com mais ideias do que tempo.',
    'Systems Management and Computing student. By day, application support and development at a bank. The rest of the time, an entrepreneur with more ideas than time.',
    'Lisboa, Portugal', 'Lisbon, Portugal', 'Aberto a conversas e propostas', 'Open to conversations and offers', 'Português nativo · Inglês C1', 'Portuguese native · English C1',
    'david cardoso · lisboa', 'david cardoso · lisbon', 'Retrato de David Cardoso', 'Portrait of David Cardoso', 'https://github.com/DavidCardoso04', 'https://www.linkedin.com/in/david-cardoso04',
    'CardosOS', 'https://cardosos.dev', 'David Cardoso — Suporte e Desenvolvimento Aplicacional', 'David Cardoso — Application Support & Development', 'Portfólio de David Cardoso: suporte e desenvolvimento aplicacional num banco, back-end em Java. Os projetos e as horas de código vêm do GitHub e atualizam-se sozinhos.', 'David Cardoso''s portfolio: application support and development at a bank, back end in Java. The projects and coding hours come from GitHub and update on their own.',
    -- Uma motivacao por linha: o ProfileDto parte pelas quebras de linha.
    $pt$Quero construir sistemas com IA e aprofundar em infraestrutura.
Trabalhar com equipas de culturas diferentes é o que mais pretendo. E aprender alemão, russo e inglês a nível profissional é um passo que pretendo tomar.
Aprender, ouvir e experimentar coisas novas. É assim que quero continuar.
Ando no ginásio há cinco anos. Sendo que o mundo do trabalho funciona da mesma maneira: consistência, trabalho e paciência.$pt$,
    $en$I want to build systems with AI, and to go deeper into infrastructure.
Working with teams from different cultures is what I want most. And learning German, Russian and English at a professional level is a step I want to take.
Learning, listening and trying new things. That is how I want to keep going.
I have been going to the gym for five years. The working world runs the same way: consistency, effort and patience.$en$,
    'Ginásio, natureza sem telemóvel, cinema, séries, música electrónica', 'Gym, nature with the phone off, films, series, electronic music'
);


-- ---------------------------------------------------------------------------
-- Percurso: trabalho, estagios, formacao e certificacoes
-- ---------------------------------------------------------------------------

insert into portfolio_experience
    (id, kind, organization, organization_url, role, location, start_date, end_date,
     description_pt, description_en, technologies, credential_id, credential_url,
     expires_at, sort_order)
values
    (gen_random_uuid(), 'INTERNSHIP', 'Haitong Bank', 'https://www.haitongib.com/pt/', 'IT Development & Application Support', 'Lisboa, Portugal', '2025-10-01', NULL, 'Sou o único da minha equipa em Portugal a tratar de pedidos de código, e quase todos passam por SQL Server: pacotes SSIS, funções, ligações entre bases de dados, e importações e exportações que antes alguém fazia à mão. Boa parte alimenta processos diários, semanais e mensais cujo resultado sai para o Banco de Portugal, para reguladores ou para auditorias. Os alertas por email são gerados pelo próprio SQL e dizem o que foi tratado, o que ficou de fora e porquê, em vez de obrigarem alguém a ir ver. Construí também ferramentas em C# com ASP.NET Core para os colegas chegarem aos dados sem passarem por mim, e escrevo bastante XML: templates, formatação, geração. Do lado do suporte trato de 70 a 100 tickets por mês, entre problemas de dados, permissões e manutenção de servidores. O que aprendi à força foi decidir sozinho: sou o único do departamento na sucursal com tarefas sensíveis e contacto direto com as áreas de negócio.', 'I am the only person on my team in Portugal who handles code requests, and nearly all of them end up in SQL Server: SSIS packages, functions, links between databases, and imports and exports that somebody used to do by hand. Much of it feeds daily, weekly and monthly processes whose output goes to the Bank of Portugal, to regulators or to audits. The email alerts are generated by SQL itself and say what was processed, what was left out and why, instead of making someone go and look. I have also built internal tools in C# with ASP.NET Core so colleagues can reach the data without going through me, and I write a fair amount of XML: templates, formatting, generation. On the support side I handle 70 to 100 tickets a month, across data problems, permissions and server maintenance. What I learned the hard way was to decide on my own: I am the only one in my department at the Portugal branch with sensitive work and direct contact with the business areas.', 'SQL, .NET, Linux', NULL, NULL, NULL, 0),
    (gen_random_uuid(), 'CERTIFICATION', 'Udemy', 'https://www.udemy.com', 'The Complete Java Certification Course', NULL, '2023-11-09', NULL, NULL, NULL, 'Java', 'UC-d92b32a5-282f-429c-b0b2-d3a1455c605e', 'https://www.udemy.com/certificate/UC-d92b32a5-282f-429c-b0b2-d3a1455c605e/', NULL, 0),
    (gen_random_uuid(), 'CERTIFICATION', 'EF Standard English Test (EF SET) ', 'https://www.efset.org', 'EFSET English Certificate (C1 Advanced)', NULL, '2023-08-25', NULL, NULL, NULL, NULL, 'FxTsPv', 'https://cert.efset.org/FxTsPv', NULL, 0),
    (gen_random_uuid(), 'WORK', 'Infinite Digital', 'https://infinite-digital.eu', 'Junior Developer', 'Lisboa, Portugal', '2024-11-01', '2025-04-01', 'Programa de formação, com o tempo sobretudo livre para construir pequenas aplicações. Não houve um projeto principal, e passei a maior parte das horas a experimentar Java, JavaScript, Python e C.', 'A training programme, with most of the time left free to build small applications. There was no main project, and I spent most of the hours trying things out in Java, JavaScript, Python and C.', 'Java, Python, C, MySQL, MongoDB', NULL, NULL, NULL, 1),
    (gen_random_uuid(), 'EDUCATION', 'Universidade Atlântica', 'https://uatlantica.pt', 'Licenciatura em Gestão de Sistemas e Computação', 'Lisboa, Oeiras', '2023-10-01', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 2),
    (gen_random_uuid(), 'INTERNSHIP', 'Infinite Digital', 'https://infinite-digital.eu', 'Junior Java Developer', 'Lisboa, Portugal', '2023-05-01', '2023-08-01', 'Estágio curricular. Fiz o back-end do Conversa-Amiga de ponta a ponta, com colegas de outros países, em Java 17 e Spring Boot 3 sobre microserviços. A aplicação veio substituir folhas de Word e Excel onde se registava quem precisava de ajuda. O que havia funcionava, mas obrigava a procurar à mão. Configurei o API Gateway, o Eureka e o Zipkin, para uma chamada entre serviços poder ser seguida quando alguma coisa falhasse.', 'Curricular internship. I built the whole back end of Conversa-Amiga, working with colleagues from other countries, in Java 17 and Spring Boot 3 on microservices. The application replaced Word and Excel sheets used to track who needed help. What existed worked, but it meant searching by hand. I set up the API Gateway, Eureka and Zipkin so a call between services could be followed when something failed.', 'Java, Spring Boot, PostgreSQL', NULL, NULL, NULL, 3),
    (gen_random_uuid(), 'EDUCATION', 'Escola Profissional de Artes, Tecnologias e Desporto (EPAD)', 'https://www.epad.edu.pt', 'Técnico de Gestão e Programação de Sistemas Informáticos', 'Lisboa, Picoas', '2019-09-01', '2023-08-01', 'Curso técnico de três anos. Foi aqui que escrevi as primeiras aplicações a sério, em PHP, SQL e Java.', 'A three-year technical course. This is where I wrote my first real applications, in PHP, SQL and Java.', NULL, NULL, NULL, NULL, 4);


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

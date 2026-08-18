-- Percurso real de David Cardoso, fornecido por ele a 2026-08-16.
-- Substitui os dados ficticios que vieram do mockup de desenho (Sistemas Atlantico,
-- Norvia IT Services, Datalis), que nunca existiram.
--
-- Onde falta informacao, o campo fica NULL de proposito: o chatbot dira que nao tem
-- essa informacao em vez de a inventar. Nao preencher por deducao.
--   - Licenciatura sem descricao: por escrever pelo David.
--   - description_en NULL em todas: a traducao do percurso e trabalho da Semana 8.

INSERT INTO portfolio_experience
    (id, kind, organization, role, location, start_date, end_date, description_pt, sort_order)
VALUES
    (gen_random_uuid(), 'INTERNSHIP', 'Haitong Bank', 'IT Development & Application Support',
     'Lisboa, Portugal', '2025-10-01', NULL,
     'Suporte aplicacional em contexto bancário, com triagem, investigação e resolução de 70-100 tickets mensais. '
     'Forte utilização de SQL Server / T-SQL para análise de incidentes, validação de dados, automatizações, stored procedures, views e table-valued functions. '
     'Responsável pela gestão de configuração de uma aplicação bancária, incluindo utilizadores, grupos, permissões e conformidade com políticas internas. '
     'Colaboração com equipas de Finanças, Risco e outras áreas de negócio no desenvolvimento de alertas por email para deteção de anomalias de dados. '
     'Desenvolvimento e melhoria de ferramentas e processos internos com C#, ASP.NET Core e Active Directory, incluindo documentação técnica e procedimentos de suporte.', 0),

    (gen_random_uuid(), 'WORK', 'Infinite Digital', 'Junior Developer',
     'Lisboa, Portugal', '2024-11-01', '2025-04-01',
     'Participação em projetos formativos de desenvolvimento back-end, front-end e full-stack, com contacto prático com Java, JavaScript, Python e C. '
     'Integração em equipas com metodologias ágeis, incluindo planeamento de tarefas, acompanhamento de progresso e colaboração em ambiente técnico. '
     'Apoio na implementação de pequenas funcionalidades, testes e integração com bases de dados, reforçando bases de desenvolvimento de software.', 1),

    (gen_random_uuid(), 'EDUCATION', 'Universidade Atlântica',
     'Licenciatura em Gestão de Sistemas e Computação',
     'Lisboa, Oeiras', '2023-10-01', NULL, NULL, 2),

    (gen_random_uuid(), 'INTERNSHIP', 'Infinite Digital', 'Junior Java Developer',
     'Lisboa, Portugal', '2023-05-01', '2023-08-01',
     'Estágio curricular. Desenvolvimento do back-end da aplicação Conversa-Amiga com Java 17 e Spring Boot 3, utilizando uma arquitetura baseada em microserviços. '
     'Criação de REST APIs para comunicação entre serviços, organização de dados e suporte às funcionalidades principais da aplicação. '
     'Configuração de componentes como API Gateway, Eureka e Zipkin para gestão de tráfego, descoberta de serviços e rastreabilidade de logs. '
     'Implementação de melhorias de pesquisa e estruturação de dados, contribuindo para respostas mais rápidas e melhor acesso à informação.', 3),

    (gen_random_uuid(), 'EDUCATION',
     'Escola Profissional de Artes, Tecnologias e Desporto (EPAD)',
     'Técnico de Gestão e Programação de Sistemas Informáticos', 'Lisboa, Picoas',
     '2019-09-01', '2023-08-01',
     'Durante três anos, concentrei-me na concepção e desenvolvimento de diversas aplicações, APIs, websites e apps móveis, trabalhando com uma variedade de linguagens de programação voltadas para o desenvolvimento de APIs, programas móveis e web. '
     'Estas experiências deram-me aptidões e proporcionaram-me um acesso expandido ao vasto mundo tecnológico, aprofundando ainda mais a minha dedicação a este campo.', 4);

INSERT INTO portfolio_tech_stack (id, name, category, sort_order) VALUES
    (gen_random_uuid(), 'Java',             'LANGUAGE',  0),
    (gen_random_uuid(), 'C#',               'LANGUAGE',  1),
    (gen_random_uuid(), 'SQL / T-SQL',      'LANGUAGE',  2),
    (gen_random_uuid(), 'JavaScript',       'LANGUAGE',  3),
    (gen_random_uuid(), 'Python',           'LANGUAGE',  4),
    (gen_random_uuid(), 'C',                'LANGUAGE',  5),
    (gen_random_uuid(), 'Spring Boot',      'FRAMEWORK', 0),
    (gen_random_uuid(), 'ASP.NET Core',     'FRAMEWORK', 1),
    (gen_random_uuid(), 'Next.js',          'FRAMEWORK', 2),
    (gen_random_uuid(), 'SQL Server',       'DATABASE',  0),
    (gen_random_uuid(), 'PostgreSQL',       'DATABASE',  1),
    (gen_random_uuid(), 'Docker',           'TOOL',      0),
    (gen_random_uuid(), 'Active Directory', 'TOOL',      1);

-- O sort_order da V9 reiniciava em cada categoria (Java 0, Spring Boot 0, SQL Server 0...),
-- mas a consulta ordena globalmente. A interface agrupa por categoria e por isso ficava
-- certa por acaso; a resposta crua da API saia baralhada, e o painel de ordenacao do
-- RF-02 tropecaria nisto. Passa a ser unico em toda a tabela, na ordem de apresentacao.
UPDATE portfolio_tech_stack SET sort_order = CASE name
    WHEN 'Java'             THEN 0
    WHEN 'C#'               THEN 1
    WHEN 'SQL / T-SQL'      THEN 2
    WHEN 'JavaScript'       THEN 3
    WHEN 'Python'           THEN 4
    WHEN 'C'                THEN 5
    WHEN 'Spring Boot'      THEN 6
    WHEN 'ASP.NET Core'     THEN 7
    WHEN 'Next.js'          THEN 8
    WHEN 'SQL Server'       THEN 9
    WHEN 'PostgreSQL'       THEN 10
    WHEN 'Docker'           THEN 11
    WHEN 'Active Directory' THEN 12
    ELSE sort_order
END;

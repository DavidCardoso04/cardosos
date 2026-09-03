-- As motivacoes da pagina Sobre. Ambicoes, e nao um relatorio do que ando a estudar.
--
-- Numa migracao propria e nao no V2 porque as colunas so passam a existir no V3: no
-- momento em que o V2 corre, o motivations_pt ainda nao esta na tabela.
--
-- Uma por linha. O ProfileDto parte por \R, portanto a quebra de linha e que separa.
--
-- O beyond_code e uma linha da ficha, ao lado de base e disponibilidade. Cabem 160
-- caracteres, mas as vizinhas tem 20 ou 30: mais do que isso e a linha destoa.

update portfolio_profile set
    motivations_pt = $pt$Quero construir sistemas com IA e aprofundar em infraestrutura.
Trabalhar com equipas de culturas diferentes é o que mais pretendo. E aprender alemão, russo e inglês a nível profissional é um passo que pretendo tomar.
Aprender, ouvir e experimentar coisas novas. É assim que quero continuar.
Ando no ginásio há cinco anos. Sendo que o mundo do trabalho funciona da mesma maneira: consistência, trabalho e paciência.$pt$,

    motivations_en = $en$I want to build systems with AI, and to go deeper into infrastructure.
Working with teams from different cultures is what I want most. And learning German, Russian and English at a professional level is a step I want to take.
Learning, listening and trying new things. That is how I want to keep going.
I have been going to the gym for five years. The working world runs the same way: consistency, effort and patience.$en$,

    beyond_code_pt = 'Ginásio, natureza sem telemóvel, cinema, séries, música electrónica',
    beyond_code_en = 'Gym, nature with the phone off, films, series, electronic music',

    updated_at = now()
where id = 1;

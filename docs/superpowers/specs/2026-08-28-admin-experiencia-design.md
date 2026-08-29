# Painel de administração — Experiência e Certificações

Especificação escrita a **2026-08-28**. Terceiro e último de três, depois de `Projetos` e de
`Perfil + Stack`. Fecha o **RF-08**, marcado como parcial desde a Semana 5.

## Porquê

A tabela `portfolio_experience` tem os dados reais do David desde a migração `V9` e **não há
como lhe tocar sem escrever SQL**. Acrescentar um emprego novo, corrigir uma data ou uma
descrição obriga a escrever uma migração, reconstruir o container e publicar.

O §782 do Documento Técnico dizia que esta tabela é gerida no painel. Nunca foi.

Além disso, a página `/experiencia` mistura tudo numa lista só: dois empregos, dois estágios
e duas formações aparecem seguidos, distinguidos apenas por um selo pequeno. E não há sítio
nenhum para certificações — o `kind` já prevê `CERTIFICATION`, mas nada no site as trata
como coisa diferente.

## O que se constrói

### Um defeito que aparece assim que houver certificações

`Experience.isCurrent()` devolve `endDate == null`. Para um emprego, isso é verdade: sem
data de fim, ainda lá estás. **Para uma certificação, é falso** — uma certificação sem data
de validade não expira, não é uma coisa "a decorrer". Hoje uma certificação entraria no site
com o selo **AGORA** e com uma duração a contar desde a data de emissão.

Por isso:

- `isCurrent()` passa a excluir `CERTIFICATION`.
- A validade da certificação vive em **`expires_at`**, coluna nova, e não em `end_date`.
  Reutilizar o `end_date` misturava duas ideias diferentes — "quando saí" e "quando caduca" —
  na mesma coluna, e a matemática da duração passava a mentir.

### Base de dados — migração `V18`

```sql
alter table portfolio_experience
    add column organization_url text,
    add column technologies     varchar(300),
    add column credential_id    varchar(120),
    add column credential_url   text,
    add column expires_at       date;
```

`technologies` é uma lista separada por vírgulas, como o `topics` dos projetos — não vale
uma tabela nova para dois ou três nomes por entrada.

O `kind` passa de texto livre a enumerado no domínio (`ExperienceKind`), como já aconteceu
com o estado dos projetos e com a categoria da stack. Um `kind` inventado deixava de ter
tradução no site.

### API

| Verbo | Rota | Para quê |
|---|---|---|
| `GET` | `/api/v1/experience?locale=` | o site lê, com a descrição no idioma pedido |
| `GET` | `/api/v1/admin/experience` | o painel lê tudo, incluindo os dois idiomas |
| `POST` | `/api/v1/admin/experience` | cria |
| `PATCH` | `/api/v1/admin/experience/{id}` | edita; `null` não mexe |
| `DELETE` | `/api/v1/admin/experience/{id}` | apaga, com confirmação no painel |

**A descrição passa a respeitar o idioma.** Hoje o `ExperienceDto.from` devolve sempre
`descriptionPt`, mesmo em `/en` — o mesmo defeito que os projetos tinham antes do primeiro
projeto desta série. Regra igual: idioma pedido → português → nada.

Validações que respondem `400` em vez de deixarem passar dados impossíveis:

- data de fim anterior à de início;
- `credential_id`, `credential_url` e `expires_at` **só** em entradas `CERTIFICATION`;
- `kind` fora dos quatro valores.

### Site público

A página `/experiencia` passa a ter três blocos, por esta ordem:

1. **Percurso profissional** — `WORK` e `INTERNSHIP`. É o que o recrutador procura, e é o
   único que conta para o total.
2. **Formação** — `EDUCATION`.
3. **Certificações** — `CERTIFICATION`, quando existirem. Cada uma mostra emissor, data de
   emissão, validade quando houver, e um link de verificação quando houver.

**Um bloco sem entradas não se renderiza.** Um cabeçalho "Certificações" seguido de nada é
pior do que não haver cabeçalho nenhum — e hoje não há nenhuma certificação na base de dados.

Na capa, a secção de experiência continua a mostrar o percurso todo em lista única: é uma
amostra com link para a página, e três cabeçalhos numa amostra de seis entradas seria mais
estrutura do que conteúdo.

As tecnologias de cada entrada aparecem como chips por baixo da descrição, e o nome da
organização torna-se link quando houver `organization_url`.

### Painel

Separador **Experiência**, com a lista agrupada da mesma maneira. Cada entrada abre num
formulário: tipo, organização e link, cargo, local, datas, descrição PT e EN, tecnologias.
Com o tipo em `CERTIFICATION`, aparecem os três campos próprios — ID da credencial, URL de
verificação e validade — e desaparece o campo de data de fim, que ali não faz sentido.

Botão para criar, setas de ordem, e apagar com confirmação.

## Fora de âmbito

- **Carregar logótipos das organizações.** Exige armazenamento de ficheiros, que o site não
  tem, e o desenho do site não usa logótipos.
- **Validar o URL da credencial contra o emissor.** Não há API comum para isso; o link é
  responsabilidade de quem o escreve.
- **Importar do LinkedIn.** A API deles não dá o perfil próprio sem parceria aprovada.

## Verificação

**Testes automáticos:**

1. `ExperienceKindTest` (domínio) — uma certificação **não** é "atual" mesmo sem `end_date`;
   um emprego sem `end_date` é.
2. `ExperienceControllerTest` — `locale=en` devolve a descrição inglesa, com queda para
   português.
3. `AdminExperienceControllerTest` — criar, editar, apagar; sem token dá `401`, com papel
   errado dá `403` (com `@Import(SecurityConfig.class)`).
4. `AdminExperienceControllerTest` — data de fim antes da de início dá `400`; campos de
   certificação numa entrada `WORK` dão `400`.
5. `PortfolioApiImplTest` — o texto que alimenta o chatbot continua correto depois das
   colunas novas. **Este é o teste que protege o argumento do site:** se a base de
   conhecimento partir, o assistente passa a mentir a recrutadores.

**À mão, no sistema a correr:**

6. Criar uma certificação no painel e vê-la aparecer no bloco próprio, **sem** selo "Agora".
7. Confirmar que o total de experiência não mudou ao acrescentá-la.
8. Editar uma descrição em EN e ver `/en/experiencia` a mostrá-la.
9. Apagar a certificação de teste e confirmar que o bloco desaparece por inteiro.
10. Com o back-end parado, a página avisa em vez de dizer que não há percurso.

## Riscos

- **Apagar uma entrada é irreversível** e leva com ela as descrições nos dois idiomas. O
  painel confirma antes; a base de dados não tem lixeira.
- **O chatbot cita esta tabela.** Uma data errada aqui é uma data errada dita a um
  recrutador. Os testes da base de conhecimento correm sempre antes de dar isto por fechado.
- **A ordem tem duas fontes:** `sort_order` e `start_date`. A regra mantém-se a que já existe
  — ordena por data, e o `sort_order` só desempata dentro do mesmo período.

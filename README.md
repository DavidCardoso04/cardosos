# CardosOS

O meu portfólio, online em [cardosos.eu](https://cardosos.eu). Começou como projeto final da
licenciatura em Gestão de Sistemas e Computação, na Universidade Atlântica, e continuo a
trabalhar nele.

Os projetos que aparecem no site vêm daqui do GitHub, e as horas de programação vêm da
WakaTime. O resto (percurso, formação, certificações e tecnologias) escrevo-o num painel de
administração. Há também um assistente a quem se pode perguntar sobre o meu percurso, que
só responde com o que está no site.

## Tecnologias

- Back-end em Java 21 com Spring Boot 4.1, dividido em módulos com Spring Modulith
- PostgreSQL 17, com as migrações em Flyway
- Front-end em Next.js 16, React 19, TypeScript e Tailwind
- Um VPS na Contabo, com Docker Compose e o Caddy à frente para o HTTPS
- DeepSeek para o assistente

## Como funciona

As páginas leem sempre da base de dados, nunca diretamente do GitHub ou da WakaTime. A
sincronização com essas duas fontes corre à parte: de 2 em 2 horas, e logo a seguir a cada
push, através de um webhook. Se uma delas falhar, o site continua a mostrar o que já tinha
e avisa que os dados podem estar desatualizados.

O back-end é um só programa com sete módulos: `portfolio`, `integrations`, `chat`,
`contact`, `notification`, `auth` e `shared`. Há um teste que falha se um módulo mexer no
interior de outro.

Cada push para o `main` corre os testes, constrói as imagens e publica no servidor.

## Correr em local

É preciso o Docker Desktop a correr, Java 21 e Node 20.

No Windows basta abrir o `correr.bat`. Verifica o Docker, sobe a base de dados e o
back-end, espera que arranquem e abre o browser.

Também se pode fazer à mão:

```bash
docker compose up -d --build backend
npm run dev --prefix frontend
```

O site fica em `http://localhost:3000`, a API em `http://localhost:8080` e o painel em
`/admin`.

## Configuração

Copia o `.env.example` para `.env` e preenche-o. Cada variável tem um comentário a
explicar para que serve.

Só duas são obrigatórias: `JWT_SECRET` (podes gerar uma com `openssl rand -base64 32`) e
`DB_PASSWORD`. Sem as outras o site arranca na mesma, só com menos coisas: sem
`LLM_API_KEY` o assistente diz que está indisponível, sem `GITHUB_TOKEN` não aparecem
projetos, e sem `WAKATIME_TOKEN` a WakaTime aparece como fonte por ligar.

O `REVALIDATE_SECRET` tem de ter o mesmo valor no `.env` da raiz e no
`frontend/.env.local`.

## Problemas que já me apareceram

- O `backend/mvnw` tem de ter fim de linha LF. Com CRLF não arranca dentro da imagem
  Alpine. O `.gitattributes` já trata disso, mas vale a pena confirmar se mexeres no
  ficheiro.
- Se uma alteração não aparece no site em local, apaga `frontend/.next/dev/cache` e
  reinicia o servidor do Next.
- Se a WakaTime responder `422`, falta definir o fuso horário no perfil da conta.
- Se o `npm install` falhar com `EALLOWSCRIPTS`, é uma política do npm na máquina. Corre o
  `npm install` diretamente.

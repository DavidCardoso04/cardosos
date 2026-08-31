# Adotar este projeto

O que é preciso mudar para o site ser de outra pessoa. A lista é fechada: se seguires estes
quatro passos, não sobra o nome de ninguém em lado nenhum.

## 1. No painel, separador Perfil

Entra em `/admin` e muda estes campos. É onde vive a identidade toda desde 2026-08-31.

| Campo | O que é | Onde aparece |
|---|---|---|
| **Nome** | O nome da pessoa | Capa (em letras grandes), títulos, JSON-LD, imagem de partilha, assistente |
| **Nome do site** | Marca curta, ex. `CardosOS` | Nav e títulos das páginas. Vazio: usa-se o nome da pessoa |
| **Endereço do site** | `https://exemplo.com` | Canónicos, sitemap, robots, JSON-LD |
| **Título e descrição (meta)** | O que o Google mostra | `<title>` e `<meta description>` da capa, nas duas línguas |
| **Cargo, linha do hero, biografia** | O texto da capa e da página Sobre | Capa e `/sobre` |
| **Base, disponibilidade, línguas** | A ficha da página Sobre | `/sobre` |
| **Legenda e texto alternativo da foto** | | `/sobre` |
| **GitHub e LinkedIn** | Os endereços dos perfis | Chips da capa, rodapé, nav e JSON-LD |

Guardar publica de imediato: o site revalida no mesmo pedido.

## 2. Três ficheiros de imagem

Substituir, mantendo **exatamente** estes nomes:

| Ficheiro | O que é | Notas |
|---|---|---|
| `frontend/public/retrato.jpg` | A fotografia da página Sobre | Recorte 4:5. O código importa-a pelo nome |
| `frontend/public/logotipo.svg` | Opcional | Se não existir, o nav mostra o nome escrito, que é o comportamento normal |
| `frontend/src/app/icon.png` | O ícone do separador do browser | Convenção do Next: basta o ficheiro existir |

## 3. Conteúdo, nos outros separadores

- **Projetos** vêm do GitHub sozinhos. Basta pôr o teu `GITHUB_USERNAME` e o teu token no
  `.env` — ver o `.env.example`, que diz onde gerar cada chave.
- **Percurso** e **Stack** escrevem-se no painel. Apaga o que lá está e escreve o teu.
- **Mensagens** é a caixa de entrada do formulário de contacto; começa vazia.

## 4. Variáveis de ambiente

Copiar `.env.example` para `.env` e preencher. O ficheiro tem, para cada chave, o endereço
exato onde a gerar.

## O que **não** é configurável

Por decisão, e com razão registada:

- **O desenho.** Cores, tipografia e espaçamentos são fixos. O contraste está medido e a
  acessibilidade está em 100 — uma cor de destaque configurável parte as duas coisas sem
  ninguém dar por isso.
- **As línguas.** O site é português e inglês. Acrescentar uma terceira é trabalho de
  internacionalização, não de configuração.
- **As categorias da stack.** Cinco, fixas, porque o site tem tradução para cada uma.
- **Os nomes internos.** O pacote Java `com.cardosos` e o container `cardosos-backend` são
  nomes de código, não de produto. Mudá-los não muda nada do que se vê.

## Como se sabe que não sobrou nada

A prova está feita e repete-se assim: muda o nome e o nome do site no painel, e corre

```bash
grep -rn "o nome antigo" frontend/src backend/src/main
```

Tem de dar zero fora de comentários e testes. Foi assim que se verificou a 2026-08-31, com
a identidade trocada para outra pessoa: a capa, o nav, os quatro títulos de página, o
JSON-LD e o assistente mudaram todos — o assistente passou a responder *"Este portfólio é
de Ana Sofia Marques"* — e o nome antigo desapareceu do site.

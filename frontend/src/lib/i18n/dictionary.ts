// O tipo vive em routing.ts: e la que se decide o que e um locale valido para o URL.
export type { Locale } from "./routing";

export const DICTIONARY = {
  pt: {
    skip: "Saltar para o conteúdo",
    meta: {
      title: "David Cardoso — Suporte e Desenvolvimento Aplicacional",
      description:
        "Portfólio que se lê a si próprio: os projetos, as linguagens e o percurso vêm do GitHub e da base de dados, não de texto escrito há seis meses.",
    },
    // Estado degradado (P2 do Documento de Design): quando a fonte não responde, a
    // secção diz isso — não diz que não há nada, que seria mentira.
    states: {
      unavailable: "{source} indisponível · o site não conseguiu ler esta secção",
    },
    // RF-10: o site diz quando se atualizou sozinho, na linha do GitHub do cartão AGORA.
    // O texto é montado no cliente — o `summary` do back-end existe só em português.
    status: {
      live: "sincronizado",
      stale: "dados de",
      never: "por sincronizar",
    },
    nav: {
      about: "Sobre",
      projects: "Projetos",
      experience: "Experiência",
      colophon: "Este site",
      contact: "Contacto",
    },
    hero: {
      role: "Application Support & Development",
      line: "Mantenho aplicações de pé num banco e construo as ferramentas internas que faltam. Back-end com Java é onde me sinto melhor.",
      cta: "Ver projetos",
    },
    about: {
      label: "SOBRE",
      more: "Ver mais sobre mim",
      p1: "Estudante do 3.º ano de Gestão de Sistemas e Computação, em horário pós-laboral. A experiência prática veio do percurso académico, de dois estágios e de uma academia de desenvolvimento.",
      p2: "Hoje faço suporte e desenvolvimento aplicacional em contexto bancário — diagnosticar o que falhou, corrigir, e perceber porque aconteceu. O meu forte é back-end com Java, e procuro projetos que me obriguem a consolidar o que sei.",
      p3: "Este site é um desses projetos. Não é uma página estática: lê-se a si próprio — os projetos, as linguagens e o percurso vêm de APIs e da base de dados, não de texto que escrevi há seis meses.",
    },
    now: {
      title: "AGORA",
      rail: "fonte · github · wakatime",
      note: "o que aqui está vem das APIs — nunca de dados de exemplo",
      labels: { repos: "repositórios", coding: "esta semana" },
      reposMeta: "o site lê o GitHub sozinho, de 6 em 6 horas",
      notConnected: "por ligar",
      notConnectedHint: "integração agendada",
      noData: "ainda sem dados",
      neverSynced: "por sincronizar",
    },
    projects: {
      label: "PROJETOS",
      all: "Ver todos",
      rail: "fonte · github api",
      empty: "Sem projetos visíveis ainda.",
      filters: { all: "Todos", done: "Feitos", wip: "A explorar" },
      badges: { done: "Feito", wip: "A explorar" },
    },
    stack: {
      label: "STACK",
      rail: "conteúdo editorial",
      empty: "Stack indisponível de momento.",
      categories: {
        LANGUAGE: "Linguagens",
        FRAMEWORK: "Frameworks",
        DATABASE: "Bases de dados",
        TOOL: "Ferramentas",
        CLOUD: "Cloud",
      },
    },
    exp: {
      label: "EXPERIÊNCIA",
      rail: "fonte · calculado a partir das datas",
      nowTag: "Agora",
      empty: "Percurso indisponível de momento.",
      kinds: {
        WORK: "trabalho",
        INTERNSHIP: "estágio",
        EDUCATION: "formação",
        CERTIFICATION: "certificação",
      },
      note: "conteúdo editorial · gerido na base de dados",
    },
    cta: {
      label: "CONTACTO",
      title: "Queres falar comigo?",
      lead: "Escreve aqui — a mensagem chega-me sem saíres desta página.",
      button: "Falar comigo",
      secondary: "ou vê o meu perfil no LinkedIn",
      handle: "linkedin.com/in/david-cardoso04",
    },
    chat: {
      fab: "Perguntar sobre mim",
      placeholder: "Escreve a tua pergunta…",
      send: "Enviar",
      close: "Fechar",
      disclaimer: "Respostas geradas por IA. Podem estar erradas — confirma o que for importante.",
      states: {
        idle: "assistente ia · pronto",
        thinking: "a pensar…",
        error: "erro · assistente indisponível",
        limited: "limite atingido",
      },
      seed: "Olá. Pergunta-me sobre a stack do David, os projetos ou o percurso — respondo com base no conteúdo deste site.",
      unavailable: "O assistente está indisponível de momento. Tenta daqui a pouco, ou usa o formulário de contacto.",
      tooMany: "Demasiadas perguntas seguidas. Espera um pouco antes de continuar.",
      quotaSpent: "O assistente atingiu o limite diário de perguntas. Tenta amanhã, ou usa o formulário de contacto.",
    },
    pages: {
      backHome: "Voltar à capa",
      backProjects: "Voltar aos projetos",
      aboutLead: "Estudante de Gestão de Sistemas e Computação. Back-end com Java, e suporte aplicacional em contexto bancário.",
      expLead: "Percurso completo, com as durações calculadas a partir das datas de cada entrada.",
    },
    contact: {
      label: "CONTACTO",
      lead: "Escreve e respondo. As mensagens vão direitas ao meu email.",
      name: "Nome",
      email: "Email",
      subject: "Assunto",
      message: "Mensagem",
      send: "Enviar",
      sending: "A enviar…",
      ok: "Mensagem enviada. Obrigado — respondo assim que puder.",
      error: "Não foi possível enviar. Tenta outra vez, ou fala comigo pelo LinkedIn.",
      tooMany: "Já enviaste várias mensagens. Espera um pouco antes de tentar de novo.",
      // O site guarda as mensagens para o David poder responder e voltar a lê-las.
      // Se guarda, diz — é a mesma regra de não afirmar o que não é.
      stored: "A mensagem fica guardada para eu poder responder.",
    },
    footer: {
      sitemap: [
        { title: "Landing", links: [["Sobre", "/#sobre"], ["Projetos", "/#projetos"], ["Experiência", "/#experiencia"]] },
        {
          title: "Páginas",
          links: [["Sobre mim", "/sobre"], ["Todos os projetos", "/projetos"], ["Percurso", "/experiencia"], ["Contacto", "/contacto"]],
        },
        { title: "Fontes de dados", links: [["GitHub", "https://github.com/DavidCardoso04"]] },
      ] as ReadonlyArray<{ title: string; links: ReadonlyArray<readonly [string, string]> }>,
    },
  },
  en: {
    skip: "Skip to content",
    meta: {
      title: "David Cardoso — Application Support & Development",
      description:
        "A portfolio that reads itself: the projects, languages and track record come from GitHub and the database, not from text written six months ago.",
    },
    states: {
      unavailable: "{source} unavailable · the site could not read this section",
    },
    status: {
      live: "synced",
      stale: "data from",
      never: "not synced yet",
    },
    nav: {
      about: "About",
      projects: "Projects",
      experience: "Experience",
      colophon: "This site",
      contact: "Contact",
    },
    hero: {
      role: "Application Support & Development",
      line: "I keep applications running at a bank and build the internal tools that are missing. Back-end with Java is where I am most at home.",
      cta: "See projects",
    },
    about: {
      label: "ABOUT",
      more: "More about me",
      p1: "Third-year student of Systems Management and Computing, studying in the evenings. The hands-on experience came from coursework, two internships and a development academy.",
      p2: "Today I do application support and development in banking — diagnose what broke, fix it, and understand why it happened. Back-end with Java is my strength, and I look for projects that force me to consolidate what I know.",
      p3: "This site is one of those projects. It is not a static page: it reads itself — the projects, the languages and the track record come from APIs and the database, not from copy I wrote six months ago.",
    },
    now: {
      title: "NOW",
      rail: "source · github · wakatime",
      note: "everything here comes from the APIs — never from example data",
      labels: { repos: "repositories", coding: "this week" },
      reposMeta: "the site reads GitHub on its own, every 6 hours",
      notConnected: "not wired up",
      notConnectedHint: "integration scheduled",
      noData: "no data yet",
      neverSynced: "not synced yet",
    },
    projects: {
      label: "PROJECTS",
      all: "View all",
      rail: "source · github api",
      empty: "No visible projects yet.",
      filters: { all: "All", done: "Shipped", wip: "Exploring" },
      badges: { done: "Shipped", wip: "Exploring" },
    },
    stack: {
      label: "STACK",
      rail: "editorial content",
      empty: "Stack unavailable right now.",
      categories: {
        LANGUAGE: "Languages",
        FRAMEWORK: "Frameworks",
        DATABASE: "Databases",
        TOOL: "Tools",
        CLOUD: "Cloud",
      },
    },
    exp: {
      label: "EXPERIENCE",
      rail: "source · computed from dates",
      nowTag: "Now",
      empty: "Track record unavailable right now.",
      kinds: {
        WORK: "work",
        INTERNSHIP: "internship",
        EDUCATION: "education",
        CERTIFICATION: "certification",
      },
      note: "editorial content · managed in the database",
    },
    cta: {
      label: "CONTACT",
      title: "Want to talk?",
      lead: "Write here — the message reaches me without leaving this page.",
      button: "Talk to me",
      secondary: "or take a look at my LinkedIn profile",
      handle: "linkedin.com/in/david-cardoso04",
    },
    chat: {
      fab: "Ask about me",
      placeholder: "Type your question…",
      send: "Send",
      close: "Close",
      disclaimer: "AI-generated answers. They can be wrong — verify anything that matters.",
      states: {
        idle: "ai assistant · ready",
        thinking: "thinking…",
        error: "error · assistant unavailable",
        limited: "limit reached",
      },
      seed: "Hi. Ask me about David's stack, his projects or his track record — I answer from this site's content.",
      unavailable: "The assistant is unavailable right now. Try again shortly, or use the contact form.",
      tooMany: "Too many questions in a row. Please wait a moment before continuing.",
      quotaSpent: "The assistant has reached its daily question limit. Try tomorrow, or use the contact form.",
    },
    pages: {
      backHome: "Back to home",
      backProjects: "Back to projects",
      aboutLead: "Systems Management and Computing student. Back-end with Java, and application support in banking.",
      expLead: "Full track record, with durations computed from each entry's dates.",
    },
    contact: {
      label: "CONTACT",
      lead: "Write and I'll reply. Messages go straight to my inbox.",
      name: "Name",
      email: "Email",
      subject: "Subject",
      message: "Message",
      send: "Send",
      sending: "Sending…",
      ok: "Message sent. Thanks — I'll reply as soon as I can.",
      error: "Could not send. Try again, or reach me on LinkedIn.",
      tooMany: "You've sent several messages already. Please wait a bit before trying again.",
      stored: "Your message is stored so I can get back to you.",
    },
    footer: {
      sitemap: [
        { title: "Landing", links: [["About", "/#sobre"], ["Projects", "/#projetos"], ["Experience", "/#experiencia"]] },
        {
          title: "Pages",
          links: [["About me", "/sobre"], ["All projects", "/projetos"], ["Track record", "/experiencia"], ["Contact", "/contacto"]],
        },
        { title: "Data sources", links: [["GitHub", "https://github.com/DavidCardoso04"]] },
      ] as ReadonlyArray<{ title: string; links: ReadonlyArray<readonly [string, string]> }>,
    },
  },
} as const;

export type Dictionary = (typeof DICTIONARY)["pt"];

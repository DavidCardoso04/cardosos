export type Locale = "pt" | "en";

export const DICTIONARY = {
  pt: {
    skip: "Saltar para o conteúdo",
    nav: {
      about: "Sobre",
      projects: "Projetos",
      experience: "Experiência",
      colophon: "Este site",
      contact: "Contacto",
    },
    hero: {
      role: "Application Support & Development",
      line: "Mantenho aplicações de pé e construo as ferramentas pequenas que faltam por perto.",
      cta: "Ver projetos",
    },
    about: {
      label: "SOBRE",
      more: "Ver mais sobre mim",
      p1: "Trabalho em suporte e desenvolvimento de aplicações — o sítio onde o software encontra as pessoas que dependem dele. Diagnosticar o que falhou, corrigir, e evitar que volte a acontecer.",
      p2: "Construo ferramentas pequenas e específicas: APIs, monitorização, automações que poupam horas repetidas. Prefiro sistemas que se explicam a sistemas que impressionam.",
      p3: "Este site não é uma página estática. Lê-se a si próprio: projetos, horas e atividade vêm de APIs, não de texto que escrevi há seis meses.",
    },
    now: {
      title: "AGORA",
      rail: "fonte · spotify · wakatime · strava",
      updated: "⟳ há 4 min",
      note: "dados de exemplo · ligam-se às APIs reais numa fase posterior",
      rows: [
        { label: "a ouvir", source: "spotify", value: "Bicep — Glue", meta: "álbum Bicep · 3:42 / 6:28" },
        { label: "esta semana", source: "wakatime", value: "14h 22m", meta: "TypeScript 62% · Go 21% · SQL 11%" },
        { label: "última atividade", source: "strava", value: "Corrida 8,4 km", meta: "há 2 dias · 41:07 · 4:53 /km" },
      ],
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
      note: "conteúdo editorial · liga-se à base de dados quando o painel de administração existir",
    },
    cta: {
      label: "CONTACTO",
      title: "Tens um sistema que precisa de quem o mantenha?",
      button: "Falar comigo",
      handle: "linkedin.com/in/davidcardoso",
    },
    chat: {
      fab: "Perguntar sobre mim",
      placeholder: "Escreve a tua pergunta…",
      send: "Enviar",
      close: "Fechar",
      disclaimer: "Respostas geradas por IA. Podem estar erradas — confirma o que for importante.",
      states: { idle: "assistente ia · pronto", thinking: "a pensar…", error: "erro · fallback ativo" },
      seed: "Olá. Pergunta-me sobre a stack do David, os projetos ou o percurso — respondo com base no conteúdo deste site.",
      fallback: "O modelo ainda não está ligado. Enquanto isso: os projetos estão em /projetos. Para falar com o David, LinkedIn.",
    },
    pages: {
      backHome: "Voltar à capa",
      aboutLead: "Suporte e desenvolvimento de aplicações — diagnosticar, corrigir, e evitar que volte a acontecer.",
      expLead: "Percurso completo, com as durações calculadas a partir das datas de cada entrada.",
    },
    footer: {
      sitemap: [
        { title: "Landing", links: [["Sobre", "/#sobre"], ["Projetos", "/#projetos"], ["Experiência", "/#experiencia"]] },
        {
          title: "Páginas",
          links: [["Sobre mim", "/sobre"], ["Todos os projetos", "/projetos"], ["Percurso", "/experiencia"]],
        },
        { title: "Fontes de dados", links: [["GitHub", "https://github.com/DavidCardoso04"]] },
      ] as ReadonlyArray<{ title: string; links: ReadonlyArray<readonly [string, string]> }>,
    },
  },
  en: {
    skip: "Skip to content",
    nav: {
      about: "About",
      projects: "Projects",
      experience: "Experience",
      colophon: "This site",
      contact: "Contact",
    },
    hero: {
      role: "Application Support & Development",
      line: "I keep applications running and build the small tools missing around them.",
      cta: "See projects",
    },
    about: {
      label: "ABOUT",
      more: "More about me",
      p1: "I work in application support and development — where software meets the people who depend on it. Diagnose what broke, fix it, then stop it happening again.",
      p2: "I build small, specific tools: APIs, monitoring, automations that save repeated hours. I prefer systems that explain themselves to systems that impress.",
      p3: "This site is not a static page. It reads itself: projects, hours and activity come from APIs, not from copy I wrote six months ago.",
    },
    now: {
      title: "NOW",
      rail: "source · spotify · wakatime · strava",
      updated: "⟳ 4 min ago",
      note: "example data · wired to the real APIs at a later stage",
      rows: [
        { label: "now playing", source: "spotify", value: "Bicep — Glue", meta: "album Bicep · 3:42 / 6:28" },
        { label: "this week", source: "wakatime", value: "14h 22m", meta: "TypeScript 62% · Go 21% · SQL 11%" },
        { label: "last activity", source: "strava", value: "Run 8.4 km", meta: "2 days ago · 41:07 · 4:53 /km" },
      ],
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
      note: "editorial content · wired to the database once the admin panel exists",
    },
    cta: {
      label: "CONTACT",
      title: "Got a system that needs someone to keep it alive?",
      button: "Talk to me",
      handle: "linkedin.com/in/davidcardoso",
    },
    chat: {
      fab: "Ask about me",
      placeholder: "Type your question…",
      send: "Send",
      close: "Close",
      disclaimer: "AI-generated answers. They can be wrong — verify anything that matters.",
      states: { idle: "ai assistant · ready", thinking: "thinking…", error: "error · fallback active" },
      seed: "Hi. Ask me about David's stack, his projects or his track record — I answer from this site's content.",
      fallback: "The model is not wired up yet. Meanwhile: projects live at /projetos. To reach David, LinkedIn.",
    },
    pages: {
      backHome: "Back to home",
      aboutLead: "Application support and development — diagnose, fix, then stop it happening again.",
      expLead: "Full track record, with durations computed from each entry's dates.",
    },
    footer: {
      sitemap: [
        { title: "Landing", links: [["About", "/#sobre"], ["Projects", "/#projetos"], ["Experience", "/#experiencia"]] },
        {
          title: "Pages",
          links: [["About me", "/sobre"], ["All projects", "/projetos"], ["Track record", "/experiencia"]],
        },
        { title: "Data sources", links: [["GitHub", "https://github.com/DavidCardoso04"]] },
      ] as ReadonlyArray<{ title: string; links: ReadonlyArray<readonly [string, string]> }>,
    },
  },
} as const;

export type Dictionary = (typeof DICTIONARY)["pt"];

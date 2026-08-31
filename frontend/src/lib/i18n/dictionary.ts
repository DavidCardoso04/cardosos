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
      cta: "Ver projetos",
    },
    about: {
      label: "SOBRE",
      more: "Ver mais sobre mim",
      facts: {
        rail: "fonte · editorial + base de dados",
        base: "base",
        availability: "disponibilidade",
        languages: "línguas",
        now: "agora",
        education: "formação",
      },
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
    activity: {
      label: "atividade · 3 semanas",
      total: "{n} contribuições",
      note: "commits, revisões e issues no GitHub",
    },
    projects: {
      label: "PROJETOS",
      all: "Ver todos",
      rail: "fonte · github api",
      empty: "Sem projetos visíveis ainda.",
      filters: { all: "Todos", DONE: "Terminados", IN_PROGRESS: "Em progresso", STARTING: "Em início", PENDING: "Pendentes" },
      badges: { DONE: "Terminado", IN_PROGRESS: "Em progresso", STARTING: "Em início", PENDING: "Pendente" },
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
      blocks: {
        professional: "PERCURSO PROFISSIONAL",
        education: "FORMAÇÃO",
        certifications: "CERTIFICAÇÕES",
      },
      expires: "válida até",
      verify: "verificar",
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
      cta: "See projects",
    },
    about: {
      label: "ABOUT",
      more: "More about me",
      // Os valores de `now` e `education` vêm da base de dados e só existem em português,
      // como já acontece na secção de experiência. Traduzir cargos seria inventá-los.
      facts: {
        rail: "source · editorial + database",
        base: "based in",
        availability: "availability",
        languages: "languages",
        now: "now",
        education: "education",
      },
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
    activity: {
      label: "activity · 3 weeks",
      total: "{n} contributions",
      note: "commits, reviews and issues on GitHub",
    },
    projects: {
      label: "PROJECTS",
      all: "View all",
      rail: "source · github api",
      empty: "No visible projects yet.",
      filters: { all: "All", DONE: "Shipped", IN_PROGRESS: "In progress", STARTING: "Starting", PENDING: "Pending" },
      badges: { DONE: "Shipped", IN_PROGRESS: "In progress", STARTING: "Starting", PENDING: "Pending" },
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
      blocks: {
        professional: "PROFESSIONAL TRACK",
        education: "EDUCATION",
        certifications: "CERTIFICATIONS",
      },
      expires: "valid until",
      verify: "verify",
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

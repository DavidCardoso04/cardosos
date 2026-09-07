// O tipo vive em routing.ts: e la que se decide o que e um locale valido para o URL.
export type { Locale } from "./routing";

export const DICTIONARY = {
  pt: {
    skip: "Saltar para o conteúdo",
    meta: {
      // Queda para quando o perfil nao pode ser lido — no build sem back-end, por
      // exemplo. Generico de proposito: sem perfil o site nao sabe de quem e.
      title: "Portfólio",
      description:
        "Portfólio pessoal. Os projetos e as horas de código vêm do GitHub e da WakaTime, e atualizam-se sozinhos.",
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
    about: {
      label: "SOBRE",
      more: "Ver mais sobre mim",
      motivations: {
        label: "MOTIVAÇÕES",
        rail: "escrito por mim",
      },
      facts: {
        rail: "fonte · editorial + base de dados",
        base: "base",
        availability: "disponibilidade",
        languages: "línguas",
        beyond: "fora do código",
        now: "agora",
        education: "formação",
      },
    },
    now: {
      title: "AGORA",
      rail: "fonte · github · wakatime",
      labels: { repos: "repositórios", coding: "esta semana" },
      // Este intervalo tem de bater certo com o sync.max-age do back-end. Dizia 6
      // horas e o agendador passou a 2 a 2026-09-01 — o site andou a dizer aos
      // visitantes uma coisa que nao acontecia.
      reposMeta: "o site lê o GitHub sozinho, de 2 em 2 horas",
      notConnected: "por ligar",
      notConnectedHint: "integração agendada",
      noData: "ainda sem dados",
      neverSynced: "por sincronizar",
      loading: "a ler…",
    },
    activity: {
      label: "atividade · 45 dias",
      total: "{n} contribuições",
      year: "{n} no último ano",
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
      note: "escrito por mim",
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
      lead: "Escreve aqui. A mensagem chega-me sem saíres desta página.",
      button: "Falar comigo",
      secondary: "ou vê o meu perfil no LinkedIn",
    },
    chat: {
      fab: "Perguntar sobre mim",
      placeholder: "Escreve a tua pergunta…",
      send: "Enviar",
      close: "Fechar",
      disclaimer: "Respostas geradas por IA. Podem estar erradas, por isso confirma o que for importante.",
      states: {
        idle: "assistente ia · pronto",
        thinking: "a pensar…",
        error: "erro · assistente indisponível",
        limited: "limite atingido",
      },
      seed: "Olá. Pergunta-me sobre o percurso do David ou sobre os projetos. Respondo a partir do que está neste site.",
      unavailable: "O assistente está indisponível de momento. Tenta daqui a pouco, ou usa o formulário de contacto.",
      tooMany: "Demasiadas perguntas seguidas. Espera um pouco antes de continuar.",
      quotaSpent: "O assistente atingiu o limite diário de perguntas. Tenta amanhã, ou usa o formulário de contacto.",
    },
    pages: {
      backHome: "Voltar à capa",
      backProjects: "Voltar aos projetos",
      expLead: "Percurso completo, com as durações calculadas a partir das datas de cada entrada.",
      // Titulos das paginas interiores (<title>). Estavam em condicionais de idioma
      // dentro de cada page.tsx, e o do percurso ja divergia do nav.
      titles: { about: "Sobre", projects: "Projetos", experience: "Percurso", contact: "Contacto", colophon: "Este site" },
    },
    colophon: {
      label: "ESTE SITE",
      lead: "Os projetos e as horas de código não são escritos à mão nesta página. Vêm das contas reais, e o site diz-te quando os leu.",
      rail: "como o site se atualiza",
      steps: [
        {
          kicker: "origem",
          title: "GitHub e WakaTime",
          body: "Os repositórios e as horas da semana saem das APIs. Nada disto é inventado para a capa.",
        },
        {
          kicker: "sincronização",
          title: "De 2 em 2 horas, e a cada push",
          body: "O back-end lê as fontes e guarda na base de dados. Um push no GitHub dispara a mesma leitura na hora.",
        },
        {
          kicker: "páginas",
          title: "O Next volta a gerar o que mudou",
          body: "Depois de guardar, o site pede ao Next para esquecer a cache. Sem isto, vias dados velhos durante minutos.",
        },
        {
          kicker: "agora",
          title: "O cartão diz o estado",
          body: "Sincronizado, dados de há um bocado, ou fonte indisponível. Se a API não responder, o site diz isso — não diz que não há projetos.",
        },
      ],
      editorial: "O que escrevo eu (descrições, destaque, percurso) sobrevive à sincronização. O que vem do GitHub atualiza-se sozinho.",
      chat: "O assistente desta página responde a partir do que está na base de dados. Se não souber, diz que não sabe.",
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
      ok: "Mensagem enviada. Obrigado, respondo assim que puder.",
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
          links: [["Sobre mim", "/sobre"], ["Todos os projetos", "/projetos"], ["Percurso", "/experiencia"], ["Contacto", "/contacto"], ["Este site", "/este-site"]],
        },
        { title: "Fontes de dados", links: [["GitHub", "https://github.com/DavidCardoso04"]] },
      ] as ReadonlyArray<{ title: string; links: ReadonlyArray<readonly [string, string]> }>,
    },
  },
  en: {
    skip: "Skip to content",
    meta: {
      title: "Portfolio",
      description:
        "A personal portfolio. The projects and coding hours come from GitHub and WakaTime, and update on their own.",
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
    about: {
      label: "ABOUT",
      more: "More about me",
      motivations: {
        label: "MOTIVATIONS",
        rail: "written by me",
      },
      // Os valores de `now` e `education` vêm da base de dados e só existem em português,
      // como já acontece na secção de experiência. Traduzir cargos seria inventá-los.
      facts: {
        rail: "source · editorial + database",
        base: "based in",
        availability: "availability",
        languages: "languages",
        beyond: "beyond code",
        now: "now",
        education: "education",
      },
    },
    now: {
      title: "NOW",
      rail: "source · github · wakatime",
      labels: { repos: "repositories", coding: "this week" },
      reposMeta: "the site reads GitHub on its own, every 2 hours",
      notConnected: "not wired up",
      notConnectedHint: "integration scheduled",
      noData: "no data yet",
      neverSynced: "not synced yet",
      loading: "reading…",
    },
    activity: {
      label: "activity · 45 days",
      total: "{n} contributions",
      year: "{n} in the last year",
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
      note: "written by me",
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
      lead: "Write here. The message reaches me without leaving this page.",
      button: "Talk to me",
      secondary: "or take a look at my LinkedIn profile",
    },
    chat: {
      fab: "Ask about me",
      placeholder: "Type your question…",
      send: "Send",
      close: "Close",
      disclaimer: "AI-generated answers. They can be wrong, so verify anything that matters.",
      states: {
        idle: "ai assistant · ready",
        thinking: "thinking…",
        error: "error · assistant unavailable",
        limited: "limit reached",
      },
      seed: "Hi. Ask me about David's track record or his projects. I answer from what is on this site.",
      unavailable: "The assistant is unavailable right now. Try again shortly, or use the contact form.",
      tooMany: "Too many questions in a row. Please wait a moment before continuing.",
      quotaSpent: "The assistant has reached its daily question limit. Try tomorrow, or use the contact form.",
    },
    pages: {
      backHome: "Back to home",
      backProjects: "Back to projects",
      expLead: "Full track record, with durations computed from each entry's dates.",
      titles: { about: "About", projects: "Projects", experience: "Track record", contact: "Contact", colophon: "This site" },
    },
    colophon: {
      label: "THIS SITE",
      lead: "The projects and coding hours are not typed into this page. They come from the real accounts, and the site tells you when it last read them.",
      rail: "how the site updates itself",
      steps: [
        {
          kicker: "source",
          title: "GitHub and WakaTime",
          body: "Repositories and hours this week come from the APIs. None of this is invented for the homepage.",
        },
        {
          kicker: "sync",
          title: "Every 2 hours, and on every push",
          body: "The backend reads the sources and writes to the database. A push on GitHub triggers the same read immediately.",
        },
        {
          kicker: "pages",
          title: "Next rebuilds what changed",
          body: "After a save, the site asks Next to drop the cache. Without that, you would see stale data for minutes.",
        },
        {
          kicker: "now",
          title: "The card states the fact",
          body: "Synced, data from a while ago, or source unavailable. If the API is down, the site says so — it does not pretend there are no projects.",
        },
      ],
      editorial: "What I write (descriptions, featured flag, track record) survives a sync. What comes from GitHub updates on its own.",
      chat: "The assistant on this page answers from what is in the database. If it does not know, it says so.",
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
      ok: "Message sent. Thanks, I will reply as soon as I can.",
      error: "Could not send. Try again, or reach me on LinkedIn.",
      tooMany: "You've sent several messages already. Please wait a bit before trying again.",
      stored: "Your message is stored so I can get back to you.",
    },
    footer: {
      sitemap: [
        { title: "Landing", links: [["About", "/#sobre"], ["Projects", "/#projetos"], ["Experience", "/#experiencia"]] },
        {
          title: "Pages",
          links: [["About me", "/sobre"], ["All projects", "/projetos"], ["Track record", "/experiencia"], ["Contact", "/contacto"], ["This site", "/este-site"]],
        },
        { title: "Data sources", links: [["GitHub", "https://github.com/DavidCardoso04"]] },
      ] as ReadonlyArray<{ title: string; links: ReadonlyArray<readonly [string, string]> }>,
    },
  },
} as const;

export type Dictionary = (typeof DICTIONARY)["pt"];

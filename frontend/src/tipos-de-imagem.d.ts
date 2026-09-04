// Ensina o TypeScript a aceitar `import retrato from "...jpg"`, que o Portrait.tsx faz.
//
// Esta linha ja existe no next-env.d.ts, mas esse ficheiro esta no .gitignore e so nasce
// quando o Next corre. Em CI o `tsc --noEmit` corre antes do build, encontra a pasta
// limpa acabada de clonar, e falhava com "Cannot find module '../../../public/retrato.jpg'".
/// <reference types="next/image-types/global" />

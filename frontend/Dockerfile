FROM node:22-alpine AS build
WORKDIR /app
COPY package.json package-lock.json ./
RUN npm ci
COPY . .
# NEXT_PUBLIC_* fica gravado no bundle durante o build — nao e lido em runtime. Sem este
# ARG a imagem levava sempre o fallback http://localhost:3000 para o sitemap, o robots e
# o canonical, fosse qual fosse o .env do servidor.
ARG NEXT_PUBLIC_SITE_URL
ENV NEXT_PUBLIC_SITE_URL=${NEXT_PUBLIC_SITE_URL}
# O build corre sem back-end: as paginas pre-renderizadas ficam vazias e voltam a buscar
# dados sozinhas com o revalidate. E o mesmo que acontece em local e em CI.
RUN npm run build

FROM node:22-alpine AS runtime
WORKDIR /app
ENV NODE_ENV=production
ENV HOSTNAME=0.0.0.0
COPY --from=build --chown=node:node /app/.next/standalone ./
COPY --from=build --chown=node:node /app/.next/static ./.next/static
COPY --from=build --chown=node:node /app/public ./public
# A imagem do node ja traz este utilizador; correr como root aqui nao servia para nada.
USER node
EXPOSE 3000
# 127.0.0.1 e nao localhost: o servidor liga-se a 0.0.0.0 (so IPv4) e o localhost do
# container resolve primeiro para ::1, que da ligacao recusada.
HEALTHCHECK --interval=30s --timeout=5s --start-period=20s CMD wget -qO- http://127.0.0.1:3000/robots.txt || exit 1
CMD ["node", "server.js"]

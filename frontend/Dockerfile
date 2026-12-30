# Pas de compilation (HTML, CSS, JS) : une seule etape suffit
FROM node:22-alpine
# npm et yarn ne servent pas a l'execution : les retirer enleve aussi leurs failles (Trivy)
RUN rm -rf /usr/local/lib/node_modules /opt/yarn* \
    /usr/local/bin/npm /usr/local/bin/npx /usr/local/bin/corepack /usr/local/bin/yarn /usr/local/bin/yarnpkg
WORKDIR /app
COPY serveur.js index.html style.css app.js ./
# Utilisateur non-root "node" (numero 1000)
USER 1000
ENV HOST=0.0.0.0
EXPOSE 4200
CMD ["node", "serveur.js"]

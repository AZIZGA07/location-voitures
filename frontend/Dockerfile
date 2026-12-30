# Pas de compilation (HTML, CSS, JS) : une seule etape suffit
FROM node:22-alpine
WORKDIR /app
COPY serveur.js index.html style.css app.js ./
# Utilisateur non-root "node" (numero 1000)
USER 1000
ENV HOST=0.0.0.0
EXPOSE 4200
CMD ["node", "serveur.js"]

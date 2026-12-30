// Petit serveur qui donne les fichiers de ce dossier au navigateur
// Lancer : node serveur.js   puis ouvrir http://localhost:4200
const http = require('http');
const fs = require('fs');
const path = require('path');

const PORT = Number(process.env.PORT || 4200);
// "localhost" sur le PC ; dans Docker il faut 0.0.0.0
const HOST = process.env.HOST || 'localhost';
// Adresse de la gateway vue par le navigateur (vide = meme adresse que le frontend)
const GATEWAY_URL = process.env.GATEWAY_URL ?? 'http://localhost:8887';
const FICHIERS = {
    '/': ['index.html', 'text/html'],
    '/style.css': ['style.css', 'text/css'],
    '/app.js': ['app.js', 'text/javascript']
};

http.createServer((req, res) => {
    const url = req.url.split('?')[0];
    // Health check pour Docker et Kubernetes
    if (url === '/health') {
        res.writeHead(200, { 'Content-Type': 'text/plain' });
        return res.end('UP');
    }
    // Configuration lue par app.js, fabriquee a partir des variables d'environnement
    if (url === '/config.js') {
        res.writeHead(200, { 'Content-Type': 'text/javascript; charset=utf-8', 'Cache-Control': 'no-store' });
        return res.end('window.CONFIG = ' + JSON.stringify({ gatewayUrl: GATEWAY_URL }) + ';');
    }
    const fichier = FICHIERS[url];
    if (!fichier) {
        res.writeHead(404);
        return res.end();
    }
    res.writeHead(200, { 'Content-Type': fichier[1] + '; charset=utf-8', 'Cache-Control': 'no-store' });
    res.end(fs.readFileSync(path.join(__dirname, fichier[0])));
}).listen(PORT, HOST, () => console.log('Interface prete : http://localhost:' + PORT));

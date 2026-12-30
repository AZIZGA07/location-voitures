// Interface de demonstration : tous les appels passent par la gateway
const GATEWAY = window.CONFIG.gatewayUrl; // fourni par config.js (voir serveur.js)
const AUTH = '/auth-service/api/auth';
const VOITURES = '/vehicule-service/vehicules';
const CATEGORIES = '/vehicule-service/categories';
const RESERVATIONS = '/reservation-service/reservations';
const AGENT = '/agent-service/agent/chat';

const $ = id => document.getElementById(id);
let page = 'voitures';
let conversation = [];

// ---------- Session : le jeton JWT ----------
// sessionStorage : chaque onglet a son propre compte (USER dans l'un, ADMIN dans l'autre)
function session() {
    const jeton = sessionStorage.getItem('jeton');
    if (!jeton) return null;
    try {
        const base64 = jeton.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
        const octets = Uint8Array.from(atob(base64), c => c.charCodeAt(0));
        const contenu = JSON.parse(new TextDecoder().decode(octets));
        if (contenu.exp * 1000 < Date.now()) return null;
        return { jeton, nom: contenu.sub, admin: contenu.roles.includes('ADMIN') };
    } catch {
        return null;
    }
}

function deconnecter() {
    sessionStorage.removeItem('jeton');
    conversation = [];
    page = 'voitures';
    afficher();
}

// ---------- Appels HTTP ----------
class ErreurApi extends Error {
    constructor(status, message) {
        super(message);
        this.status = status;
    }
}

async function api(chemin, methode = 'GET', corps) {
    const connecte = session();
    const entetes = {};
    if (corps) entetes['Content-Type'] = 'application/json';
    if (connecte && !chemin.startsWith(AUTH)) entetes['Authorization'] = 'Bearer ' + connecte.jeton;

    let reponse;
    try {
        reponse = await fetch(GATEWAY + chemin, { method: methode, headers: entetes, body: corps && JSON.stringify(corps) });
    } catch {
        throw new ErreurApi(0, 'La gateway ne répond pas. Vérifiez que gateway-service est démarré.');
    }
    const texte = await reponse.text();
    let donnees = null;
    try { donnees = texte ? JSON.parse(texte) : null; } catch { /* reponse sans JSON */ }
    if (reponse.ok) return donnees;

    if (reponse.status === 401 && entetes['Authorization']) {
        deconnecter();
        throw new ErreurApi(401, 'Votre session a expiré. Reconnectez-vous.');
    }
    throw new ErreurApi(reponse.status, messageErreur(reponse.status, donnees));
}

function messageErreur(status, donnees) {
    // Message ecrit par nos services : {"error": "..."} ou {"champ": "...", ...}
    if (donnees && !donnees.status) return Object.values(donnees).join('. ');
    if (status === 403) return "Accès refusé : votre compte n'a pas ce droit.";
    if (status >= 500) return 'Le service est en panne. Réessayez dans quelques instants.';
    return 'La demande a échoué (code ' + status + ').';
}

// ---------- Petits outils d'affichage ----------
// Cree un element. Le texte passe par append() : jamais interprete comme du HTML
function el(balise, attributs = {}, ...enfants) {
    const element = document.createElement(balise);
    for (const [nom, valeur] of Object.entries(attributs)) {
        if (nom.startsWith('on')) element.addEventListener(nom.slice(2), valeur);
        else if (valeur !== false && valeur != null) element.setAttribute(nom, valeur === true ? '' : valeur);
    }
    element.append(...enfants.filter(e => e != null && e !== false));
    return element;
}

let minuterie;
function notifier(message, echec = false) {
    const zone = $('notification');
    zone.textContent = message;
    zone.classList.toggle('echec', echec);
    zone.hidden = false;
    clearTimeout(minuterie);
    minuterie = setTimeout(() => zone.hidden = true, 5000);
}

function plaque(immatriculation) {
    if (!immatriculation) return el('span', { class: 'plaque inconnue' }, 'Plaque inconnue');
    const parties = immatriculation.match(/^(\d+)\s*(?:TU|TN|TUN)\s*(\d+)$/i);
    if (!parties) return el('span', { class: 'plaque' }, immatriculation);
    return el('span', { class: 'plaque', dir: 'ltr', role: 'img', 'aria-label': immatriculation },
        el('span', {}, parties[1]), el('span', { lang: 'ar' }, 'تونس'), el('span', {}, parties[2]));
}

const prix = nombre => new Intl.NumberFormat('fr-FR', { maximumFractionDigits: 3 }).format(nombre) + ' DT';
const date = iso => iso.split('-').reverse().join('/');
const dateCourte = iso => new Date(iso + 'T00:00').toLocaleDateString('fr-FR', { day: 'numeric', month: 'short' });
const texteJours = n => n + (n > 1 ? ' jours' : ' jour');
const enIso = d => [d.getFullYear(), String(d.getMonth() + 1).padStart(2, '0'), String(d.getDate()).padStart(2, '0')].join('-');
const dansJours = n => { const d = new Date(); d.setDate(d.getDate() + n); return enIso(d); };
const nombreJours = (debut, fin) => Math.round((Date.parse(fin) - Date.parse(debut)) / 86400000);

// ---------- Dessins des voitures ----------
// Une forme et une couleur de fond par categorie
const FORMES = {
    citadine: {
        fond: 'jaune', peintures: ['#e23d2e', '#2f5bff', '#ffffff'], roues: [[74, 90], [228, 90]], rayon: 21,
        caisse: 'M20 92V68Q20 57 31 53L50 47Q64 20 94 18H150Q172 18 189 34L207 51L250 58Q274 62 276 80V92Q276 96 272 96H24Q20 96 20 92Z',
        vitres: 'M64 48Q74 28 95 27H124V49H66ZM133 27H150Q166 27 179 40L188 50H133Z', phares: [[258, 64, 14, 7], [20, 60, 7, 13]]
    },
    suv: {
        fond: 'vert', peintures: ['#0f6b4c', '#e8742a', '#ffffff'], roues: [[76, 88], [236, 88]], rayon: 25,
        caisse: 'M18 90V50Q18 41 28 38L43 15Q47 9 57 9H176Q188 9 197 18L222 43L268 49Q288 53 288 72V90Q288 95 283 95H23Q18 95 18 90Z',
        vitres: 'M49 40L60 19H102V41H50ZM111 19H156V41H111ZM165 19H175Q183 19 189 25L205 41H165Z', phares: [[270, 55, 15, 8], [18, 47, 7, 16]]
    },
    luxe: {
        fond: 'nuit', peintures: ['#cfd8ec', '#b3283a', '#ffffff'], roues: [[72, 88], [242, 88]], rayon: 22,
        caisse: 'M10 88L12 64Q14 55 28 53L70 49L104 25Q112 19 126 19H168Q184 19 197 29L224 49L278 57Q300 61 302 78V88Q302 93 297 93H15Q10 93 10 88Z',
        vitres: 'M86 49L112 30Q117 27 126 27H146V49ZM154 27H168Q180 27 191 35L209 49H154Z', phares: [[282, 62, 16, 5], [12, 59, 12, 5]]
    }
};
const forme = categorie => FORMES[(categorie || '').toLowerCase()] ?? { ...FORMES.luxe, fond: 'gris', peintures: ['#2f5bff', '#e23d2e', '#12204a'] };

// Le SVG est construit avec nos propres constantes, jamais avec du texte saisi
function dessin(categorie, id = 0) {
    const f = forme(categorie);
    const roue = ([x, y]) => `<circle cx="${x}" cy="${y}" r="${f.rayon + 5}" fill="#0b1329"/><g class="roue"><circle cx="${x}" cy="${y}" r="${f.rayon}" fill="#1c2540"/>
        <circle cx="${x}" cy="${y}" r="${f.rayon * .58}" fill="#d5dcec"/><path d="M${x - f.rayon * .5} ${y}H${x + f.rayon * .5}M${x} ${y - f.rayon * .5}V${y + f.rayon * .5}" stroke="#1c2540" stroke-width="3"/></g>`;
    const [phare, feu] = f.phares.map(([x, y, l, h]) => `x="${x}" y="${y}" width="${l}" height="${h}" rx="3"`);
    const boite = document.createElement('div');
    boite.innerHTML = `<svg class="dessin" viewBox="0 0 312 119" aria-hidden="true">
        <path d="${f.caisse}" fill="${f.peintures[id % f.peintures.length]}"/><path d="${f.vitres}" fill="#0b1329" opacity=".82"/>
        <path d="M100 74H208" stroke="#0b1329" stroke-width="2" opacity=".25"/><rect ${phare} fill="#fff3b8"/><rect ${feu} fill="#ff6a55"/>${f.roues.map(roue).join('')}</svg>`;
    return boite.firstChild;
}

function entete(titre, description, bouton) {
    return el('div', { class: 'entete' }, el('div', {}, el('h1', {}, titre), el('p', {}, description)), bouton);
}

function panne(titre, explication, reessayer) {
    return el('div', { class: 'panne', role: 'alert' }, el('strong', {}, titre), explication,
        reessayer && el('div', {}, el('button', { onclick: afficher }, 'Réessayer')));
}

// ---------- Navigation ----------
const PAGES = { voitures: ['Voitures', pageVoitures], reservations: ['Réservations', pageReservations], assistant: ['Assistant', pageAssistant] };

let affichage = 0;
async function afficher() {
    const numero = ++affichage;
    const connecte = session();
    $('navigation').replaceChildren(...Object.entries(PAGES).map(([cle, [titre]]) =>
        el('button', { 'aria-current': cle === page && 'page', onclick: () => { page = cle; afficher(); } }, titre)));
    $('compte').replaceChildren(...(connecte
        ? [el('span', { class: 'identite' }, connecte.nom, el('span', { class: 'role' }, connecte.admin ? 'Admin' : 'Client')), el('button', { onclick: deconnecter }, 'Se déconnecter')]
        : [el('button', { class: 'principal', onclick: () => ouvrirCompte(false) }, 'Se connecter')]));

    const elements = page !== 'voitures' && !connecte
        ? [entete(PAGES[page][0], ''), el('div', { class: 'vide' }, 'Cette page est réservée aux clients connectés.',
            el('div', {}, el('button', { class: 'principal', onclick: () => ouvrirCompte(false) }, 'Se connecter')))]
        : await PAGES[page][1](connecte);
    // Une page plus recente a ete demandee pendant le chargement : ne pas l'ecraser
    if (numero === affichage) {
        $('contenu').replaceChildren(...elements.filter(Boolean));
        const messages = document.querySelector('.messages');
        if (messages) messages.scrollTop = messages.scrollHeight;
    }
}

// ---------- Voitures ----------
const filtre = { categorie: null, disponibles: false };
let accueilVu = false;

function accueil() {
    const bloc = el('section', { class: 'accueil' + (accueilVu ? '' : ' arrivee') },
        el('h1', {}, 'Choisissez vos dates, prenez la route.'), dessin('citadine', 0));
    accueilVu = true;
    return bloc;
}

async function pageVoitures(connecte) {
    const admin = connecte?.admin;
    const haut = admin
        ? entete('Parc de voitures', 'Ajoutez, modifiez ou supprimez une voiture.', el('button', { class: 'principal', onclick: () => ouvrirVoiture() }, 'Ajouter une voiture'))
        : accueil();
    let voitures;
    try {
        voitures = await api(VOITURES);
    } catch (e) {
        return [haut, panne('Le catalogue est indisponible', e.status >= 500 ? 'vehicule-service ne répond pas. Vos réservations restent consultables.' : e.message, true)];
    }
    if (!voitures.length) return [haut, el('div', { class: 'vide' }, 'Le catalogue est vide.')];

    const grille = el('ul', { class: 'grille' });
    const categories = [...new Set(voitures.map(v => v.categorieNom))];
    if (!categories.includes(filtre.categorie)) filtre.categorie = null;
    const boutons = [null, ...categories].map(c => el('button', { onclick: () => { filtre.categorie = c; filtrer(); } }, c ?? 'Toutes'));
    const filtrer = () => {
        boutons.forEach((b, i) => b.setAttribute('aria-pressed', filtre.categorie === [null, ...categories][i]));
        const visibles = voitures.filter(v => (!filtre.categorie || v.categorieNom === filtre.categorie) && (!filtre.disponibles || v.disponible));
        grille.replaceChildren(...(visibles.length ? visibles.map(v => carteVoiture(v, connecte)) : [el('li', { class: 'vide' }, 'Aucune voiture disponible dans cette catégorie.')]));
    };
    const disponibles = el('input', { type: 'checkbox', checked: filtre.disponibles, onchange: e => { filtre.disponibles = e.target.checked; filtrer(); } });
    filtrer();
    return [haut, el('div', { class: 'filtres' }, el('div', { class: 'choix', role: 'group', 'aria-label': 'Catégorie' }, ...boutons),
        el('label', { class: 'case' }, disponibles, 'Disponibles seulement')), grille];
}

function carteVoiture(v, connecte) {
    const actions = connecte?.admin
        ? [el('button', { onclick: () => ouvrirVoiture(v) }, 'Modifier'), el('button', { class: 'danger', onclick: () => supprimerVoiture(v) }, 'Supprimer')]
        : [el('button', { class: 'principal', disabled: !v.disponible, onclick: () => connecte ? ouvrirDates(v) : ouvrirCompte(false) }, v.disponible ? 'Réserver' : 'Non disponible')];
    return el('li', { class: 'carte' + (v.disponible ? '' : ' absente') },
        el('div', { class: 'scene ' + forme(v.categorieNom).fond }, el('span', { class: 'categorie' }, v.categorieNom), dessin(v.categorieNom, v.id)),
        el('div', { class: 'fiche' },
            el('div', { class: 'titre' }, el('h2', {}, v.marque + ' ' + v.modele), plaque(v.immatriculation)),
            connecte?.admin && el('p', { class: v.disponible ? 'disponible' : 'indisponible' }, v.disponible ? 'Disponible' : 'Non disponible'),
            el('div', { class: 'bas' }, el('div', { class: 'prix' }, prix(v.prixParJour), el('small', {}, 'par jour')), el('div', { class: 'actions' }, ...actions))));
}

// Fenetre de dates : pour reserver ou pour changer une reservation
function ouvrirDates(voiture, reservation) {
    const formulaire = $('formulaire-dates');
    const { debut, fin } = formulaire;
    const erreur = formulaire.querySelector('.erreur');
    const connue = voiture?.prixParJour != null;
    debut.min = dansJours(0);
    fin.min = dansJours(1);
    debut.value = reservation?.dateDebut ?? dansJours(1);
    fin.value = reservation?.dateFin ?? dansJours(3);
    erreur.textContent = '';
    $('titre-dates').textContent = connue ? voiture.marque + ' ' + voiture.modele : 'Changer les dates';
    $('scene-dates').className = 'scene ' + forme(voiture?.categorieNom).fond;
    $('scene-dates').replaceChildren(dessin(voiture?.categorieNom, voiture?.id));
    $('valider-dates').textContent = reservation ? 'Enregistrer les dates' : 'Confirmer la réservation';
    formulaire.oninput = () => {
        const jours = nombreJours(debut.value, fin.value);
        $('total-dates').replaceChildren(...(jours > 0 && connue ? [el('span', {}, texteJours(jours)), el('strong', {}, prix(jours * voiture.prixParJour))] : []));
    };
    formulaire.oninput();
    formulaire.onsubmit = async evenement => {
        evenement.preventDefault();
        erreur.textContent = '';
        const corps = { vehiculeId: reservation?.vehiculeId ?? voiture.id, dateDebut: debut.value, dateFin: fin.value };
        try {
            const r = reservation ? await api(RESERVATIONS + '/' + reservation.id, 'PUT', corps) : await api(RESERVATIONS, 'POST', corps);
            $('dialogue-dates').close();
            notifier((reservation ? 'Dates enregistrées' : 'Voiture réservée') + ', total ' + prix(r.prixTotal));
            page = 'reservations';
            afficher();
        } catch (e) {
            erreur.textContent = e.message;
        }
    };
    $('dialogue-dates').showModal();
}

async function ouvrirVoiture(voiture) {
    const formulaire = $('formulaire-voiture');
    let categories;
    try {
        categories = await api(CATEGORIES);
    } catch (e) {
        return notifier(e.message, true);
    }
    formulaire.reset();
    formulaire.querySelector('.erreur').textContent = '';
    formulaire.categorieId.replaceChildren(...categories.map(c => el('option', { value: c.id }, c.nom)));
    formulaire.disponible.checked = voiture?.disponible ?? true;
    if (voiture) for (const champ of ['marque', 'modele', 'immatriculation', 'categorieId', 'prixParJour']) formulaire[champ].value = voiture[champ];
    $('titre-voiture').textContent = voiture ? 'Modifier ' + voiture.marque + ' ' + voiture.modele : 'Ajouter une voiture';
    formulaire.onsubmit = async evenement => {
        evenement.preventDefault();
        const corps = {
            marque: formulaire.marque.value, modele: formulaire.modele.value, immatriculation: formulaire.immatriculation.value,
            categorieId: Number(formulaire.categorieId.value), prixParJour: Number(formulaire.prixParJour.value), disponible: formulaire.disponible.checked
        };
        try {
            await (voiture ? api(VOITURES + '/' + voiture.id, 'PUT', corps) : api(VOITURES, 'POST', corps));
            $('dialogue-voiture').close();
            notifier(voiture ? 'Voiture modifiée' : 'Voiture ajoutée');
            afficher();
        } catch (e) {
            formulaire.querySelector('.erreur').textContent = e.message;
        }
    };
    $('dialogue-voiture').showModal();
}

async function supprimerVoiture(v) {
    if (!confirm('Supprimer ' + v.marque + ' ' + v.modele + ' du catalogue ?')) return;
    try {
        await api(VOITURES + '/' + v.id, 'DELETE');
        notifier('Voiture supprimée');
    } catch (e) {
        notifier(e.message, true);
    }
    afficher();
}

// ---------- Reservations ----------
async function pageReservations(connecte) {
    const haut = entete(connecte.admin ? 'Toutes les réservations' : 'Mes réservations', connecte.admin ? 'Les réservations de tous les clients.' : 'Changez vos dates ou annulez à tout moment.');
    let reservations, categories = {};
    try {
        // Le catalogue sert seulement a choisir le dessin : s'il est en panne, on continue sans lui
        const [liste, voitures] = await Promise.all([api(RESERVATIONS), api(VOITURES).catch(() => [])]);
        reservations = liste;
        for (const v of voitures) categories[v.id] = v.categorieNom;
    } catch (e) {
        return [haut, panne('Les réservations sont indisponibles', e.status >= 500 ? 'reservation-service ne répond pas.' : e.message, true)];
    }
    if (!reservations.length) return [haut, el('div', { class: 'vide' }, 'Aucune réservation pour le moment.',
        el('div', {}, el('button', { class: 'principal', onclick: () => { page = 'voitures'; afficher(); } }, 'Voir les voitures')))];
    // Le fallback Resilience4j renvoie une voiture sans prix
    const degrade = reservations.some(r => r.vehicule && r.vehicule.prixParJour == null);
    return [haut,
        degrade && panne('Mode dégradé', 'vehicule-service ne répond pas. Vos réservations restent consultables, sans le détail des voitures.', true),
        el('ul', { class: 'tickets' }, ...reservations.map(r => ticket(r, connecte, categories[r.vehiculeId])))];
}

function ticket(r, connecte, categorie) {
    const connue = r.vehicule && r.vehicule.prixParJour != null;
    const nom = connue ? r.vehicule.marque + ' ' + r.vehicule.modele : r.vehicule ? r.vehicule.marque : 'Voiture retirée du catalogue';
    return el('li', { class: 'ticket' + (connue ? '' : ' inconnu') },
        el('div', { class: 'scene ' + (connue ? forme(categorie).fond : 'gris') }, dessin(categorie, r.vehiculeId)),
        el('div', { class: 'voyage' },
            el('div', { class: 'titre' }, el('h2', {}, nom), connue && plaque(r.vehicule.immatriculation)),
            el('div', { class: 'trajet' },
                el('time', { datetime: r.dateDebut }, dateCourte(r.dateDebut)),
                el('span', { class: 'duree' }, texteJours(nombreJours(r.dateDebut, r.dateFin))),
                el('time', { datetime: r.dateFin }, dateCourte(r.dateFin))),
            connecte.admin && el('p', { class: 'detail' }, 'Client : ' + r.client)),
        el('div', { class: 'talon' },
            el('div', { class: 'prix' }, prix(r.prixTotal), el('small', {}, 'au total')),
            el('div', { class: 'actions' },
                el('button', { onclick: () => ouvrirDates(r.vehicule && { ...r.vehicule, categorieNom: categorie }, r) }, 'Changer les dates'),
                el('button', { class: 'danger', onclick: () => annuler(r) }, 'Annuler'))));
}

async function annuler(r) {
    if (!confirm('Annuler la réservation du ' + date(r.dateDebut) + ' au ' + date(r.dateFin) + ' ?')) return;
    try {
        await api(RESERVATIONS + '/' + r.id, 'DELETE');
        notifier('Réservation annulée');
    } catch (e) {
        notifier(e.message, true);
    }
    afficher();
}

// ---------- Assistant ----------
const EXEMPLES = ['Quelles voitures avez-vous ?', 'Combien coûte la Clio pour 4 jours ?', 'Quelles sont mes réservations ?'];
let attente = false;

async function pageAssistant() {
    const champ = el('input', { 'aria-label': 'Votre message', placeholder: 'Écrivez votre question', autocomplete: 'off', required: true });
    const bulles = conversation.map(m => el('div', { class: 'message ' + m.type }, m.texte));
    if (!bulles.length) bulles.push(el('p', { class: 'detail' }, 'Posez une question sur les voitures, les prix ou vos réservations.'));
    if (attente) bulles.push(el('div', { class: 'message reflexion', role: 'status', 'aria-label': "L'assistant cherche la réponse" }, el('i'), el('i'), el('i')));
    return [entete('Assistant', 'Il consulte le catalogue et vos réservations en direct.'),
        el('section', { class: 'chat' },
            el('div', { class: 'messages', role: 'log', 'aria-live': 'polite' }, ...bulles),
            !attente && el('div', { class: 'exemples' }, ...EXEMPLES.map(q => el('button', { onclick: () => demander(q) }, q))),
            el('form', { class: 'saisie', onsubmit: e => { e.preventDefault(); demander(champ.value); } },
                champ, el('button', { class: 'principal', disabled: attente }, 'Envoyer')))];
}

async function demander(question) {
    question = question.trim();
    if (!question || attente) return;
    const discussion = conversation;
    const jeton = session()?.jeton;
    discussion.push({ type: 'moi', texte: question });
    attente = true;
    await afficher();
    let reponse;
    try {
        const r = await api(AGENT, 'POST', { message: question });
        reponse = { type: '', texte: r.reponse.replaceAll('**', '') };
    } catch (e) {
        reponse = { type: 'panne', texte: e.message };
    }
    attente = false;
    // Si l'utilisateur s'est deconnecte entre-temps, la reponse n'est plus pour lui
    if (session()?.jeton !== jeton) return afficher();
    discussion.push(reponse);
    if (page === 'assistant') {
        await afficher();
        document.querySelector('.saisie input')?.focus();
    }
}

// ---------- Connexion et inscription ----------
function ouvrirCompte(inscription) {
    const formulaire = $('formulaire-compte');
    const erreur = formulaire.querySelector('.erreur');
    const titre = inscription ? 'Créer un compte' : 'Se connecter';
    formulaire.reset();
    erreur.textContent = '';
    $('titre-compte').textContent = titre;
    $('valider-compte').textContent = titre;
    $('champ-email').hidden = !inscription;
    formulaire.email.required = inscription;
    formulaire.password.minLength = inscription ? 4 : 0;
    formulaire.password.autocomplete = inscription ? 'new-password' : 'current-password';
    $('basculer-compte').textContent = inscription ? "J'ai déjà un compte" : 'Créer un compte';
    $('basculer-compte').onclick = () => ouvrirCompte(!inscription);
    formulaire.onsubmit = async evenement => {
        evenement.preventDefault();
        erreur.textContent = '';
        const username = formulaire.username.value.trim(), password = formulaire.password.value;
        try {
            if (inscription) await api(AUTH + '/register', 'POST', { username, password, email: formulaire.email.value });
            const { token } = await api(AUTH + '/login', 'POST', { username, password });
            sessionStorage.setItem('jeton', token);
            conversation = [];
            $('dialogue-compte').close();
            notifier(inscription ? 'Compte créé, vous êtes connecté' : 'Vous êtes connecté');
            afficher();
        } catch (e) {
            erreur.textContent = e.message;
        }
    };
    if (!$('dialogue-compte').open) $('dialogue-compte').showModal();
}

document.querySelectorAll('[data-fermer]').forEach(b => b.addEventListener('click', () => b.closest('dialog').close()));
afficher();

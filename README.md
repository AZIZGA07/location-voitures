# Location de voitures : microservices déployés sur AWS EKS

Mini-projet DevOps 2026-2027 (Dr. Salah Gontara).

Une application de location de voitures (6 microservices Spring Boot, un frontend, MySQL), conteneurisée, construite et analysée par Jenkins, publiée sur Amazon ECR, déployée sur Amazon EKS avec Helm et ArgoCD, supervisée par Prometheus et Grafana.

![Architecture AWS](docs/schemas/architecture-aws.png)

Le rapport complet est dans [docs/Rapport_DevOps_location_voitures.pdf](docs/Rapport_DevOps_location_voitures.pdf).

## Contenu du dépôt

| Dossier | Rôle |
|---|---|
| `*-service/`, `frontend/` | Code de l'application et Dockerfiles (multi-stage, non-root) |
| `docker-compose.yml` | Toute l'application en local |
| `Jenkinsfile`, `jenkins/` | Pipeline : build, scan Trivy, push ECR |
| `k8s/` | Manifests Kubernetes et ingress controller Traefik |
| `helm/location-voitures/` | Chart Helm de l'application |
| `eks/` | Création, déploiement, tests et suppression du cluster EKS |
| `argocd/` | Déploiement GitOps |
| `monitoring/` | Prometheus, Grafana et tableau de bord |
| `docs/` | Rapport, schémas et captures |

## Prérequis

- Windows avec PowerShell, Docker Desktop (Kubernetes activé pour les essais locaux)
- `kubectl`, Helm 4, AWS CLI 2, `eksctl`
- Un compte AWS (ici : AWS Academy Learner Lab, région `us-east-1`)

## Configuration

Copier `.env.example` en `.env` et remplir les valeurs. Le fichier `.env` n'est jamais versionné. Une clé JWT se génère ainsi :

```powershell
$b = New-Object byte[] 32; [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($b); [Convert]::ToBase64String($b)
```

## 1. En local avec Docker Compose

```powershell
docker compose up -d --build --wait
```

Application : <http://localhost:4200>. Arrêt : `docker compose down` (ajouter `-v` pour effacer les données).

## 2. En local avec Kubernetes

```powershell
powershell -ExecutionPolicy Bypass -File k8s\deployer-local.ps1 -Helm
```

Application : <http://localhost>.

## 3. Intégration continue (Jenkins)

```powershell
docker compose -f jenkins\docker-compose.yml up -d
```

Puis sur <http://localhost:8090> : créer un job *Pipeline* « from SCM » sur ce dépôt (branche `main`, script `Jenkinsfile`). Pour publier sur ECR, créer les trois identifiants `aws-access-key-id`, `aws-secret-access-key` et `aws-session-token`, puis lancer le build avec `PUSH_ECR` coché. Le tag des images est le hash du commit.

## 4. Déploiement sur AWS

Les clés du lab vont dans `~/.aws/credentials`, jamais dans le dépôt.

```powershell
powershell -ExecutionPolicy Bypass -File eks\creer-cluster.ps1
```

Déploiement GitOps avec ArgoCD (la version déployée est le tag écrit dans `helm/location-voitures/values-local.yaml`) :

```powershell
powershell -ExecutionPolicy Bypass -File argocd\installer.ps1 -Eks
```

Variante sans ArgoCD, directement avec Helm :

```powershell
powershell -ExecutionPolicy Bypass -File eks\deployer.ps1 -Tag <hash>
```

Supervision :

```powershell
powershell -ExecutionPolicy Bypass -File monitoring\installer.ps1 -Contexte (kubectl config current-context)
```

## 5. Tests

```powershell
powershell -ExecutionPolicy Bypass -File eks\tester.ps1
```

Huit vérifications à travers le Load Balancer : page d'accueil, catalogue, mauvais mot de passe refusé, accès sans jeton refusé, métriques invisibles depuis Internet, connexion, réservation et prix calculé.

## 6. Accès aux interfaces (tunnels locaux)

| Interface | Commande | Adresse |
|---|---|---|
| ArgoCD | `kubectl port-forward -n argocd svc/argocd-server 8085:443` | <https://localhost:8085> |
| Grafana | `kubectl port-forward -n monitoring svc/monitoring-grafana 3000:80` | <http://localhost:3000> |
| Prometheus | `kubectl port-forward -n monitoring svc/monitoring-kube-prometheus-prometheus 9090:9090` | <http://localhost:9090> |

Les mots de passe sont générés à l'installation et rangés dans des Secrets Kubernetes (`argocd-initial-admin-secret`, `grafana-admin`).

## 7. Suppression des ressources AWS

À faire à la fin de chaque séance, sinon le budget continue d'être consommé :

```powershell
powershell -ExecutionPolicy Bypass -File eks\supprimer.ps1
```

Le script supprime l'application, le Load Balancer, les nœuds et le cluster, puis affiche les listes de ressources restantes, qui doivent être vides. Les dépôts ECR sont conservés.

# Captures d'écran (pour la documentation)

Nommage : `<étape>-<numéro>-<sujet>.jpg`

## Étape 2 : Docker et Docker Compose

| Fichier | Ce qu'on voit |
|---|---|
| `02-01-docker-desktop-conteneurs.jpg` | Les 8 conteneurs de l'application en cours d'exécution |
| `02-02-app-catalogue.jpg` | Frontend : catalogue public (visiteur) |
| `02-03-app-admin-voitures.jpg` | Frontend : gestion du parc (compte ADMIN) |
| `02-04-app-reservations.jpg` | Frontend : réservations (appel entre microservices) |
| `02-05-eureka-services.jpg` | Eureka : les services enregistrés |
| `02-06-swagger-vehicules.jpg` | Swagger : API du service véhicules |

## Étape 3 : Git, Jenkins et Trivy

| Fichier | Ce qu'on voit |
|---|---|
| `03-01-jenkins-pipeline-etapes.jpg` | Pipeline Jenkins #1 réussi : Checkout, Version, Build, Scan Trivy (Push ECR ignoré) |
| `03-02-jenkins-build-artefacts.jpg` | Build #1 : les 7 rapports Trivy archivés et le commit construit |
| `03-03-trivy-rapport-frontend.jpg` | Rapport Trivy du frontend : 0 faille critique (image recadrée) |
| `03-04-github-depot.jpg` | Le dépôt GitHub : dossiers du projet et dernier commit (image recadrée) |

## Étape 4 : Kubernetes en local

| Fichier | Ce qu'on voit |
|---|---|
| `04-01-kubernetes-app-ingress.jpg` | L'application servie par Kubernetes via l'Ingress (http://localhost) |
| `04-02-kubectl-pods.txt` | Sortie de `kubectl get pods,svc,ingress` : tous les pods Running |

## Étape 5 : Helm

| Fichier | Ce qu'on voit |
|---|---|
| `05-01-helm-upgrade-rollback.txt` | `helm list`, upgrade (2 replicas), rollback, historique des révisions et pods |

## Étape 6 : AWS

| Fichier | Ce qu'on voit |
|---|---|
| `06-01-aws-iam-roles-lab.jpg` | Console IAM : les rôles fournis par le Learner Lab (LabEksClusterRole, LabEksNodeRole, LabRole) |

## À prendre aux étapes suivantes

- Pipeline Jenkins avec l'étape Push ECR exécutée
- Images dans Amazon ECR, cluster EKS, Load Balancer (console AWS)
- Application déployée sur EKS
- ArgoCD
- Dashboards Grafana
- Alerte AWS Budgets

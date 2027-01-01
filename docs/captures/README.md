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
| `06-02-eks-cluster.txt` | Cluster EKS 1.36, groupe de 2 noeuds t3.large, pods système |
| `06-03-eks-deploiement-tests.txt` | Tests à travers le Load Balancer (8/8), release Helm, pods, services, tags ECR |
| `06-04-app-sur-eks.png` | L'application servie par le cluster EKS (capture via `kubectl port-forward`) |
| `06-05-console-eks.jpg` | Console AWS : cluster actif |
| `06-06-console-ecr.jpg` | Console AWS : les 7 dépôts ECR |
| `06-07-console-load-balancer.jpg` | Console AWS : Load Balancer créé par le Service Traefik |
| `06-08-console-ec2.jpg` | Console AWS : les 2 instances EC2 |
| `06-09-jenkins-build-2.jpg` | Build Jenkins n°2 : commit construit et rapports Trivy |
| `06-10-jenkins-etapes-push-ecr.jpg` | Étapes du pipeline, dont le push ECR |
| `06-11-jenkins-identifiants.jpg` | Clés AWS dans les credentials Jenkins (valeurs masquées) |
| `06-12-suppression-ressources.txt` | Suppression de toutes les ressources payantes et vérification |
| `07-01-argocd-gitops.txt` | GitOps : changement poussé dans Git appliqué par ArgoCD, puis auto-correction (selfHeal) |
| `07-02-argocd-application.png` | ArgoCD : application Synced et Healthy |
| `08-01-prometheus-cibles.png` | Prometheus : les 6 microservices UP |
| `08-02-grafana-application.png` | Grafana : tableau de bord de l'application |
| `08-03-grafana-cluster.png` | Grafana : ressources du cluster pour le namespace de l'application |
| `07-02-argocd-application-eks.png` | ArgoCD sur EKS |
| `08-01-prometheus-cibles-eks.png` | Prometheus sur EKS : 6 microservices UP |
| `08-02-grafana-application-eks.png` | Grafana sur EKS : tableau de bord de l'application |
| `08-03-grafana-cluster-eks.png` | Grafana sur EKS : ressources du cluster |
| `09-01-aws-budgets.txt` | Alerte AWS Budgets de 10 $ |
| `09-02-eks-argocd-monitoring.txt` | EKS : application déployée par ArgoCD, selfHeal, supervision |
| `09-03-suppression-ressources.txt` | Suppression des ressources après la séance |

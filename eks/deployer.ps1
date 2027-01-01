# Deploie l'application sur le cluster EKS avec les images d'Amazon ECR.
#   powershell -ExecutionPolicy Bypass -File eks\deployer.ps1 -Tag <hash du commit construit par Jenkins>
param(
    [Parameter(Mandatory)][string]$Tag,
    [string]$Region = 'us-east-1',
    [string]$Nom = 'location-voitures'
)
$ErrorActionPreference = 'Stop'
$racine = Split-Path $PSScriptRoot -Parent
$ns = 'location-voitures'

$compte = aws sts get-caller-identity --query Account --output text
if ($LASTEXITCODE) { throw "Cles AWS absentes ou expirees" }
$registre = "$compte.dkr.ecr.$Region.amazonaws.com/location-voitures"

# 1. Toutes les images demandees existent-elles dans ECR ?
$services = 'discovery-service', 'gateway-service', 'auth-service', 'vehicule-service', 'reservation-service', 'agent-service', 'frontend'
foreach ($s in $services) {
    aws ecr describe-images --region $Region --repository-name "location-voitures/$s" --image-ids "imageTag=$Tag" --query 'imageDetails[0].imageDigest' --output text | Out-Null
    if ($LASTEXITCODE) { throw "Image location-voitures/${s}:$Tag absente d'ECR : lancer le pipeline Jenkins avec PUSH_ECR" }
}

# 2. kubectl pointe sur EKS
aws eks update-kubeconfig --name $Nom --region $Region
$contexte = kubectl config current-context
if ($contexte -notlike "*:cluster/$Nom") { throw "Contexte inattendu : $contexte" }

# 3. Secrets : l'application est ouverte sur Internet, donc mots de passe forts, ranges dans .env.aws
& "$PSScriptRoot\secrets.ps1"
$fichier = "$racine\.env.aws"
kubectl create namespace $ns --dry-run=client -o yaml | kubectl apply -f -
kubectl create secret generic app-secrets -n $ns --from-env-file=$fichier --dry-run=client -o yaml | kubectl apply -f -

# 4. Ingress controller : son Service cree le Load Balancer AWS
kubectl apply -f "$racine\k8s\ingress-controller\traefik.yaml"
$hote = ''
foreach ($essai in 1..30) {
    $hote = kubectl get service traefik -n traefik -o jsonpath='{.status.loadBalancer.ingress[0].hostname}'
    if ($hote) { break }
    Start-Sleep -Seconds 10
}
if (-not $hote) { throw "Le Load Balancer n'a pas d'adresse apres 5 minutes" }

# 5. Disque pour MySQL seulement si le cluster sait en creer (pilote EBS installe)
$persistance = 'false'
if (kubectl get csidriver ebs.csi.aws.com --ignore-not-found -o name) { $persistance = 'true' }

# 6. Application
helm upgrade --install location-voitures "$racine\helm\location-voitures" -n $ns `
    --set "image.registry=$registre" `
    --set-string "image.tag=$Tag" `
    --set "config.corsAllowedOrigins=http://$hote" `
    --set "mysql.persistence=$persistance" `
    --set "mysql.storageClass=gp2" `
    --wait --timeout 10m
if ($LASTEXITCODE) { throw "helm en echec : kubectl get pods -n $ns" }

Write-Host "`nApplication (le DNS peut mettre 2 a 3 minutes) : http://$hote"
Write-Host "Volume persistant MySQL : $persistance"

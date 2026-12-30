# Deploie toute l'application sur le Kubernetes de Docker Desktop.
#   powershell -ExecutionPolicy Bypass -File k8s\deployer-local.ps1         (manifests de k8s/)
#   powershell -ExecutionPolicy Bypass -File k8s\deployer-local.ps1 -Helm   (chart de helm/)
# Les secrets sont lus dans le fichier .env (jamais ecrits dans Git).
param([switch]$Helm)
$ErrorActionPreference = 'Stop'
$racine = Split-Path $PSScriptRoot -Parent

# Securite : on ne deploie que sur le cluster local
$contexte = kubectl config current-context
if ($contexte -ne 'docker-desktop') { throw "Contexte '$contexte' : ce script est reserve a docker-desktop." }

# 1. Images
# Avec -Helm : un tag different a chaque deploiement, sinon le noeud Kubernetes
# garde en cache l'ancienne image et le nouveau code n'est jamais lance.
$tag = if ($Helm) { "local-$(Get-Date -Format 'yyyyMMdd-HHmmss')" } else { 'local' }
$services ='discovery-service', 'gateway-service', 'auth-service', 'vehicule-service', 'reservation-service', 'agent-service', 'frontend'
foreach ($s in $services) {
    Write-Host "== build $s"
    docker build -q -t "location-voitures/${s}:$tag" "$racine\$s"
    if ($LASTEXITCODE) { throw "build $s en echec" }
}

# 2. Namespace puis Secret a partir de .env
kubectl apply -f "$PSScriptRoot\00-namespace.yaml"
$env_ = @{}
Get-Content "$racine\.env" | Where-Object { $_ -match '^\s*([A-Z_]+)=(.*)$' } | ForEach-Object { $env_[$Matches[1]] = $Matches[2] }
if (-not $env_['GEMINI_API_KEY']) { $env_['GEMINI_API_KEY'] = 'cle-absente' }
$temp = New-TemporaryFile
try {
    'MYSQL_ROOT_PASSWORD', 'JWT_SECRET', 'SEED_USER_PASSWORD', 'SEED_ADMIN_PASSWORD', 'GEMINI_API_KEY' |
        ForEach-Object { if (-not $env_[$_]) { throw "$_ manquant dans .env" }; "$_=$($env_[$_])" } |
        Set-Content $temp -Encoding ascii
    kubectl create secret generic app-secrets -n location-voitures --from-env-file=$temp --dry-run=client -o yaml | kubectl apply -f -
} finally {
    Remove-Item $temp
}

# 3. Ingress controller puis application
kubectl apply -f "$PSScriptRoot\ingress-controller\traefik.yaml"
if ($Helm) {
    # take-ownership + force-conflicts : Helm reprend les objets deja crees par kubectl apply
    helm upgrade --install location-voitures "$racine\helm\location-voitures" -n location-voitures --set-string "image.tag=$tag" --take-ownership --force-conflicts --wait --timeout 10m
    if ($LASTEXITCODE) { throw "helm en echec" }
} else {
    kubectl apply -f $PSScriptRoot
}

Write-Host "`nSuivre le demarrage : kubectl get pods -n location-voitures -w"
Write-Host "Application : http://localhost"

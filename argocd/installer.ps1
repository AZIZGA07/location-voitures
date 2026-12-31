# Installe ArgoCD sur le Kubernetes local et lui confie l'application.
#   powershell -ExecutionPolicy Bypass -File argocd\installer.ps1
# Les images du tag de helm/location-voitures/values-local.yaml doivent exister dans Docker.
param(
    [string]$Version = 'v3.6.7',
    [string]$Contexte = 'docker-desktop'
)
$ErrorActionPreference = 'Stop'
$racine = Split-Path $PSScriptRoot -Parent

# 1. Secret de l'application : jamais dans Git, ArgoCD ne le gere pas
kubectl --context $Contexte apply -f "$racine\k8s\00-namespace.yaml"
$env_ = @{}
Get-Content "$racine\.env" | Where-Object { $_ -match '^\s*([A-Z_]+)=(.*)$' } | ForEach-Object { $env_[$Matches[1]] = $Matches[2] }
if (-not $env_['GEMINI_API_KEY']) { $env_['GEMINI_API_KEY'] = 'cle-absente' }
$temp = New-TemporaryFile
try {
    'MYSQL_ROOT_PASSWORD', 'JWT_SECRET', 'SEED_USER_PASSWORD', 'SEED_ADMIN_PASSWORD', 'GEMINI_API_KEY' |
        ForEach-Object { if (-not $env_[$_]) { throw "$_ manquant dans .env" }; "$_=$($env_[$_])" } |
        Set-Content $temp -Encoding ascii
    kubectl --context $Contexte create secret generic app-secrets -n location-voitures --from-env-file=$temp --dry-run=client -o yaml |
        kubectl --context $Contexte apply -f -
} finally {
    Remove-Item $temp
}

# 2. Ingress controller
kubectl --context $Contexte apply -f "$racine\k8s\ingress-controller\traefik.yaml"

# 3. ArgoCD (version fixee)
kubectl --context $Contexte create namespace argocd --dry-run=client -o yaml | kubectl --context $Contexte apply -f -
kubectl --context $Contexte apply -n argocd --server-side --force-conflicts -f "https://raw.githubusercontent.com/argoproj/argo-cd/$Version/manifests/install.yaml"
if ($LASTEXITCODE) { throw "installation d'ArgoCD en echec" }
foreach ($cible in 'deployment/argocd-redis', 'deployment/argocd-repo-server', 'deployment/argocd-server', 'statefulset/argocd-application-controller') {
    kubectl --context $Contexte -n argocd rollout status $cible --timeout=900s
    if ($LASTEXITCODE) { throw "$cible ne demarre pas" }
}

# 4. L'application
kubectl --context $Contexte apply -f "$PSScriptRoot\application.yaml"

Write-Host "`nInterface : kubectl port-forward -n argocd svc/argocd-server 8085:443   puis https://localhost:8085"
Write-Host "Utilisateur : admin ; mot de passe : secret argocd-initial-admin-secret du namespace argocd"

# Installe ArgoCD et lui confie l'application.
#   Local : powershell -ExecutionPolicy Bypass -File argocd\installer.ps1
#   EKS   : powershell -ExecutionPolicy Bypass -File argocd\installer.ps1 -Eks
#           (cluster cree avec eks\creer-cluster.ps1, images deja dans ECR)
# La version deployee est le tag ecrit dans helm/location-voitures/values-local.yaml.
param(
    [string]$Version = 'v3.6.7',
    [switch]$Eks,
    [string]$Region = 'us-east-1',
    [string]$Nom = 'location-voitures'
)
$ErrorActionPreference = 'Stop'
$racine = Split-Path $PSScriptRoot -Parent

$Contexte = 'docker-desktop'
$fichierEnv = "$racine\.env"
if ($Eks) {
    $compte = aws sts get-caller-identity --query Account --output text
    if ($LASTEXITCODE) { throw "Cles AWS absentes ou expirees" }
    aws eks update-kubeconfig --name $Nom --region $Region
    $Contexte = kubectl config current-context
    if ($Contexte -notlike "*:cluster/$Nom") { throw "Contexte inattendu : $Contexte" }
    # Mots de passe forts (application ouverte sur Internet)
    & "$racine\eks\secrets.ps1"
    $fichierEnv = "$racine\.env.aws"
}

# 1. Secret de l'application : jamais dans Git, ArgoCD ne le gere pas
kubectl --context $Contexte apply -f "$racine\k8s\00-namespace.yaml"
$env_ = @{}
Get-Content $fichierEnv | Where-Object { $_ -match '^\s*([A-Z_]+)=(.*)$' } | ForEach-Object { $env_[$Matches[1]] = $Matches[2] }
if (-not $env_['GEMINI_API_KEY']) { $env_['GEMINI_API_KEY'] = 'cle-absente' }
$temp = New-TemporaryFile
try {
    'MYSQL_ROOT_PASSWORD', 'JWT_SECRET', 'SEED_USER_PASSWORD', 'SEED_ADMIN_PASSWORD', 'GEMINI_API_KEY' |
        ForEach-Object { if (-not $env_[$_]) { throw "$_ manquant dans $fichierEnv" }; "$_=$($env_[$_])" } |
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

# 4. L'application. Sur EKS, ce qui depend du compte AWS est donne ici et n'est pas ecrit dans Git
$application = Get-Content "$PSScriptRoot\application.yaml" -Raw
if ($Eks) {
    $hote = ''
    foreach ($essai in 1..30) {
        $hote = kubectl --context $Contexte get service traefik -n traefik -o jsonpath='{.status.loadBalancer.ingress[0].hostname}'
        if ($hote) { break }
        Start-Sleep -Seconds 10
    }
    if (-not $hote) { throw "Le Load Balancer n'a pas d'adresse apres 5 minutes" }
    $parametres = @"
      parameters:
        - { name: image.registry, value: "$compte.dkr.ecr.$Region.amazonaws.com/location-voitures" }
        - { name: config.corsAllowedOrigins, value: "http://$hote" }
        - { name: mysql.persistence, value: "false" }
      valueFiles:
"@
    $application = $application.Replace('      valueFiles:', $parametres)
}
$application | kubectl --context $Contexte apply -f -

if ($Eks) { Write-Host "`nApplication (le DNS peut mettre 2 a 3 minutes) : http://$hote" }
Write-Host "Interface : kubectl port-forward -n argocd svc/argocd-server 8085:443   puis https://localhost:8085"
Write-Host "Utilisateur : admin ; mot de passe : secret argocd-initial-admin-secret du namespace argocd"

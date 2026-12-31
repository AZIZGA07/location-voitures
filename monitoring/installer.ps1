# Installe Prometheus + Grafana et le tableau de bord de l'application.
#   powershell -ExecutionPolicy Bypass -File monitoring\installer.ps1
# Sur EKS : ajouter -Contexte <nom du contexte du cluster>
param(
    [string]$Version = '96.14.0',
    [string]$Contexte = 'docker-desktop'
)
$ErrorActionPreference = 'Stop'

kubectl --context $Contexte create namespace monitoring --dry-run=client -o yaml | kubectl --context $Contexte apply -f -

# Mot de passe Grafana tire au hasard une seule fois, garde dans un Secret
if (-not (kubectl --context $Contexte get secret grafana-admin -n monitoring --ignore-not-found -o name)) {
    $alphabet = 'ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789'
    $octets = New-Object byte[] 20
    (New-Object System.Security.Cryptography.RNGCryptoServiceProvider).GetBytes($octets)
    $mdp = -join ($octets | ForEach-Object { $alphabet[$_ % $alphabet.Length] })
    kubectl --context $Contexte create secret generic grafana-admin -n monitoring --from-literal=admin-user=admin --from-literal=admin-password=$mdp
}

helm upgrade --install monitoring kube-prometheus-stack --repo https://prometheus-community.github.io/helm-charts --version $Version `
    --kube-context $Contexte -n monitoring -f "$PSScriptRoot\values.yaml" --wait --timeout 20m
if ($LASTEXITCODE) { throw "helm en echec : kubectl get pods -n monitoring" }

kubectl --context $Contexte apply -f "$PSScriptRoot\podmonitor.yaml"

# Grafana charge automatiquement les ConfigMap etiquetes grafana_dashboard
kubectl --context $Contexte delete configmap dashboard-location-voitures -n monitoring --ignore-not-found
kubectl --context $Contexte create configmap dashboard-location-voitures -n monitoring --from-file="location-voitures.json=$PSScriptRoot\dashboard-location-voitures.json"
kubectl --context $Contexte label configmap dashboard-location-voitures -n monitoring grafana_dashboard=1

Write-Host "`nGrafana    : kubectl port-forward -n monitoring svc/monitoring-grafana 3000:80   puis http://localhost:3000"
Write-Host "Prometheus : kubectl port-forward -n monitoring svc/monitoring-kube-prometheus-prometheus 9090:9090"
Write-Host "Utilisateur Grafana : admin ; mot de passe : secret grafana-admin du namespace monitoring"

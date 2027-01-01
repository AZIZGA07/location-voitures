# Supprime TOUT ce qui coute de l'argent : a lancer a la fin de chaque seance AWS.
#   powershell -ExecutionPolicy Bypass -File eks\supprimer.ps1
param(
    [string]$Region = 'us-east-1',
    [string]$Nom = 'location-voitures'
)
$ErrorActionPreference = 'Continue'
$racine = Split-Path $PSScriptRoot -Parent
$ns = 'location-voitures'

aws eks update-kubeconfig --name $Nom --region $Region
if ((kubectl config current-context) -like "*:cluster/$Nom") {
    # 0. ArgoCD d'abord, sinon il recree ce qu'on supprime
    if (kubectl get crd applications.argoproj.io --ignore-not-found -o name) {
        kubectl delete application --all -n argocd
    }
    # 1. Application puis disque de la base (sinon le volume EBS reste et se paie)
    helm uninstall location-voitures -n $ns --ignore-not-found --wait
    kubectl delete pvc --all -n $ns
    # 2. Le Service LoadBalancer : AWS supprime le Load Balancer
    kubectl delete -f "$racine\k8s\ingress-controller\traefik.yaml" --ignore-not-found
    Start-Sleep -Seconds 60
}

# 3. Le cluster, les noeuds et le VPC
eksctl delete cluster --name $Nom --region $Region --disable-nodegroup-eviction --wait

# Revenir au Kubernetes local (sinon deployer-local.ps1 refuse de tourner)
kubectl config use-context docker-desktop

# 4. Verification : toutes ces listes doivent etre vides
Write-Host "`n== Clusters EKS"; aws eks list-clusters --region $Region --query 'clusters' --output text
Write-Host "== Load Balancers"; aws elb describe-load-balancers --region $Region --query 'LoadBalancerDescriptions[].LoadBalancerName' --output text
aws elbv2 describe-load-balancers --region $Region --query 'LoadBalancers[].LoadBalancerName' --output text
Write-Host "== Instances EC2"; aws ec2 describe-instances --region $Region --filters Name=instance-state-name,Values=pending,running,stopping,stopped --query 'Reservations[].Instances[].InstanceId' --output text
Write-Host "== Volumes EBS"; aws ec2 describe-volumes --region $Region --query 'Volumes[].VolumeId' --output text
Write-Host "== Adresses IP fixes"; aws ec2 describe-addresses --region $Region --query 'Addresses[].PublicIp' --output text
Write-Host "== NAT Gateways"; aws ec2 describe-nat-gateways --region $Region --filter Name=state,Values=pending,available --query 'NatGateways[].NatGatewayId' --output text

# Cree le cluster EKS dans le compte AWS Academy.
#   powershell -ExecutionPolicy Bypass -File eks\creer-cluster.ps1
# ATTENTION : a partir d'ici le budget du lab est consomme (environ 0,35 $ par heure).
# A la fin de la seance : eks\supprimer.ps1
param(
    # Version fixee (support standard : le support etendu coute 6 fois plus cher)
    [string]$Version = '1.36',
    [string]$Region = 'us-east-1',
    [string]$Nom = 'location-voitures'
)
$ErrorActionPreference = 'Stop'

$compte = aws sts get-caller-identity --query Account --output text
if ($LASTEXITCODE) { throw "Cles AWS absentes ou expirees : relancer le lab et recopier AWS Details" }

# AWS Academy interdit de creer des roles IAM : on reprend ceux fournis par le lab
$roleCluster = aws iam list-roles --query "Roles[?contains(RoleName,'LabEksClusterRole')].Arn | [0]" --output text
$roleNoeud = aws iam list-roles --query "Roles[?contains(RoleName,'LabEksNodeRole')].Arn | [0]" --output text
if ($roleCluster -notlike 'arn:*' -or $roleNoeud -notlike 'arn:*') { throw "Roles LabEksClusterRole / LabEksNodeRole introuvables" }

$config = New-TemporaryFile
(Get-Content "$PSScriptRoot\cluster.yaml.modele" -Raw).
    Replace('__NOM__', $Nom).
    Replace('__REGION__', $Region).
    Replace('__VERSION__', $Version).
    Replace('__ROLE_CLUSTER__', $roleCluster).
    Replace('__ROLE_NOEUD__', $roleNoeud) | Set-Content $config -Encoding ascii
try {
    Write-Host "Creation du cluster $Nom (Kubernetes $Version) : environ 15 a 20 minutes..."
    # eksctl ecrit son journal sur la sortie d'erreur : ne pas l'interpreter comme un echec
    $ErrorActionPreference = 'Continue'
    eksctl create cluster -f "$config"
    $code = $LASTEXITCODE
    $ErrorActionPreference = 'Stop'
    if ($code) { throw "eksctl en echec" }
} finally {
    Remove-Item $config
}
kubectl get nodes

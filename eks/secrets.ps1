# Cree .env.aws (mots de passe forts pour l'application ouverte sur Internet) s'il n'existe pas.
# Appele par eks\deployer.ps1 et argocd\installer.ps1. Le fichier ne va jamais dans Git.
$racine = Split-Path $PSScriptRoot -Parent
$fichier = "$racine\.env.aws"
if (Test-Path $fichier) { return }

function New-MotDePasse([int]$longueur) {
    $alphabet = 'ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789'
    $octets = New-Object byte[] $longueur
    (New-Object System.Security.Cryptography.RNGCryptoServiceProvider).GetBytes($octets)
    -join ($octets | ForEach-Object { $alphabet[$_ % $alphabet.Length] })
}
# la cle Gemini est la seule valeur reprise du .env local (facultative)
$cle = ''
if (Test-Path "$racine\.env") {
    $ligne = Get-Content "$racine\.env" | Where-Object { $_ -match '^\s*GEMINI_API_KEY=(.+)$' } | Select-Object -First 1
    if ($ligne) { $cle = ($ligne -split '=', 2)[1] }
}
if (-not $cle) { $cle = 'cle-absente' }
@(
    "MYSQL_ROOT_PASSWORD=$(New-MotDePasse 24)"
    "JWT_SECRET=$(New-MotDePasse 48)"
    "SEED_USER_PASSWORD=$(New-MotDePasse 16)"
    "SEED_ADMIN_PASSWORD=$(New-MotDePasse 16)"
    "GEMINI_API_KEY=$cle"
) | Set-Content $fichier -Encoding ascii
Write-Host "Mots de passe AWS crees dans .env.aws (jamais dans Git)"

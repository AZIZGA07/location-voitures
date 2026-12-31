# Teste l'application deployee sur EKS, a travers le Load Balancer.
#   powershell -ExecutionPolicy Bypass -File eks\tester.ps1
# kubectl doit pointer sur le cluster EKS. Cree une reservation d'essai.
$ErrorActionPreference = 'Stop'
$ProgressPreference = 'SilentlyContinue'
$racine = Split-Path $PSScriptRoot -Parent

$hote = kubectl get service traefik -n traefik -o jsonpath='{.status.loadBalancer.ingress[0].hostname}'
if (-not $hote) { throw "Load Balancer introuvable : kubectl pointe-t-il sur EKS ?" }
$url = "http://$hote"

function Invoke-Api($methode, $chemin, $corps, $jeton) {
    $entetes = @{ Origin = $url }   # comme le navigateur
    if ($jeton) { $entetes['Authorization'] = "Bearer $jeton" }
    $p = @{ Uri = "$url$chemin"; Method = $methode; Headers = $entetes; UseBasicParsing = $true; TimeoutSec = 30 }
    if ($corps) { $p.Body = ($corps | ConvertTo-Json); $p.ContentType = 'application/json' }
    try {
        $r = Invoke-WebRequest @p
        $texte = if ($r.Content -is [byte[]]) { [Text.Encoding]::UTF8.GetString($r.Content) } else { $r.Content }
        @{ code = [int]$r.StatusCode; corps = $texte }
    } catch {
        $code = 0
        if ($_.Exception.Response) { $code = [int]$_.Exception.Response.StatusCode }
        @{ code = $code; corps = '' }
    }
}

# Le nom DNS d'un nouveau Load Balancer met quelques minutes a se propager
foreach ($essai in 1..30) {
    if ((Invoke-Api GET '/').code -eq 200) { break }
    Start-Sleep -Seconds 10
}

"URL : $url"
"page d'accueil (frontend) : $((Invoke-Api GET '/').code)   attendu 200"
$catalogue = Invoke-Api GET '/vehicule-service/vehicules'
$voitures = $catalogue.corps | ConvertFrom-Json
"catalogue public : $($catalogue.code), $(@($voitures | ForEach-Object { $_ }).Count) voitures   attendu 200"
"mauvais mot de passe : $((Invoke-Api POST '/auth-service/api/auth/login' @{ username = 'x'; password = 'x' }).code)   attendu 401"
"reservations sans jeton : $((Invoke-Api GET '/reservation-service/reservations').code)   attendu 403"
"metriques Actuator depuis Internet : $((Invoke-Api GET '/vehicule-service/actuator/prometheus').code)   attendu 404"

$mdp = ((Get-Content "$racine\.env.aws") -match '^SEED_ADMIN_PASSWORD=')[0].Split('=', 2)[1]
$connexion = Invoke-Api POST '/auth-service/api/auth/login' @{ username = 'admin'; password = $mdp }
"connexion admin : $($connexion.code)   attendu 200"
$jeton = ($connexion.corps | ConvertFrom-Json).token

# Reservation : reservation-service appelle vehicule-service (Feign, via Eureka)
$voiture = $voitures | ForEach-Object { $_ } | Where-Object { $_.disponible } | Select-Object -First 1
$debut = (Get-Date).AddDays((Get-Random -Minimum 30 -Maximum 300))
$demande = @{ vehiculeId = $voiture.id; dateDebut = $debut.ToString('yyyy-MM-dd'); dateFin = $debut.AddDays(2).ToString('yyyy-MM-dd') }
foreach ($essai in 1..12) {
    $reservation = Invoke-Api POST '/reservation-service/reservations' $demande $jeton
    if ($reservation.code -ne 503) { break }
    Start-Sleep -Seconds 8
}
"reservation d'une $($voiture.marque) $($voiture.modele) : $($reservation.code)   attendu 200 ou 201"
if ($reservation.corps) { "prix total : $(($reservation.corps | ConvertFrom-Json).prixTotal)" }

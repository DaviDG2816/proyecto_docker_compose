#Requires -RunAsAdministrator
<#
.SYNOPSIS
    Completa lo que falta para deploy-backend (self-hosted Windows runner).
    - crea C:\Deploy\Parcial
    - clona/actualiza DaviDG2816/proyecto_docker_compose
    - escribe .env local (no se sube a git)
    - anade Docker al PATH
    - docker login daviddevelop (PAT, no se guarda en git)
    - docker compose config / pull backend / up -d backend
.NOTES
    Ejecutar: Set-ExecutionPolicy -Scope Process -ExecutionPolicy RemoteSigned
    .\setup-deploy.ps1
    NO pegues dckr_pat_... ni DOCKER_TOKEN en el script. El PAT se pide oculto.
#>
param(
    [string]$DeployRoot      = "C:\Deploy\Parcial",
    [string]$RepoUrl         = "https://github.com/DaviDG2816/proyecto_docker_compose.git",
    [string]$GitBranch       = "main",
    [string]$DockerUser      = "daviddevelop",
    [string]$MySqlDatabase   = "test",
    [string]$MySqlAppUser    = "appuser",
    [string]$MySqlRootPassword = "1234",
    [string]$MySqlPassword   = "1234",
    [switch]$SkipLogin,
    [switch]$StartFullStack
)

$ErrorActionPreference = "Stop"

function Write-Step($msg) { Write-Host "`n== $msg ==" -ForegroundColor Cyan }

# ---- 1) PATH de Docker ----
Write-Step "PATH de Docker"
$dockerBin = "C:\Program Files\Docker\Docker\resources\bin"
if ($env:Path -notlike "*$dockerBin*") { $env:Path += ";$dockerBin" }
if (-not (Get-Command docker -ErrorAction SilentlyContinue)) {
    throw "No se encuentra 'docker'. Instala Docker Desktop y reabre PowerShell como admin."
}

# ---- 2) Carpeta de despliegue ----
Write-Step "Carpeta $DeployRoot"
$parent = Split-Path -Path $DeployRoot -Parent
if ($parent) { New-Item -ItemType Directory -Force -Path $parent | Out-Null }
if (-not (Test-Path $DeployRoot)) { New-Item -ItemType Directory -Force -Path $DeployRoot | Out-Null }

# ---- 3) Clonar / actualizar repo ----
Write-Step "Repo $RepoUrl"
Set-Location $DeployRoot
if (Test-Path (Join-Path $DeployRoot ".git")) {
    git fetch origin
    git checkout $GitBranch
    git pull origin $GitBranch
} else {
    # carpeta debe estar vacia para 'git clone .'
    if (-not (Get-Command git -ErrorAction SilentlyContinue)) { throw "git no encontrado." }
    git clone $RepoUrl .
    git checkout $GitBranch
}

# sanity
if (-not (Test-Path (Join-Path $DeployRoot "docker-compose.yml"))) {
    throw "No se encuentra $DeployRoot\docker-compose.yml. Revisa el clone."
}
if (-not (Test-Path (Join-Path $DeployRoot "mysql\init\test.sql"))) {
    Write-Warning "No se encuentra mysql\init\test.sql"
}

# ---- 4) .env local (NO se sube a git) ----
Write-Step ".env local"
$envContent = @"
# Generado por setup-deploy.ps1 - NO subir a git
MYSQL_ROOT_PASSWORD=$MySqlRootPassword
MYSQL_PASSWORD=$MySqlPassword
MYSQL_DATABASE=$MySqlDatabase
MYSQL_USER=$MySqlAppUser
DOCKER_USERNAME=$DockerUser
"@
Set-Content -Path (Join-Path $DeployRoot ".env") -Value $envContent -Encoding UTF8

# ---- 5) Docker Desktop ----
Write-Step "Docker"
docker version | Out-Null

# ---- 6) docker login (PAT oculto; no se guarda) ----
if (-not $SkipLogin) {
    Write-Step "docker login $DockerUser"
    Write-Host "Pega tu PAT de Docker Hub (dckr_pat_..., Read & Write). No se guarda en git." -ForegroundColor Yellow
    $sec = Read-Host "PAT" -AsSecureString
    $bstr = [System.Runtime.InteropServices.Marshal]::SecureStringToBSTR($sec)
    try {
        $plain = [System.Runtime.InteropServices.Marshal]::PtrToStringAuto($bstr)
        $plain | docker login docker.io -u $DockerUser --password-stdin
    } finally {
        [System.Runtime.InteropServices.Marshal]::ZeroFreeBSTR($bstr)
        $plain = $null
    }
}

# ---- 7) Compose ----
Write-Step "docker compose"
docker compose config -q
docker compose pull backend
docker compose up -d backend

if ($StartFullStack) {
    Write-Step "docker compose up -d (stack completo)"
    docker compose up -d
}

docker ps --format "table {{.Names}}\t{{.Image}}\t{{.Status}}\t{{.Ports}}"

Write-Host "`nListo." -ForegroundColor Green
Write-Host "cd `"$DeployRoot`""
Write-Host "Verifica: http://localhost:8090/lista  |  http://localhost:8090/test_cd  |  http://localhost:8081"
Write-Host "Self-hosted runner: Settings->Actions->Runners 'Idle', 'runs-on: self-hosted', servicio 'Local System', .\run.cmd"
Write-Host "GitHub Secrets: DOCKER_USERNAME=$DockerUser , DOCKER_TOKEN=dckr_pat_... (no en .env del repo)"

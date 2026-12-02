#Requires -Version 5.1
<#
.SYNOPSIS
    Compila el proyecto Concesionaria Multimarcas y genera el JAR ejecutable.

.DESCRIPTION
    Compila todas las clases de src\main\java en out\classes, compila las pruebas en
    out\test-classes y empaqueta dist\concesionaria.jar con el manifiesto apuntando a
    ar.edu.tecnicatura.prog2.concesionaria.Aplicacion.

.PARAMETER SinPruebas
    No compila el directorio de pruebas.

.PARAMETER SinJar
    No genera el archivo JAR.

.EXAMPLE
    .\compilar.ps1
#>
param(
    [switch]$SinPruebas,
    [switch]$SinJar
)

$ErrorActionPreference = "Stop"
$raiz = $PSScriptRoot
$out = Join-Path $raiz "out"
$clases = Join-Path $out "classes"
$clasesPrueba = Join-Path $out "test-classes"
$dist = Join-Path $raiz "dist"

Write-Host "== Compilando Concesionaria Multimarcas ==" -ForegroundColor Cyan

Remove-Item -Recurse -Force $clases, $clasesPrueba -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force $clases | Out-Null

$fuentes = Get-ChildItem -Path (Join-Path $raiz "src\main\java") -Recurse -Filter *.java |
    ForEach-Object { $_.FullName }
if (-not $fuentes) {
    throw "No se encontraron archivos .java en src\main\java"
}

& javac -encoding UTF-8 -d $clases $fuentes
if ($LASTEXITCODE -ne 0) {
    throw "Falló la compilación del código principal (javac)."
}
Write-Host ("   Código principal: {0} archivos compilados." -f $fuentes.Count) -ForegroundColor Green

if (-not $SinPruebas) {
    $pruebas = Get-ChildItem -Path (Join-Path $raiz "src\test\java") -Recurse -Filter *.java |
        ForEach-Object { $_.FullName }
    if ($pruebas) {
        New-Item -ItemType Directory -Force $clasesPrueba | Out-Null
        & javac -encoding UTF-8 -cp $clases -d $clasesPrueba $pruebas
        if ($LASTEXITCODE -ne 0) {
            throw "Falló la compilación de las pruebas."
        }
        Write-Host ("   Pruebas: {0} archivos compilados." -f $pruebas.Count) -ForegroundColor Green
    }
}

if (-not $SinJar) {
    New-Item -ItemType Directory -Force $dist | Out-Null
    $jar = Join-Path $dist "concesionaria.jar"
    & jar --create --file $jar --main-class ar.edu.tecnicatura.prog2.concesionaria.Aplicacion -C $clases .
    if ($LASTEXITCODE -ne 0) {
        throw "Falló el empaquetado del JAR."
    }
    Write-Host "   JAR generado: $jar" -ForegroundColor Green
}

Write-Host "Compilación exitosa." -ForegroundColor Cyan
Write-Host "Para ejecutar: .\ejecutar.ps1    (o .\probar.ps1 para correr las pruebas)"

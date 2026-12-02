#Requires -Version 5.1
<#
.SYNOPSIS
    Compila el proyecto y ejecuta la suite de pruebas funcionales.

.DESCRIPTION
    Devuelve código de salida 0 cuando todas las pruebas pasan y 1 cuando alguna falla,
    para poder integrarlo en una verificación automática.

.EXAMPLE
    .\probar.ps1
#>
$ErrorActionPreference = "Stop"
$raiz = $PSScriptRoot

& (Join-Path $raiz "compilar.ps1")
if ($LASTEXITCODE -ne 0) {
    exit 1
}

chcp 65001 > $null
[Console]::OutputEncoding = [System.Text.UTF8Encoding]::new()

$clases = Join-Path $raiz "out\classes"
$clasesPrueba = Join-Path $raiz "out\test-classes"

Write-Host ""
Write-Host "== Ejecutando pruebas ==" -ForegroundColor Cyan
& java "-Dstdout.encoding=UTF-8" "-Dstderr.encoding=UTF-8" -cp "$clases;$clasesPrueba" ar.edu.tecnicatura.prog2.concesionaria.PruebasConcesionaria
exit $LASTEXITCODE

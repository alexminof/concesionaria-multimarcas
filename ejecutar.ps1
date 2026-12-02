#Requires -Version 5.1
<#
.SYNOPSIS
    Ejecuta la aplicación de consola.

.EXAMPLE
    .\ejecutar.ps1

.EXAMPLE
    .\ejecutar.ps1 --sin-demo
#>
param(
    [Parameter(ValueFromRemainingArguments = $true)]
    [string[]]$Argumentos
)

$ErrorActionPreference = "Stop"
$raiz = $PSScriptRoot
$jar = Join-Path $raiz "dist\concesionaria.jar"
$clases = Join-Path $raiz "out\classes"

if (-not (Test-Path $jar)) {
    & (Join-Path $raiz "compilar.ps1")
    if (-not (Test-Path $jar)) {
        throw "No se pudo generar el JAR ejecutable."
    }
}

# Consola en UTF-8 para que acentos y símbolos se vean correctamente.
chcp 65001 > $null
[Console]::OutputEncoding = [System.Text.UTF8Encoding]::new()

Push-Location $raiz
try {
    & java "-Dstdout.encoding=UTF-8" "-Dstderr.encoding=UTF-8" -jar $jar @Argumentos
} finally {
    Pop-Location
}

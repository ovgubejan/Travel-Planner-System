$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$distDir = Join-Path $root "dist"
$sourceZipPath = Join-Path $distDir "TravelPlannerSystem-source.zip"

powershell -NoProfile -ExecutionPolicy Bypass -File (Join-Path $root "build.ps1")

if (Test-Path $sourceZipPath) {
    Remove-Item $sourceZipPath
}

$itemsToPackage = @(
    "src",
    "docs",
    "README.md",
    "CONTRIBUTION_REPORT.md",
    "build.ps1",
    "package.ps1",
    ".gitignore"
)

$resolvedItems = $itemsToPackage |
    ForEach-Object { Join-Path $root $_ } |
    Where-Object { Test-Path $_ }

Compress-Archive -Path $resolvedItems -DestinationPath $sourceZipPath

Write-Host "Packaged source archive: $sourceZipPath"
Write-Host "Packaged runnable jar: $(Join-Path $distDir "TravelPlanner.jar")"


$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$outDir = Join-Path $root "out"
$classesDir = Join-Path $outDir "classes"
$distDir = Join-Path $root "dist"
$jarPath = Join-Path $distDir "TravelPlanner.jar"
$manifestPath = Join-Path $outDir "MANIFEST.MF"

function Resolve-Tool {
    param(
        [string] $Name,
        [string] $Filter
    )

    $command = Get-Command $Name -ErrorAction SilentlyContinue
    if ($command) {
        return $command.Source
    }

    $jdkTool = Get-ChildItem -Path "C:\Program Files\Java" -Recurse -Filter $Filter -ErrorAction SilentlyContinue |
        Sort-Object FullName -Descending |
        Select-Object -First 1

    if ($jdkTool) {
        return $jdkTool.FullName
    }

    throw "Could not find required tool: $Name"
}

$javac = Resolve-Tool "javac" "javac.exe"
$jar = Resolve-Tool "jar" "jar.exe"

New-Item -ItemType Directory -Force -Path $classesDir | Out-Null
New-Item -ItemType Directory -Force -Path $distDir | Out-Null

$sources = Get-ChildItem -Path (Join-Path $root "src\main\java") -Recurse -Filter *.java |
    ForEach-Object { $_.FullName }

if (-not $sources) {
    throw "No Java source files found."
}

& $javac --release 17 -d $classesDir $sources

$resourcesDir = Join-Path $root "src\main\resources"
if (Test-Path $resourcesDir) {
    Copy-Item -Path (Join-Path $resourcesDir "*") -Destination $classesDir -Recurse -Force
}

@"
Main-Class: com.travelplanner.Main

"@ | Set-Content -Path $manifestPath -Encoding ASCII

if (Test-Path $jarPath) {
    Remove-Item $jarPath
}

& $jar cfm $jarPath $manifestPath -C $classesDir .

Write-Host "Built $jarPath"

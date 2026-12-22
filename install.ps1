param(
    [Parameter(Mandatory = $true)]
    [string]$ProjectPath,
    [switch]$Force
)

$ErrorActionPreference = "Stop"
$SourceRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$TargetRoot = (Resolve-Path -LiteralPath $ProjectPath).Path

if (-not (Test-Path -LiteralPath (Join-Path $SourceRoot ".agents\skills"))) {
    throw "Toolkit .agents\skills folder was not found beside install.ps1."
}

$targetAgents = Join-Path $TargetRoot ".agents"
$targetSkills = Join-Path $targetAgents "skills"
New-Item -ItemType Directory -Force -Path $targetSkills | Out-Null

# Preserve any existing AGENTS.md unless -Force is explicitly supplied.
$sourceAgents = Join-Path $SourceRoot "AGENTS.md"
$targetAgentsFile = Join-Path $TargetRoot "AGENTS.md"
if (Test-Path -LiteralPath $targetAgentsFile) {
    if ($Force) {
        Copy-Item -LiteralPath $sourceAgents -Destination $targetAgentsFile -Force
        Write-Host "Replaced existing AGENTS.md because -Force was supplied."
    } else {
        $addendum = Join-Path $TargetRoot "AGENTS.toolkit-addendum.md"
        Copy-Item -LiteralPath $sourceAgents -Destination $addendum -Force
        Write-Host "Existing AGENTS.md preserved; toolkit instructions copied to AGENTS.toolkit-addendum.md."
    }
} else {
    Copy-Item -LiteralPath $sourceAgents -Destination $targetAgentsFile
    Write-Host "Installed AGENTS.md."
}

$sourceSkills = Join-Path $SourceRoot ".agents\skills"
Get-ChildItem -LiteralPath $sourceSkills -Directory | ForEach-Object {
    $destination = Join-Path $targetSkills $_.Name
    if ((Test-Path -LiteralPath $destination) -and (-not $Force)) {
        Write-Host "Skipped existing skill: $($_.Name) (use -Force to replace)"
    } else {
        New-Item -ItemType Directory -Force -Path $destination | Out-Null
        Copy-Item -Path (Join-Path $_.FullName "*") -Destination $destination -Recurse -Force
        Write-Host "Installed skill: $($_.Name)"
    }
}

Write-Host ""
Write-Host "Toolkit installation finished."
Write-Host "Project: $TargetRoot"
Write-Host "Skills: $targetSkills"
Write-Host "Next: open this project in Antigravity and ask it to read AGENTS.md and the relevant skills."

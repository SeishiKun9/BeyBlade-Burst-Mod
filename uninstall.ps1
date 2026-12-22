param(
    [Parameter(Mandatory = $true)]
    [string]$ProjectPath,
    [switch]$RemoveAddendum
)

$ErrorActionPreference = "Stop"
$TargetRoot = (Resolve-Path -LiteralPath $ProjectPath).Path
$skillNames = @(
    "neoforge-1211-development",
    "blockbench-minecraft-modeling",
    "blender-high-detail-pipeline",
    "geckolib-animation",
    "minecraft-textures-uv",
    "beyblade-gameplay-systems",
    "minecraft-asset-integration",
    "mod-testing-debugging"
)

$skillsRoot = Join-Path $TargetRoot ".agents\skills"
foreach ($name in $skillNames) {
    $path = Join-Path $skillsRoot $name
    if (Test-Path -LiteralPath $path) {
        Remove-Item -LiteralPath $path -Recurse -Force
        Write-Host "Removed toolkit skill: $name"
    }
}

# AGENTS.md is not removed automatically because it may have been edited after installation.
if ($RemoveAddendum) {
    $addendum = Join-Path $TargetRoot "AGENTS.toolkit-addendum.md"
    if (Test-Path -LiteralPath $addendum) {
        Remove-Item -LiteralPath $addendum -Force
        Write-Host "Removed AGENTS.toolkit-addendum.md"
    }
}

Write-Host "Review AGENTS.md manually if you want to remove toolkit instructions."

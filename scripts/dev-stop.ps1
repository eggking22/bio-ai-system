param([switch]$Preview)
$ErrorActionPreference = 'Stop'
$projectRoot = [IO.Path]::GetFullPath((Join-Path $PSScriptRoot '..')).TrimEnd('\')
$statePath = Join-Path $projectRoot '.dev\process.json'
$snapshot = @(Get-CimInstance Win32_Process)
$targets = @{}

# 旧版 Vite 和 fork 后端也可从完整命令行识别；不凭进程名或端口杀进程。
foreach ($process in $snapshot) {
    $command = ([string]$process.CommandLine).Replace('/','\')
    $isVite = $process.Name -match '^node(\.exe)?$' -and $command.Contains((Join-Path $projectRoot 'frontend\node_modules\vite\bin\vite.js'))
    $isBackend = $process.Name -match '^java(w)?(\.exe)?$' -and (
        ($command.Contains((Join-Path $projectRoot 'backend\target\')) -and $command.Contains('services.system.utils.Main')) -or
        $command.Contains("-Dbio.dev.root=$projectRoot"))
    if ($isVite -or $isBackend) { $targets[[int]$process.ProcessId] = $process }
}

# Recognize pre-registry supervisors only through a verified project child.
foreach ($child in @($targets.Values)) {
    $parent = $snapshot | Where-Object { $_.ProcessId -eq $child.ParentProcessId } | Select-Object -First 1
    if ($parent -and $parent.Name -match '^node(\.exe)?$' -and $parent.CommandLine -match 'scripts[\\/]dev\.mjs' -and $parent.CreationDate -le $child.CreationDate) {
        $targets[[int]$parent.ProcessId] = $parent
    }
}

# supervisor 启动时刻用于避免 PID 被复用后误停其他 Node 程序。
if (Test-Path -LiteralPath $statePath) {
    try {
        $state = Get-Content -LiteralPath $statePath -Raw -Encoding UTF8 | ConvertFrom-Json
        $owner = $snapshot | Where-Object { $_.ProcessId -eq $state.pid } | Select-Object -First 1
        if ($state.root -eq $projectRoot -and $owner -and $owner.Name -match '^node(\.exe)?$' -and
            $owner.CommandLine -match 'scripts[\\/]dev\.mjs' -and
            [Math]::Abs(([DateTimeOffset]$owner.CreationDate).ToUnixTimeMilliseconds() - [double]$state.startedAt) -lt 3000) {
            $targets[[int]$owner.ProcessId] = $owner
        }
    } catch { Write-Warning '进程记录无效，继续按完整项目路径检查。' }
}

# 使用已确认归属的根进程快照收集后代，包含 sbt、JVM、esbuild。
do {
    $added = $false
    foreach ($process in $snapshot) {
        if ($targets.ContainsKey([int]$process.ParentProcessId) -and -not $targets.ContainsKey([int]$process.ProcessId)) {
            $parent = $targets[[int]$process.ParentProcessId]
            if ($process.CreationDate -ge $parent.CreationDate) {
                $targets[[int]$process.ProcessId] = $process
                $added = $true
            }
        }
    }
} while ($added)

# 先停止 supervisor，避免监控器重新拉起服务；每个 PID 在停止前再次检查创建时间。
$ordered = @($targets.Values | Sort-Object CreationDate)
foreach ($process in $ordered) {
    $live = Get-CimInstance Win32_Process -Filter "ProcessId=$($process.ProcessId)"
    if ($live -and $live.CreationDate -eq $process.CreationDate) {
        if ($Preview) { Write-Host "[preview] $($process.Name) PID=$($process.ProcessId)"; continue }
        Stop-Process -Id $process.ProcessId -Force -ErrorAction SilentlyContinue
        Write-Host "[stopped] $($process.Name) PID=$($process.ProcessId)"
    }
}
if ($Preview) { exit 0 }
Start-Sleep -Milliseconds 500
$failed = @($ordered | Where-Object {
    $live = Get-CimInstance Win32_Process -Filter "ProcessId=$($_.ProcessId)"
    $live -and $live.CreationDate -eq $_.CreationDate
})
if ($failed.Count) { throw '部分项目进程未能停止，请检查当前用户权限。' }
if (Test-Path -LiteralPath $statePath) { Remove-Item -LiteralPath $statePath }
$listeners = @(Get-NetTCPConnection -State Listen -ErrorAction SilentlyContinue | Where-Object { $_.LocalPort -in 8000,8001,8002 })
if ($listeners.Count) {
    foreach ($listener in $listeners) { Write-Warning "端口 $($listener.LocalPort) 仍由 PID $($listener.OwningProcess) 占用，未确认属于本项目，因此保留。" }
    exit 1
}
Write-Host '[dev:stop] Done. Ports 8000, 8001, 8002 are free.'

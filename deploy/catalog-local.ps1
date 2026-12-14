$ErrorActionPreference = 'Stop'
$name = 'catalog-service-ci'
$backup = "$name-previous"
$image = "catalog-service:build-$env:BUILD_NUMBER"
$url = 'http://127.0.0.1:18082/actuator/health'
function Invoke-Docker {
    & docker @args
    if ($LASTEXITCODE -ne 0) { throw "Docker failed during $($args[0])" }
}
function Wait-Healthy {
    $deadline = (Get-Date).AddSeconds(180)
    do {
        if ((Invoke-Docker inspect --format '{{.State.Running}}' $name) -ne 'true') { throw 'Container exited' }
        try {
            $health = Invoke-RestMethod -Uri $url -TimeoutSec 4
            if ($health.status -eq 'UP') { Write-Host "$url UP"; return }
        } catch { Write-Host 'Waiting for Spring Boot...' }
        Start-Sleep -Seconds 5
    } while ((Get-Date) -lt $deadline)
    throw 'Health check timed out'
}
$names = @(Invoke-Docker ps -a --format '{{.Names}}')
if ($names -contains $backup) { throw 'Previous operation interrupted. Inspect catalog-service-ci-previous before retrying.' }
$hadOld = $names -contains $name
if ($hadOld) {
    if ((Invoke-Docker inspect --format '{{.Config.Labels.catalog_ci}}' $name) -ne 'managed') { throw 'Name belongs to another container' }
    Invoke-Docker rename $name $backup
}
$id = $null
try {
    if ($hadOld) { Invoke-Docker stop $backup }
    $id = Invoke-Docker create --name $name --label catalog_ci=managed -p 127.0.0.1:18082:8080 -e SERVER_PORT=8080 -e EUREKA_CLIENT_ENABLED=false $image
    Invoke-Docker start $id
    Wait-Healthy
} catch {
    $problem = $_
    if ($id) {
        try { & docker logs --tail 40 $id | Out-Host } catch { Write-Warning "Log retrieval failed" }
        Invoke-Docker rm -f $id
    }
    if ($hadOld) {
        Invoke-Docker rename $backup $name
        Invoke-Docker start $name
        Wait-Healthy
        Write-Host 'Previous CI container restored'
    }
    throw $problem
}
if ($hadOld) { Invoke-Docker rm $backup }
Write-Host "Deployed $image"

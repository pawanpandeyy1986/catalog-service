$ErrorActionPreference = "Stop"

$region = "ap-southeast-2"
$registry = "871528007430.dkr.ecr.ap-southeast-2.amazonaws.com"
$repository = "catalog-service"
$tag = "build-$env:BUILD_NUMBER"

$localImage = "${repository}:${tag}"
$remoteImage = "${registry}/${repository}:${tag}"

$tempDir = Join-Path $env:TEMP ([guid]::NewGuid().ToString())

New-Item -ItemType Directory -Path $tempDir | Out-Null

try {
    Write-Host "Authenticating with AWS ECR"

    $token = aws ecr get-authorization-token `
        --region $region `
        --query "authorizationData[0].authorizationToken" `
        --output text

    if ($LASTEXITCODE -ne 0 -or !$token) {
        throw "AWS authentication failed"
    }

    $config = @{
        auths = @{
            $registry = @{ auth = $token }
        }
    }

    $config | ConvertTo-Json -Depth 5 |
        Set-Content "$tempDir\config.json" -Encoding ASCII

    Write-Host "Tagging Docker image"

    docker tag $localImage $remoteImage

    if ($LASTEXITCODE -ne 0) {
        throw "Docker tagging failed"
    }

    Write-Host "Pushing image to AWS ECR"

    docker --config "$tempDir" push $remoteImage

    if ($LASTEXITCODE -ne 0) {
        throw "Docker push failed"
    }

    Write-Host "Verifying image in AWS ECR"

    aws ecr describe-images `
        --repository-name $repository `
        --image-ids imageTag=$tag `
        --region $region `
        --query "imageDetails[0].imageDigest" `
        --output text

    if ($LASTEXITCODE -ne 0) {
        throw "ECR image verification failed"
    }

    Write-Host "ECR push successful"
}
finally {
    Remove-Item $tempDir -Recurse -Force
    Remove-Variable token,config -ErrorAction SilentlyContinue
}

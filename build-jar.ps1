[CmdletBinding()]
param(
    [switch]$Clean,
    [switch]$SkipTests,
    [switch]$OpenOutput,
    [Parameter(ValueFromRemainingArguments = $true)]
    [string[]]$GradleArgs
)

$ErrorActionPreference = 'Stop'

$previousGradleHome = $env:GRADLE_USER_HOME
$previousReadCache = $env:GRADLE_RO_DEP_CACHE
Push-Location $PSScriptRoot
try {
    # Restricted workspaces can opt in by creating this ignored directory.
    $localHome = Join-Path $PSScriptRoot '.gradle\local-home'
    if (-not $env:GRADLE_USER_HOME -and (Test-Path -LiteralPath $localHome -PathType Container)) {
        $env:GRADLE_USER_HOME = $localHome
        $userCache = Join-Path $HOME '.gradle\caches'
        if (-not $env:GRADLE_RO_DEP_CACHE -and (Test-Path -LiteralPath "$userCache\modules-2")) {
            $env:GRADLE_RO_DEP_CACHE = $userCache
        }
    }
    $hasJavaHome = (-not [string]::IsNullOrWhiteSpace($env:JAVA_HOME)) -and (Test-Path -LiteralPath (Join-Path $env:JAVA_HOME 'bin\java.exe'))

    if (-not $hasJavaHome) {
        $jdkRoot = Join-Path $PSScriptRoot 'jdk21'
        $bundledJava = $null

        $directJava = Join-Path $jdkRoot 'bin\java.exe'
        if (Test-Path -LiteralPath $directJava) {
            $bundledJava = $jdkRoot
        } elseif (Test-Path -LiteralPath $jdkRoot) {
            $nestedJdk = Get-ChildItem -LiteralPath $jdkRoot -Directory -Filter 'jdk-*' |
                Where-Object { Test-Path -LiteralPath (Join-Path $_.FullName 'bin\java.exe') } |
                Select-Object -First 1
            if ($nestedJdk) {
                $bundledJava = $nestedJdk.FullName
            }
        }

        if ($bundledJava) {
            $env:JAVA_HOME = $bundledJava
            $env:Path = "$(Join-Path $bundledJava 'bin');$env:Path"
            Write-Host "Using bundled JDK: $env:JAVA_HOME"
        }
    }

    $hasValidJavaHome = (-not [string]::IsNullOrWhiteSpace($env:JAVA_HOME)) -and (Test-Path -LiteralPath (Join-Path $env:JAVA_HOME 'bin\java.exe'))
    $javaOnPath = Get-Command java -ErrorAction SilentlyContinue
    if (-not $hasValidJavaHome -and -not $javaOnPath) {
        Write-Error "Java 21 was not found. Set JAVA_HOME to a valid JDK 21 installation or ensure 'java' is on PATH (or place it under '$PSScriptRoot\jdk21')."
        exit 1
    }

    $modId = $null
    $modVersion = $null
    $propsPath = Join-Path $PSScriptRoot 'gradle.properties'
    if (Test-Path -LiteralPath $propsPath) {
        foreach ($line in Get-Content -LiteralPath $propsPath) {
            if ($line -match '^\s*mod_id\s*=\s*(.+)$') {
                $modId = $Matches[1].Trim()
            } elseif ($line -match '^\s*mod_version\s*=\s*(.+)$') {
                $modVersion = $Matches[1].Trim()
            }
        }
    }

    $gradleTasks = @()
    if ($Clean) {
        $gradleTasks += 'clean'
    }
    if ($SkipTests) {
        $gradleTasks += 'jar'
    } else {
        $gradleTasks += 'build'
    }
    for ($i = 0; $i -lt $GradleArgs.Count; $i++) {
        $arg = $GradleArgs[$i]
        # Windows PowerShell -File can split -Pmod_version=1.4 into 1 and .4.
        if ($arg -match '^-Pmod_version=\d+$' -and $GradleArgs[$i + 1] -match '^\.\d') {
            $i++
            $arg += $GradleArgs[$i]
        }
        if ($arg -match '^-Pmod_version=(.+)$') {
            $modVersion = $Matches[1]
        }
        $gradleTasks += $arg
    }

    $gradlew = Join-Path $PSScriptRoot 'gradlew.bat'
    if (-not (Test-Path -LiteralPath $gradlew)) {
        Write-Error "Could not find gradlew.bat at '$gradlew'."
        exit 1
    }

    Write-Host "Running: .\gradlew.bat $($gradleTasks -join ' ')"
    & $gradlew @gradleTasks
    if ($LASTEXITCODE -ne 0) {
        Write-Host "Build failed with exit code $LASTEXITCODE." -ForegroundColor Red
        exit $LASTEXITCODE
    }

    $libsDir = Join-Path $PSScriptRoot 'build\libs'
    $expectedJar = Join-Path $libsDir "$modId-$modVersion.jar"
    if (-not (Test-Path -LiteralPath $expectedJar -PathType Leaf)) {
        throw "Gradle finished without the expected artifact: $expectedJar"
    }
    $jarFile = Get-Item -LiteralPath $expectedJar
    Add-Type -AssemblyName System.IO.Compression.FileSystem
    $archive = [System.IO.Compression.ZipFile]::OpenRead($jarFile.FullName)
    try {
        $descriptor = $archive.GetEntry('META-INF/neoforge.mods.toml')
        if (-not $descriptor) { throw "JAR is missing NeoForge metadata: $expectedJar" }
        $reader = [System.IO.StreamReader]::new($descriptor.Open())
        try { $metadata = $reader.ReadToEnd() } finally { $reader.Dispose() }
        if ($metadata -notmatch ('(?m)^\s*version\s*=\s*"' + [regex]::Escape($modVersion) + '"')) {
            throw "JAR metadata does not match version $modVersion."
        }
    } finally {
        $archive.Dispose()
    }
    Write-Host "JAR: $($jarFile.FullName)" -ForegroundColor Green
    Write-Host ('Size: {0:N2} MiB' -f ($jarFile.Length / 1MB))
    Write-Host "Updated: $($jarFile.LastWriteTime)"

    if ($OpenOutput -and (Test-Path -LiteralPath $libsDir)) {
        Start-Process explorer.exe -ArgumentList "`"$libsDir`""
    }
} finally {
    $env:GRADLE_USER_HOME = $previousGradleHome
    $env:GRADLE_RO_DEP_CACHE = $previousReadCache
    Pop-Location
}

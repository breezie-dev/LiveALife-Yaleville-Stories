<#
  Build Live a Life: Yaleville Stories untuk Windows langsung di Windows, memakai jpackage dari JDK.

  Hasil (folder target\dist):
    LiveALifeYalevilleStories\                    folder game siap main (LiveALifeYalevilleStories.exe + app + runtime)
    LiveALifeYalevilleStories_Windows_Final.zip   ZIP folder di atas
    LiveALifeYalevilleStories_Setup.exe           installer (dengan -Installer; perlu NSIS atau WiX)

  Kebutuhan:
    - JDK 21 atau lebih baru (harus berisi jpackage.exe), misalnya Eclipse Temurin 21
    - Apache Maven 3.8+ (mvn ada di PATH)
    - Opsional untuk installer: NSIS 3 (makensis) ATAU WiX Toolset (dipakai jpackage --type exe)

  Pemakaian (PowerShell):
    powershell -ExecutionPolicy Bypass -File build-windows.ps1
    powershell -ExecutionPolicy Bypass -File build-windows.ps1 -Installer
#>
param(
    [switch]$Installer,
    [switch]$SkipTests
)
$ErrorActionPreference = 'Stop'
$Root = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $Root

$AppName    = 'LiveALifeYalevilleStories'
$AppVersion = '3.1.0'
$Dist       = Join-Path $Root 'target\dist'
$Stage      = Join-Path $Root 'target\jpackage-input'
$ImageRoot  = Join-Path $Root 'target\jpackage-image'
$AppDir     = Join-Path $Dist $AppName

function Step($text) { Write-Host "`n==> $text" -ForegroundColor Green }
function Find-Tool($name, $hint) {
    $cmd = Get-Command $name -ErrorAction SilentlyContinue
    if (-not $cmd -and $env:JAVA_HOME) {
        $candidate = Join-Path $env:JAVA_HOME "bin\$name.exe"
        if (Test-Path $candidate) { return $candidate }
    }
    if (-not $cmd) { throw "Perintah '$name' tidak ditemukan. $hint" }
    return $cmd.Source
}

$jpackage = Find-Tool 'jpackage' 'Pasang JDK 21+ (mis. Eclipse Temurin) dan set JAVA_HOME / PATH.'
$mvn      = Find-Tool 'mvn' 'Pasang Apache Maven dan tambahkan folder bin-nya ke PATH.'

Step '1/5 Kompilasi game (Maven)'
$mvnArgs = @('-q', 'package')
if ($SkipTests) { $mvnArgs = @('-q', '-DskipTests', 'package') }
& $mvn @mvnArgs
if ($LASTEXITCODE -ne 0) { throw 'Maven gagal.' }
$jar = Join-Path $Root "target\libs\$AppName.jar"
if (-not (Test-Path $jar)) { throw "JAR tidak ditemukan: $jar" }
$fxJars = Get-ChildItem (Join-Path $Root 'target\libs') -Filter 'javafx-*-win.jar'
if ($fxJars.Count -lt 3) { throw 'JAR JavaFX untuk Windows (classifier win) tidak ditemukan di target\libs.' }

Step '2/5 Menyiapkan input jpackage'
Remove-Item -Recurse -Force $Stage, $ImageRoot, $AppDir -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force -Path $Stage, $ImageRoot, $Dist | Out-Null
Copy-Item $jar $Stage

Step '3/5 Membuat app-image (LiveALifeYalevilleStories.exe + runtime Java hasil jlink)'
$jpArgs = @(
    '--type', 'app-image',
    '--name', $AppName,
    '--app-version', $AppVersion,
    '--vendor', 'Live a Life Yaleville Stories',
    '--description', 'Live a Life: Yaleville Stories',
    '--icon', (Join-Path $Root 'packaging\windows\LiveALifeYalevilleStories.ico'),
    '--input', $Stage,
    '--main-jar', "$AppName.jar",
    '--main-class', 'yaleville.Launcher',
    '--add-modules', 'java.base,java.desktop,java.logging,java.xml,java.prefs,java.naming,jdk.unsupported,jdk.zipfs,jdk.localedata',
    '--jlink-options', '--strip-debug --no-man-pages --no-header-files',
    '--java-options', '-Dfile.encoding=UTF-8',
    '--java-options', '-Dyaleville.log=true',
    '--java-options', '--module-path=$APPDIR\fx',
    '--java-options', '--add-modules=javafx.controls',
    '--dest', $ImageRoot
)
& $jpackage @jpArgs
if ($LASTEXITCODE -ne 0) { throw 'jpackage (app-image) gagal.' }
Move-Item (Join-Path $ImageRoot $AppName) $AppDir

Step '4/5 Menambahkan JavaFX dan dokumen'
$appSub = Join-Path $AppDir 'app'
$fxDir  = Join-Path $appSub 'fx'
$binDir = Join-Path $appSub 'bin'
$licDir = Join-Path $AppDir 'licenses'
New-Item -ItemType Directory -Force -Path $fxDir, $binDir, $licDir | Out-Null
$fxJars | ForEach-Object { Copy-Item $_.FullName $fxDir }
# DLL JavaFX diletakkan di app\bin supaya tidak perlu diekstrak ke folder pengguna saat game dibuka
Add-Type -AssemblyName System.IO.Compression.FileSystem
$graphics = ($fxJars | Where-Object { $_.Name -like 'javafx-graphics-*' } | Select-Object -First 1).FullName
$zip = [System.IO.Compression.ZipFile]::OpenRead($graphics)
try {
    foreach ($entry in $zip.Entries) {
        if ($entry.FullName -like '*.dll') {
            [System.IO.Compression.ZipFileExtensions]::ExtractToFile($entry, (Join-Path $binDir $entry.Name), $true)
        }
    }
} finally { $zip.Dispose() }
foreach ($f in 'BACA-SAYA.txt', 'THIRD-PARTY-NOTICES.txt', 'Mode Aman (grafis software).bat') {
    Copy-Item -LiteralPath (Join-Path $Root "packaging\windows\$f") $AppDir
}
$javaLicense = Join-Path $AppDir 'runtime\legal\java.base\LICENSE'
if (Test-Path $javaLicense) { Copy-Item $javaLicense (Join-Path $licDir 'GPLv2-ClasspathException-OpenJDK-OpenJFX.txt') }

$zipPath = Join-Path $Dist "${AppName}_Windows_Final.zip"
Remove-Item $zipPath -ErrorAction SilentlyContinue
Compress-Archive -Path $AppDir -DestinationPath $zipPath -CompressionLevel Optimal
Write-Host "ZIP: $zipPath"

if ($Installer) {
    Step '5/5 Membuat installer'
    $setup = Join-Path $Dist "${AppName}_Setup.exe"
    $makensis = Get-Command 'makensis' -ErrorAction SilentlyContinue
    if (-not $makensis -and (Test-Path "${env:ProgramFiles(x86)}\NSIS\makensis.exe")) {
        $makensis = Get-Item "${env:ProgramFiles(x86)}\NSIS\makensis.exe"
    }
    if ($makensis) {
        Push-Location (Join-Path $Root 'packaging\windows')
        try {
            $exe = if ($makensis.Source) { $makensis.Source } else { $makensis.FullName }
            & $exe -V2 "-DSRCDIR=$AppDir" "-DOUTFILE=$setup" installer.nsi
            if ($LASTEXITCODE -ne 0) { throw 'makensis gagal.' }
        } finally { Pop-Location }
    } else {
        Write-Host 'NSIS tidak ditemukan, mencoba jpackage --type exe (butuh WiX Toolset)...'
        & $jpackage --type exe --app-image $AppDir --name $AppName --app-version $AppVersion `
            --vendor 'Live a Life Yaleville Stories' --win-menu --win-menu-group 'Live a Life Yaleville Stories' `
            --win-shortcut --win-dir-chooser --win-per-user-install --dest $Dist
        if ($LASTEXITCODE -ne 0) { throw 'jpackage --type exe gagal (pastikan WiX Toolset terpasang).' }
    }
    Write-Host "Installer ada di: $Dist"
} else {
    Write-Host "`n(Lewati installer. Tambahkan -Installer untuk membuat Setup.exe.)"
}
Step "Selesai. Jalankan: $AppDir\$AppName.exe"

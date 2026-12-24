# Collects the installer and the check in dist\clean-test and writes a Windows Sandbox file for it.
# Run after "npm run dist":  powershell -ExecutionPolicy Bypass -File test\clean-windows\prepare.ps1
$ErrorActionPreference = 'Stop'
$desktop = (Resolve-Path "$PSScriptRoot\..\..").Path
$repository = Split-Path $desktop
$kit = "$desktop\dist\clean-test"
$version = (Get-Content "$desktop\package.json" -Raw | ConvertFrom-Json).version
$installer = "$desktop\dist\Infertility-Debugger-Setup-$version.exe"
if (-not (Test-Path $installer)) { throw 'Run "npm run dist" first.' }

New-Item -ItemType Directory -Force $kit, "$desktop\dist\clean-test-results" | Out-Null
Get-ChildItem $kit -Filter '*.exe' | Remove-Item
Copy-Item $installer, "$PSScriptRoot\check.ps1", "$PSScriptRoot\check.cmd" $kit

$hashes = foreach ($folder in 'fertility-knowledge-graph', 'app-specification') {
  foreach ($file in Get-ChildItem "$desktop\build\resources\$folder" -Recurse -File) {
    $name = $file.FullName.Substring("$desktop\build\resources\".Length)
    "$((Get-FileHash "$repository\$name").Hash) $name"
  }
}
$hashes | Out-File "$kit\hashes.txt" -Encoding ascii

@"
<Configuration>
  <Networking>Disable</Networking>
  <MappedFolders>
    <MappedFolder>
      <HostFolder>$([Security.SecurityElement]::Escape($kit))</HostFolder>
      <SandboxFolder>C:\Test</SandboxFolder>
      <ReadOnly>true</ReadOnly>
    </MappedFolder>
    <MappedFolder>
      <HostFolder>$([Security.SecurityElement]::Escape("$desktop\dist\clean-test-results"))</HostFolder>
      <SandboxFolder>C:\Results</SandboxFolder>
      <ReadOnly>false</ReadOnly>
    </MappedFolder>
  </MappedFolders>
  <LogonCommand><Command>explorer.exe C:\Test</Command></LogonCommand>
</Configuration>
"@ | Out-File "$desktop\dist\clean-test.wsb" -Encoding utf8
"Ready: $desktop\dist\clean-test.wsb"

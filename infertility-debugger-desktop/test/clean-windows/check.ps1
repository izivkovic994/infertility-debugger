# Checks the installed application on a clean Windows computer. Install it first, then run check.cmd.
$results = @()
function Report($name, $passed) {
  $line = "$(if ($passed) { 'ok  ' } else { 'FAIL' }) $name"
  $script:results += $line
  Write-Host $line
}
function Main { Get-Process 'Infertility Debugger' -ErrorAction SilentlyContinue | Where-Object MainWindowTitle | Select-Object -First 1 }
function Backend($app) { (Get-CimInstance Win32_Process -Filter "ParentProcessId=$($app.Id) AND Name='java.exe'").ProcessId }
function Ready {
  for ($i = 0; $i -lt 120; $i++) {
    $app = Main
    if ($app -and ($java = Backend $app)) {
      $listener = @(Get-NetTCPConnection -OwningProcess $java -State Listen -ErrorAction SilentlyContinue)
      if ($listener) {
        try {
          $health = Invoke-RestMethod "http://127.0.0.1:$($listener[0].LocalPort)/actuator/health"
          if ($health.status -eq 'UP') { return @{ App = $app; Java = $java; Listener = $listener } }
        } catch { }
      }
    }
    Start-Sleep -Milliseconds 500
  }
}
function Gone($id) {
  for ($i = 0; $i -lt 60; $i++) {
    if (-not (Get-Process -Id $id -ErrorAction SilentlyContinue)) { return $true }
    Start-Sleep -Milliseconds 250
  }
  $false
}

foreach ($tool in 'java', 'node', 'npm') { Report "$tool is not installed" (-not (Get-Command $tool -ErrorAction SilentlyContinue)) }
Report 'JAVA_HOME is not set' (-not $env:JAVA_HOME)
Report 'there is no network connection' (-not [Net.NetworkInformation.NetworkInterface]::GetIsNetworkAvailable())

$desktopLink = "$([Environment]::GetFolderPath('Desktop'))\Infertility Debugger.lnk"
$menuLink = "$([Environment]::GetFolderPath('Programs'))\Infertility Debugger.lnk"
Report 'desktop shortcut exists' (Test-Path $desktopLink)
Report 'Start Menu shortcut exists' (Test-Path $menuLink)

if (-not (Main)) { Start-Process $desktopLink }
$run = Ready
Report 'the application opens and its backend is ready' ([bool]$run)
if ($run) {
  $resources = Join-Path (Split-Path $run.App.Path) 'resources'
  Report 'the backend uses the packaged Java' ((Get-Process -Id $run.Java).Path -eq "$resources\runtime\bin\java.exe")
  Report 'the backend listens only on 127.0.0.1' (-not ($run.Listener | Where-Object LocalAddress -ne '127.0.0.1'))
  $different = Get-Content "$PSScriptRoot\hashes.txt" | Where-Object {
    $hash, $name = $_ -split ' ', 2
    (Get-FileHash "$resources\$name").Hash -ne $hash
  }
  Report 'graph and policy files are identical to the source' (-not $different)

  Write-Host "`nIn the application, load and assess vignettes 1 to 7 and compare them with the expected results:"
  Write-Host ' 1 Polycystic ovary syndrome (PCOS)      2 Functional hypothalamic amenorrhea (FHA), requiring clarification'
  Write-Host ' 3 Hyperprolactinemia                    4 Diminished ovarian reserve'
  Write-Host ' 5 Tubal factor infertility              6 no candidate              7 Endometriosis'
  Report 'the seven vignettes match (answered by the tester)' ((Read-Host 'Do all seven match? (y/n)') -eq 'y')

  [void](Get-Process -Id $run.App.Id).CloseMainWindow()
  Report 'closing the window ends the application' (Gone $run.App.Id)
  Report 'closing the window ends the backend' (Gone $run.Java)

  Start-Process $menuLink
  $run = Ready
  Report 'the Start Menu shortcut opens the application' ([bool]$run)
  if ($run) {
    Stop-Process -Id $run.App.Id -Force
    Report 'a forced end of the application ends the backend' (Gone $run.Java)
  }
}

$folder = if (Test-Path 'C:\Results') { 'C:\Results' } else { [Environment]::GetFolderPath('Desktop') }
@("Windows $([Environment]::OSVersion.Version), $(Get-Date -Format s)") + $results | Out-File "$folder\clean-test.txt" -Encoding utf8
Write-Host "`nSaved in $folder\clean-test.txt"

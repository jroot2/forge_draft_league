# Run from a private folder with draft.p12 and password alongside this script.
[CmdletBinding()]
param([switch]$VerifyOnly)
$ErrorActionPreference = 'Stop'
$repo = 'jroot2/forge_draft_league'
$run = '52954822046'
$expected = 'fe10dbbfa9d893e70c351d3e7941632ca560518f4560cb751a2ded0dc1e002a7'
$bytes = [IO.File]::ReadAllBytes((Join-Path $PSScriptRoot 'draft.p12'))
$pass = [IO.File]::ReadAllText((Join-Path $PSScriptRoot 'password')).TrimEnd()
$cert = [Security.Cryptography.X509Certificates.X509Certificate2]::new(
    $bytes, $pass, [Security.Cryptography.X509Certificates.X509KeyStorageFlags]::EphemeralKeySet)
$sha = [Security.Cryptography.SHA256]::Create()
try {
    $fingerprint = [BitConverter]::ToString($sha.ComputeHash($cert.RawData)).Replace('-', '').ToLowerInvariant()
    if (!$cert.HasPrivateKey -or $fingerprint -ne $expected) { throw 'Incorrect signing identity' }
} finally {
    $cert.Dispose()
    $sha.Dispose()
}
Write-Host 'Verified the Forge Draft League signing certificate.'
if ($VerifyOnly) { return }
$env:GH_HOST = 'github.com'
$cli = (Get-Command gh -CommandType Application | Select-Object -First 1).Source
function Invoke-ForgeGitHub {
    $result = & $cli @args
    if ($LASTEXITCODE -ne 0) { throw 'GitHub request failed. Check gh auth login and repository access.' }
    return $result
}
function Set-ForgeSecret([string]$name, [string]$value) {
    $proc = New-Object System.Diagnostics.Process
    $proc.StartInfo.FileName = $cli
    $proc.StartInfo.Arguments = "secret set $name -R $repo"
    $proc.StartInfo.UseShellExecute = $false
    $proc.StartInfo.RedirectStandardInput = $true
    try {
        [void]$proc.Start()
        $proc.StandardInput.Write($value)
        $proc.StandardInput.Close()
        $proc.WaitForExit()
        if ($proc.ExitCode -ne 0) { throw "Could not set $name" }
    } finally { $proc.Dispose() }
}
$head = Invoke-ForgeGitHub api "repos/$repo/branches/android-release" --jq .commit.sha
if ($head -ne '673b00349ef49f6418d7152b922029dbb6d3005b') { throw 'Release branch changed. Review before provisioning.' }
$state = Invoke-ForgeGitHub api "repos/$repo/releases/505234169" --jq .draft
if ($state -ne 'true') { throw 'Baseline is no longer a draft.' }
$names = @(Invoke-ForgeGitHub secret list -R $repo --json name --jq '.[].name')
if ($names -match '^DRAFT_KEYSTORE_') { throw 'Signing secrets already exist. Refusing to overwrite.' }
Set-ForgeSecret DRAFT_KEYSTORE_BASE64 ([Convert]::ToBase64String($bytes))
Set-ForgeSecret DRAFT_KEYSTORE_PASSWORD $pass
$names = @(Invoke-ForgeGitHub secret list -R $repo --json name --jq '.[].name')
if ($names -notcontains 'DRAFT_KEYSTORE_BASE64' -or $names -notcontains 'DRAFT_KEYSTORE_PASSWORD') {
    throw 'Signing secrets were not confirmed. No run started.'
}
Invoke-ForgeGitHub run rerun $run -R $repo
Write-Host "Release workflow restarted at https://github.com/$repo/actions/runs/$run"

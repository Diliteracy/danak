param (
    [Parameter(Mandatory = $true, HelpMessage = "The operation: add or remove")]
    [ValidateSet("add", "remove")]
    [string]
    $opr,

    [Parameter(Mandatory = $true, HelpMessage = "Prefix to add/remove to or from files")]
    [string]
    $prefix,

    [Parameter(HelpMessage = "Files extension to search (try include dot, e.g: .sh)")]
    [string]
    $ext
)

if ($opr -eq "remove") {
    Write-Host -ForegroundColor Red "removing $prefix prefix from $ext files..."
    $files = Get-ChildItem $prefix*$ext -Path ./ -Name
    for ($i = 0; $i -lt $files.Length; $i++) {
        Move-Item $files[$i] $files[$i].Substring($prefix.Length)
    }
}
elseif ($opr -eq "add") {
    Write-Host -ForegroundColor Green "adding $prefix prefix to $ext files..."
    $files = Get-ChildItem *$ext -Path ./ -Name
    for ($i = 0; $i -lt $files.Length; $i++) {
        Move-Item $files[$i] ($prefix + $files[$i])
    }
}
<#
Searches for a text inside a folder recursively
Saeid Farahi
#>
param (
    [Parameter(Mandatory = $true, HelpMessage = "Folder path to search")]
    [string]
    $dir,

    [Parameter(Mandatory = $true, HelpMessage = "File search pattern")]
    [string]
    $glob,

    [Parameter(Mandatory = $true, HelpMessage = "Text to search")]
    [string]
    $text
)

Get-ChildItem $glob -Path $dir -Recurse | Select-String -Pattern "$text"
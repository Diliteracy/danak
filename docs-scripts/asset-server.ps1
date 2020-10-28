<#
https://www.npmjs.com/package/http-server
Saeid Farahi
Credits to Shahin Zahedi for proposing this server
#>
param (
    [Parameter(HelpMessage = "Folder path", Mandatory = $false)]
    [string]
    $path = "./",

    [Parameter(HelpMessage = "Port. Default: 8000", Mandatory = $false)]
    [string]
    $port = 8000
)
$p = Resolve-Path -Path $path
http-server "$p" --port $port -c-1 --cors
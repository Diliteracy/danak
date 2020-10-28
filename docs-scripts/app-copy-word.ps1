<#
.description
Creates a copy of the given word
Saeid Farahi
#>
param (
    [Parameter(Mandatory = $true)]
    [string]
    $wordId,

    [Parameter(Mandatory = $true)]
    [string]
    $unit
)

$R = $wordId.Substring(3);
$destWordId = "fc_" + $unit + "_" + "$R"

$letWordId = "fc_let_$R"
$destLetWordId = "fc_let_" + $unit + "_" + "$R"

$basePath = "../src/app/src/main/content/oc-literacy-gen"

# Copy image
Copy-Item -Path "$basePath/img/shared_3/$wordId.png" -Destination "$basePath/img/shared_3/$destWordId.png"

# Copy audio and etpa files
Copy-Item -Path "$basePath/local/fa/$wordId.m4a" -Destination "$basePath/local/fa/$destWordId.m4a"
Copy-Item -Path "$basePath/local/fa/$letWordId.m4a" -Destination "$basePath/local/fa/$destLetWordId.m4a"
Copy-Item -Path "$basePath/local/fa/$letWordId.etpa" -Destination "$basePath/local/fa/$destLetWordId.etpa"

Write-Host "<word id=""$destWordId""></word>"
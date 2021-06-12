<#
.description
This is used to push/remove assets on device
Saeid Farahi
#>
param (
    [Parameter(HelpMessage = "Last portion of applicationId (see build.gradle)")]
    [string]
    $variant = "child_dev_fa",

    [Parameter(HelpMessage = "Remove database")]
    [switch]
    $rmdb,

    [Parameter(HelpMessage = "Remove all assets")]
    [switch]
    $rmall,

    [Parameter(HelpMessage = "To push all assets. Cannot be used with ""special"" variable")]
    [switch]
    $full,
    
    [Parameter(HelpMessage = "Special cases where multiple paths of assets must be pushed")]
    [ValidateSet(
        "units", "icons", "number-vectors", "letter-vectors", "video-subs", "videos", 
        "anna-vectors", "anna-voice", "books", "oc-lettersandsounds", "oc-literacy-gen"
    )]
    [string[]]
    $special,

    [Parameter(HelpMessage = "Some folders' path to push. Must not start with / or \")]
    [string[]]
    $folders,

    [Parameter(HelpMessage = "Check if given files exist in local/device assets. Can be useful for development")]
    [string[]]
    $exists
)

$local_base = "../src/app/src/main/content";
$remote_base = "/sdcard/onebillion/assets";

# Removes leading / and \
function RemoveLeadingSeparator {
    param (
        $path
    )
    $k = $path;
    while ($k.StartsWith("/") -or $k.StartsWith("\")) {
        $k = $k.Substring(1);
    }
    return $k;
}

# Checks path existence in both local and device assets
function PathExistence {
    param (
        $path
    )
    $k = RemoveLeadingSeparator -path $path
    $remote = "$remote_base/$k";
    $local = "$local_base/$k";
    $local_exists = Test-Path -Path $local;
    $m = adb shell "if [ -e $remote ]; then echo 1; fi";
    $remote_exists = $false
    if ($m -eq "1") {
        $remote_exists = $true
    }
    return $local_exists, $remote_exists
}

# This will update some directories
function UpdateAssets {
    param (
        [string[]]
        $paths
    )
    foreach ($path in $paths) {
        # Remove leading / and \
        $k = RemoveLeadingSeparator -path $path
        Write-Host -ForegroundColor Red "removing $k..."
        adb shell rm -rf "$remote_base/$k"
        Write-Host -ForegroundColor Green "pushing $k..."
        adb push -p "$local_base/$k" "$remote_base/$k"
    }
}

# This runs path-d-scale wich in turn updates vector traces for letters
function RunPathDScaler {
    Write-Host -ForegroundColor Blue "running path-d-scaler-node.ps1..."
    cd .\path-d-scaler-node
    Invoke-Expression .\run-for-oc-literacy.ps1
    cd ..
}

# This will remove all assets from device
function RemoveAllAssets {
    Write-Host -ForegroundColor Red "removing all assets from temp directory..."
    adb shell rm -rf /data/local/tmp/assets
}

function RemoveAllAssetsFromInternalStorage {
    Write-Host -ForegroundColor Red "removing all assets from internal storage..."
    adb shell run-as org.kcis.savadd.$variant rm -r files/assets
}

function BooleanToConsoleColor {
    param (
        $val
    )
    return $val -eq $true ? [System.ConsoleColor]::Green : [System.ConsoleColor]::Red
}

# Remove all assets
if ($rmall -eq $true) {
    RemoveAllAssets
}

# Remove app database
if ($rmdb -eq $true) {
    Write-Host -ForegroundColor Red "removing database..."
    adb shell rm -r /sdcard/onebillion/databases
    adb shell run-as org.kcis.savadd.$variant rm databases/unitDB
}

# Push given folders
UpdateAssets -paths $folders

# Push all assets
if ($full -eq $true) {
    RemoveAllAssets
    RemoveAllAssetsFromInternalStorage
    Write-Host -ForegroundColor Green "pushing all assets to temp directory..."
    adb push -p ../src/app/src/main/content/. /data/local/tmp/assets
    Write-Host -ForegroundColor Green "copying all assets from temp directory to internal storage..."
    adb shell run-as org.kcis.savadd.$variant mkdir -p files
    adb shell run-as org.kcis.savadd.$variant cp -r /data/local/tmp/assets files/assets
    RemoveAllAssets
}
elseif ($null -ne $special -and $special.Length -gt 0) {
    if ($special.Contains("units")) {
        UpdateAssets -paths @(
            "masterlists/library_fa/units.xml", 
            "masterlists/playzone_fa/units.xml",
            "masterlists/community_fa/units.xml"
        )
    }
    if ($special.Contains("icons")) {
        UpdateAssets -paths @(
            "masterlists/community_fa/icons", 
            "masterlists/library_fa/icons", 
            "masterlists/playzone_fa/icons"
        )
    }
    if ($special.Contains("number-vectors")) {
        UpdateAssets -paths @("oc-gen", "oc-numeracy-gen", "oc-count20/img")
    }
    if ($special.Contains("video-subs")) {
        UpdateAssets -paths @("oc-video/local/fa", "oc-video/config", "oc-count20/img")
    }
    if ($special.Contains("videos")) {
        UpdateAssets -paths @("oc-videos-gen", "oc-video")
    }
    if ($special.Contains("anna-vectors")) {
        UpdateAssets -paths @("oc-gen/img/vector/anna.svg", "oc-gen/img/vector/annawithear.svg")
    }
    if ($special.Contains("anna-voice")) {
        UpdateAssets -paths @("oc-reading/local")
    }
    if ($special.Contains("books")) {
        UpdateAssets -paths @("oc-reading/books")
    }
    if ($special.Contains("oc-lettersandsounds")) {
        UpdateAssets -paths @("oc-lettersandsounds", "localization/oc-lettersandsounds")
    }
    if ($special.Contains("oc-literacy-gen")) {
        RunPathDScaler
        UpdateAssets -paths @("oc-literacy-gen")
    }
}

# Asset existence
if ($null -ne $exists -and $exists.Length -gt 0) {
    foreach ($path in $exists) {
        $local_exists, $remote_exists = PathExistence -path $path
        Write-Host -ForegroundColor Blue $path
        Write-Host -ForegroundColor (BooleanToConsoleColor -val $local_exists) "local: $local_exists"
        Write-Host -ForegroundColor (BooleanToConsoleColor -val $remote_exists) "device: $remote_exists"
    }
}
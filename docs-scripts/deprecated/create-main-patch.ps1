<#
.description
This is used to create main and patch for a version code
Saeid Farahi
#>
param(
    [Parameter(Mandatory = $true, HelpMessage = "Application version code")]
    [string]
    $versionCode,

    [Parameter(Mandatory = $true, HelpMessage = "Output folder (Absolute path)")]
    [string]
    $outputFolder,

    [Parameter(Mandatory = $true, HelpMessage = "Previous main folder (Absolute path)")]
    [string]
    $prevMainFolder,

    [Parameter(Mandatory = $false, HelpMessage = "Disable creating a main-N.zip file")]
    [switch]
    $dontCreateMain
)

# Removes leading / and \
function RemoveEndingSeparator {
    param (
        [string]
        $path
    )
    if ($path -notmatch '\\$' -and $path -notmatch '/$') {
        return $path
    }
    return $path.Substring(0, $path.Length - 1)
}

# content folder
$content_folder = "../src/app/src/main/content";
$out = RemoveEndingSeparator -path $outputFolder
$prev_main_folder = RemoveEndingSeparator -path $prevMainFolder
$v_code = $versionCode

# copy cks.jar to $out
Write-Host "Copying cks.jar to $out/cks.jar" -ForegroundColor Blue
Copy-Item -Path .\cks.jar -Destination "$out/cks.jar"
Write-Host "DONE" -ForegroundColor Green

$main_sha = ""
if ($dontCreateMain -eq $false) {
    # create main-$v_code.zip from $content_folder
    Write-Host "Creating $out/main-$v_code.zip..." -ForegroundColor Blue
    Compress-Archive -Path "$content_folder/**" -DestinationPath "$out/main-$v_code.zip" -CompressionLevel NoCompression
    Write-Host "DONE" -ForegroundColor Green

    # get shasum of main-$v_code.zip
    Write-Host "Calculating shasum-256 of $out/main-$v_code.zip..." -ForegroundColor Blue
    $main_sha = java -jar "$out/cks.jar" "$out/main-$v_code.zip"
    Write-Host "DONE" -ForegroundColor Green
}

# create patch-$v_code
Write-Host "Creating $out/patch-$v_code folder..." -ForegroundColor Blue
$new_folder = Resolve-Path -Path $content_folder
$old_folder = Resolve-Path -Path $prev_main_folder
$patch_folder = "$out/patch-$v_code"
python .\patcher.py --new_folder $new_folder --old_folder $old_folder --patch_folder $patch_folder
Write-Host "DONE" -ForegroundColor Green

# create patch-$v_code.zip
Write-Host "Creating $out/patch-$v_code.zip..." -ForegroundColor Blue
Compress-Archive -Path "$out/patch-$v_code/**" -DestinationPath "$out/patch-$v_code.zip" -CompressionLevel NoCompression
Write-Host "DONE" -ForegroundColor Green

# get shasum of patch-$v_code.zip
Write-Host "Calculating shasum-256 of $out/patch-$v_code.zip..." -ForegroundColor Blue
$patch_sha = java -jar "$out/cks.jar" "$out/patch-$v_code.zip"


# print sha sums
if ($dontCreateMain -eq $false) {
    Write-Host "main-$v_code.zip sha-sum:" -ForegroundColor Red
    Write-Host $main_sha -ForegroundColor Red
}
Write-Host "patch-$v_code.zip sha-sum:" -ForegroundColor Magenta
Write-Host $patch_sha -ForegroundColor Magenta
<#
Pulls assets from device
Saeid Farahi
#>
param (
    [Parameter(HelpMessage = "Last portion of applicationId (see build.gradle)")]
    [string]
    $variant = "instructor_fa"
)

Write-Host -ForegroundColor Blue "downloading assets to ./device-assets ..."
adb shell run-as org.kcis.savadd.$variant chmod -R 777 files/assets
adb shell run-as org.kcis.savadd.$variant cp -R files/assets /sdcard/
adb pull /sdcard/assets ./device-assets
adb shell rm -rf /sdcard/assets

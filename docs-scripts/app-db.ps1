<#
Remove, Download, Upload application database with this script
Saeid Farahi
#>
param (
    [Parameter(HelpMessage = "Last portion of applicationId (see build.gradle)")]
    [string]
    $variant = "instructor_dev_fa",

    [Parameter(Mandatory = $true, HelpMessage = "Operation: remove, download, upload")]
    [ValidateSet("remove", "download", "upload")]
    [string]
    $opr
)

if ($opr -eq "download") {
    Write-Host -ForegroundColor Blue "downloading database to ./unitDB.db ..."
    adb shell run-as org.kcis.savadd.$variant chmod 666 databases/unitDB
    adb shell cp /data/data/org.kcis.savadd.$variant/databases/unitDB /sdcard/
    adb shell run-as org.kcis.savadd.$variant chmod 600 databases/unitDB
    adb pull /sdcard/unitDB .
    adb shell rm /sdcard/unitDB
    Move-Item unitDB unitDB.db
}
elseif ($opr -eq "remove") {
    Write-Host -ForegroundColor Red "removing database..."
    adb shell rm -r /sdcard/onebillion/databases
    adb shell run-as org.kcis.savadd.$variant rm databases/unitDB
}
elseif ($opr -eq "upload") {
    Write-Host -ForegroundColor Green "uploading ./unitDB.db to device..."
    adb shell run-as org.kcis.savadd.$variant rm databases/unitDB
    adb push unitDB.db /sdcard/unitDB.db
    adb shell run-as org.kcis.savadd.$variant cp /sdcard/unitDB.db /data/data/org.kcis.savadd.$variant/databases/unitDB
    adb shell rm /sdcard/unitDB.db
}
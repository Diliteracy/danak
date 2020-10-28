<#
Converts mp3 to m4a using ffmpeg
Saeid Farahi
#>
param (
    [Parameter(Mandatory = $true, HelpMessage = "Files extension to search (try include dot, e.g: .wav)")]
    [string]
    $ext,

    [Parameter(HelpMessage = "Remove source files after conversion")]
    [switch]
    $remove_source_files
)

$files = Get-ChildItem *$ext -Path ./
for ($i = 0; $i -lt $files.Count; $i++) {
    $fi = $files[$i].Name
    $fo = $files[$i].BaseName + ".mp3"
    Write-Host -ForegroundColor Blue "Processing $fi..."
    ffmpeg -i "$fi" -vn -ar 44100 -ac 2 -b:a 192k "$fo"
}

if ($remove_source_files -eq $true) {
    for ($i = 0; $i -lt $files.Count; $i++) {
        $files[$i].Delete()
    }
}
param (
    [Parameter(Mandatory = $true, HelpMessage = "Files extension to search (try include dot, e.g: .mp3)")]
    [string]
    $ext,

    [Parameter(HelpMessage = "Remove source files after conversion")]
    [switch]
    $remove_source_files
)

$files = Get-ChildItem *$ext -Path ./
for ($i = 0; $i -lt $files.Count; $i++) {
    $fi = $files[$i].Name
    $fo = $files[$i].BaseName + ".m4a"
    Write-Host -ForegroundColor Blue "Processing $fi..."
    ffmpeg -i "$fi" -c:a aac -b:a 128k "$fo"
}

if ($remove_source_files -eq $true) {
    for ($i = 0; $i -lt $files.Count; $i++) {
        $files[$i].Delete()
    }
}
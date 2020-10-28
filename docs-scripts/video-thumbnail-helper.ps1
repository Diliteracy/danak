<#
Creates a thumbnail from a video using ffmpeg
Saeid Farahi
#>
param(
    [Parameter(HelpMessage = "Offset in milliseconds")]
    [long]
    $offset = 0,

    [Parameter(HelpMessage = "Thumbnail resolution")]
    [string]
    $resolution = "640x360",

    [Parameter(Mandatory = $true, HelpMessage = "Video path")]
    [string]
    $vid,

    [Parameter(Mandatory = $true, HelpMessage = "Thumbnail path")]
    [string]
    $img
)

ffmpeg -itsoffset -$offset -i "$vid" -vcodec mjpeg -vframes 1 -an -f rawvideo -s $resolution "$img"
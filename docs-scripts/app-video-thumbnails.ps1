<#
Autogenerate thumbnails in oc-video
Saeid Farahi
#>
param(
    [Parameter(HelpMessage = "Offset in milliseconds")]
    [long]
    $offset = 0,

    [Parameter(HelpMessage = "Thumbnail resolution")]
    [string]
    $resolution = "640x360"
)

# Remove thumbnails first
$oc_video = "../src/app/src/main/content/oc-video"
Remove-Item -Path "$oc_video/img/shared_3/*.jpg"

# Create thumbnails
$files = Get-ChildItem *.mp4 -Path "$oc_video/img/movies/"
foreach ($file in $files) {
    $foName = $file.BaseName + ".jpg"
    $fi = $file.FullName
    $fo = "$oc_video/img/shared_3/$foName"
    ffmpeg -itsoffset -$offset -i "$fi" -vcodec mjpeg -vframes 1 -an -f rawvideo -s $resolution "$fo"
}

# fix offset of these videos
.\video-thumbnail-helper.ps1 -vid $oc_video\img\movies\countries_aerial_norway2.mp4 -offset 3 -img $oc_video\img\shared_3\countries_aerial_norway2.jpg
.\video-thumbnail-helper.ps1 -vid $oc_video\img\movies\insects_butterfly.mp4 -offset 3 -img $oc_video\img\shared_3\insects_butterfly.jpg
.\video-thumbnail-helper.ps1 -vid $oc_video\img\movies\motivational_song_sw.mp4 -offset 3 -img $oc_video\img\shared_3\motivational_song_sw.jpg
.\video-thumbnail-helper.ps1 -vid $oc_video\img\movies\music_wamwiduka.mp4 -offset 3 -img $oc_video\img\shared_3\music_wamwiduka.jpg
.\video-thumbnail-helper.ps1 -vid $oc_video\img\movies\space_capsule.mp4 -offset 3 -img $oc_video\img\shared_3\space_capsule.jpg
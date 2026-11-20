Add-Type -AssemblyName System.Drawing

$src = 'D:\Java01\icon_src.jpg'
$png = 'D:\Java01\icon.png'
$ico = 'D:\Java01\app.ico'

$img = [System.Drawing.Image]::FromFile($src)

# 居中裁成正方形
$side = [Math]::Min($img.Width, $img.Height)
$x = [int](($img.Width - $side) / 2)
$y = [int](($img.Height - $side) / 2)
$crop = New-Object System.Drawing.Bitmap($side, $side)
$g = [System.Drawing.Graphics]::FromImage($crop)
$g.DrawImage($img, (New-Object System.Drawing.Rectangle(0, 0, $side, $side)), (New-Object System.Drawing.Rectangle($x, $y, $side, $side)), [System.Drawing.GraphicsUnit]::Pixel)
$g.Dispose()

function Resize-Image($image, $size) {
    $bmp = New-Object System.Drawing.Bitmap($size, $size)
    $gr = [System.Drawing.Graphics]::FromImage($bmp)
    $gr.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
    $gr.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::HighQuality
    $gr.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::HighQuality
    $gr.DrawImage($image, 0, 0, $size, $size)
    $gr.Dispose()
    return $bmp
}

# 256 的 PNG 给窗口图标用
$big = Resize-Image $crop 256
$big.Save($png, [System.Drawing.Imaging.ImageFormat]::Png)
$big.Dispose()

# 多尺寸 ICO（PNG 压缩帧）
$sizes = @(16, 24, 32, 48, 64, 128, 256)
$frames = @()
foreach ($s in $sizes) {
    $bmp = Resize-Image $crop $s
    $ms = New-Object System.IO.MemoryStream
    $bmp.Save($ms, [System.Drawing.Imaging.ImageFormat]::Png)
    $frames += , @{ size = $s; bytes = $ms.ToArray() }
    $bmp.Dispose()
    $ms.Dispose()
}

$fs = [System.IO.File]::Create($ico)
$bw = New-Object System.IO.BinaryWriter($fs)

# ICONDIR
$bw.Write([UInt16]0)
$bw.Write([UInt16]1)
$bw.Write([UInt16]$frames.Count)

$offset = 6 + 16 * $frames.Count
foreach ($f in $frames) {
    $s = $f.size
    $bw.Write([Byte]($(if ($s -ge 256) { 0 } else { $s })))
    $bw.Write([Byte]($(if ($s -ge 256) { 0 } else { $s })))
    $bw.Write([Byte]0)
    $bw.Write([Byte]0)
    $bw.Write([UInt16]1)
    $bw.Write([UInt16]32)
    $bw.Write([UInt32]$f.bytes.Length)
    $bw.Write([UInt32]$offset)
    $offset += $f.bytes.Length
}
foreach ($f in $frames) { $bw.Write($f.bytes) }

$bw.Close()
$fs.Close()
$crop.Dispose()
$img.Dispose()

Write-Output ("png: " + (Get-Item $png).Length + " bytes")
Write-Output ("ico: " + (Get-Item $ico).Length + " bytes")

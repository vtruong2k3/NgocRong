$ErrorActionPreference = 'Stop'

Add-Type -AssemblyName System.Drawing

$repoRoot = Split-Path -Parent $PSScriptRoot
$sourceRoot = Join-Path $repoRoot 'docs/assets/de-tu-lan-sam'
$targetRoot = Join-Path $repoRoot 'data/icon/x4'

$headFirstId = 16093
$bodyFirstId = 16095
$legsFirstId = 16111

$atlases = @(
    @{ File = 'parts-source/head-frames.png'; FirstIconId = $headFirstId; Columns = 2; Rows = 1; Count = 2; Width = 815; Height = 965 },
    @{ File = 'loi-giap/body-frames.png'; FirstIconId = $bodyFirstId; Columns = 4; Rows = 4; Count = 16; Width = 104; Height = 88 },
    @{ File = 'loi-giap/legs-frames.png'; FirstIconId = $legsFirstId; Columns = 4; Rows = 4; Count = 13; Width = 120; Height = 72 }
)

function New-LanSamHead {
    param([System.Drawing.Bitmap]$Source, [System.Drawing.Rectangle]$Rect, [int]$Index)

    # Preserve the original two-pass GDI+ alpha conversion of the painted head.
    $cell = New-Object System.Drawing.Bitmap($Rect.Width, $Rect.Height, [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
    $crop = [System.Drawing.Graphics]::FromImage($cell)
    try {
        $crop.CompositingMode = [System.Drawing.Drawing2D.CompositingMode]::SourceCopy
        $crop.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::NearestNeighbor
        $crop.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::Half
        $crop.DrawImage($Source, [System.Drawing.Rectangle]::new(0, 0, $cell.Width, $cell.Height),
            $Rect, [System.Drawing.GraphicsUnit]::Pixel)
    } finally {
        $crop.Dispose()
    }

    # Keep the original jaw. The source has only alpha-1 noise below it.
    $head = New-Object System.Drawing.Bitmap(96, 112, [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
    $graphics = [System.Drawing.Graphics]::FromImage($head)
    try {
        $graphics.CompositingMode = [System.Drawing.Drawing2D.CompositingMode]::SourceCopy
        $graphics.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::NearestNeighbor
        $graphics.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::Half
        $graphics.SetClip([System.Drawing.Rectangle]::new(0, 0, 96, (106 + 2 * $Index)))
        $graphics.DrawImage($cell, [System.Drawing.Rectangle]::new(0, 5, 95, 112),
            [System.Drawing.Rectangle]::new(0, 0, $cell.Width, $cell.Height), [System.Drawing.GraphicsUnit]::Pixel)
    } finally {
        $graphics.Dispose()
        $cell.Dispose()
    }
    return $head
}

foreach ($atlas in $atlases) {
    $sourcePath = Join-Path $sourceRoot $atlas.File
    $source = [System.Drawing.Bitmap]::FromFile($sourcePath)
    try {
        if ($source.Width -ne $atlas.Columns * $atlas.Width -or $source.Height -ne $atlas.Rows * $atlas.Height) {
            throw "Invalid atlas dimensions for $sourcePath ($($source.Width)x$($source.Height))"
        }
        for ($frame = 0; $frame -lt $atlas.Count; $frame++) {
            $left = ($frame % $atlas.Columns) * $atlas.Width
            $top = [int][Math]::Floor($frame / $atlas.Columns) * $atlas.Height
            $rect = [System.Drawing.Rectangle]::new($left, $top, $atlas.Width, $atlas.Height)
            $frameImage = if ($atlas.FirstIconId -eq $headFirstId) {
                New-LanSamHead -Source $source -Rect $rect -Index $frame
            } else {
                # Armor and boots are already drawn at x4: crop without resampling or recoloring.
                $source.Clone($rect, [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
            }
            try {
                $iconId = $atlas.FirstIconId + $frame
                $targetPath = Join-Path $targetRoot "$iconId.png"
                $tempPath = Join-Path $targetRoot "$iconId.tmp.png"
                $frameImage.Save($tempPath, [System.Drawing.Imaging.ImageFormat]::Png)
                Move-Item -LiteralPath $tempPath -Destination $targetPath -Force
            } finally {
                $frameImage.Dispose()
            }
        }
    } finally {
        $source.Dispose()
    }
}

$reviewGroups = @(
    @{ Label = 'HEAD FRAMES'; FirstIconId = $headFirstId; Count = 2; Rows = 1 },
    @{ Label = 'BODY FRAMES'; FirstIconId = $bodyFirstId; Count = 16; Rows = 4 },
    @{ Label = 'LEG FRAMES'; FirstIconId = $legsFirstId; Count = 13; Rows = 4 }
)
$reviewCellWidth = 200
$reviewCellHeight = 180
$reviewHeaderHeight = 36
$reviewWidth = 4 * $reviewCellWidth
$reviewHeight = 0
foreach ($group in $reviewGroups) {
    $reviewHeight += $reviewHeaderHeight + ($group.Rows * $reviewCellHeight)
}
$reviewImage = New-Object System.Drawing.Bitmap(
    $reviewWidth,
    $reviewHeight,
    [System.Drawing.Imaging.PixelFormat]::Format32bppArgb
)
$reviewGraphics = [System.Drawing.Graphics]::FromImage($reviewImage)
try {
    $reviewGraphics.Clear([System.Drawing.Color]::FromArgb(255, 40, 40, 40))
    $reviewGraphics.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::NearestNeighbor
    $reviewGraphics.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::Half
    $font = New-Object System.Drawing.Font('Consolas', 15, [System.Drawing.FontStyle]::Bold)
    $brush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::White)
    try {
        $sectionTop = 0
        foreach ($group in $reviewGroups) {
            $reviewGraphics.DrawString($group.Label, $font, $brush, 8, [float]($sectionTop + 8))
            for ($frame = 0; $frame -lt $group.Count; $frame++) {
                $iconId = $group.FirstIconId + $frame
                $column = $frame % 4
                $row = [int][Math]::Floor($frame / 4)
                $targetPath = Join-Path $targetRoot ($iconId.ToString() + '.png')
                $frameImage = [System.Drawing.Image]::FromFile($targetPath)
                try {
                    $maxWidth = $reviewCellWidth - 18
                    $maxHeight = $reviewCellHeight - 28
                    $scale = [Math]::Min($maxWidth / [double]$frameImage.Width, $maxHeight / [double]$frameImage.Height)
                    $drawWidth = [int][Math]::Max(1, [Math]::Round($frameImage.Width * $scale))
                    $drawHeight = [int][Math]::Max(1, [Math]::Round($frameImage.Height * $scale))
                    $cellLeft = $column * $reviewCellWidth
                    $cellTop = $sectionTop + $reviewHeaderHeight + ($row * $reviewCellHeight)
                    $drawLeft = [int]($cellLeft + [Math]::Floor(($reviewCellWidth - $drawWidth) / 2))
                    $drawTop = [int]($cellTop + [Math]::Floor(($reviewCellHeight - 20 - $drawHeight) / 2))
                    $destination = New-Object System.Drawing.Rectangle($drawLeft, $drawTop, $drawWidth, $drawHeight)
                    $reviewGraphics.DrawImage($frameImage, $destination)
                    $reviewGraphics.DrawString($iconId.ToString(), $font, $brush, [float]($cellLeft + 6), [float]($cellTop + $reviewCellHeight - 22))
                } finally {
                    $frameImage.Dispose()
                }
            }
            $sectionTop += $reviewHeaderHeight + ($group.Rows * $reviewCellHeight)
        }
    } finally {
        $brush.Dispose()
        $font.Dispose()
    }

    $reviewPath = Join-Path $sourceRoot 'lan-sam-x4-frames-review.png'
    $reviewImage.Save($reviewPath, [System.Drawing.Imaging.ImageFormat]::Png)
} finally {
    $reviewGraphics.Dispose()
    $reviewImage.Dispose()
}

Write-Output 'Prepared Lan Sam x4 frames: 2 head, 16 body, 13 legs (31 icons total).'
Write-Output "Review sheet: $reviewPath"

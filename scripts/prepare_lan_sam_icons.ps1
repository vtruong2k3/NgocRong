$ErrorActionPreference = 'Stop'

Add-Type -AssemblyName System.Drawing

$repoRoot = Split-Path -Parent $PSScriptRoot
$sourceRoot = Join-Path $repoRoot 'docs/assets/de-tu-lan-sam/parts-source'
$targetRoot = Join-Path $repoRoot 'data/icon/x4'

$atlases = @(
    @{ Name = 'head'; File = 'head-frames.png'; FirstIconId = 16031; Columns = 2; Rows = 1; FrameCount = 2; Width = 112; Height = 132 },
    @{ Name = 'body'; File = 'body-frames.png'; FirstIconId = 16033; Columns = 4; Rows = 4; FrameCount = 16; Width = 112; Height = 112 },
    @{ Name = 'legs'; File = 'legs-frames.png'; FirstIconId = 16049; Columns = 4; Rows = 4; FrameCount = 13; Width = 144; Height = 88 }
)

foreach ($atlas in $atlases) {
    $sourcePath = Join-Path $sourceRoot $atlas.File
    if (-not (Test-Path -LiteralPath $sourcePath -PathType Leaf)) {
        throw "Missing $($atlas.Name) frame atlas: $sourcePath"
    }

    $sourceImage = [System.Drawing.Bitmap]::FromFile($sourcePath)
    try {
        if ($sourceImage.Width -lt $atlas.Columns -or $sourceImage.Height -lt $atlas.Rows) {
            throw "Invalid $($atlas.Name) atlas dimensions: $($sourceImage.Width)x$($sourceImage.Height)"
        }

        for ($frame = 0; $frame -lt $atlas.FrameCount; $frame++) {
            $column = $frame % $atlas.Columns
            $row = [int][Math]::Floor($frame / $atlas.Columns)
            $left = [int][Math]::Floor($column * $sourceImage.Width / $atlas.Columns)
            $right = [int][Math]::Floor(($column + 1) * $sourceImage.Width / $atlas.Columns)
            $top = [int][Math]::Floor($row * $sourceImage.Height / $atlas.Rows)
            $bottom = [int][Math]::Floor(($row + 1) * $sourceImage.Height / $atlas.Rows)
            $cellWidth = $right - $left
            $cellHeight = $bottom - $top
            if ($cellWidth -le 0 -or $cellHeight -le 0) {
                throw "Invalid cell $frame in $($atlas.Name) atlas"
            }

            $cell = New-Object System.Drawing.Bitmap(
                $cellWidth,
                $cellHeight,
                [System.Drawing.Imaging.PixelFormat]::Format32bppArgb
            )
            $cellGraphics = [System.Drawing.Graphics]::FromImage($cell)
            try {
                $cellGraphics.CompositingMode = [System.Drawing.Drawing2D.CompositingMode]::SourceCopy
                $cellGraphics.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::NearestNeighbor
                $cellGraphics.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::Half
                $cellGraphics.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::None
                $cellDestination = New-Object System.Drawing.Rectangle(0, 0, $cellWidth, $cellHeight)
                $cellSource = New-Object System.Drawing.Rectangle($left, $top, $cellWidth, $cellHeight)
                $cellGraphics.DrawImage(
                    $sourceImage,
                    $cellDestination,
                    $cellSource,
                    [System.Drawing.GraphicsUnit]::Pixel
                )

                $frameImage = New-Object System.Drawing.Bitmap(
                    [int]$atlas.Width,
                    [int]$atlas.Height,
                    [System.Drawing.Imaging.PixelFormat]::Format32bppArgb
                )
                $frameGraphics = [System.Drawing.Graphics]::FromImage($frameImage)
                try {
                    $frameGraphics.Clear([System.Drawing.Color]::Transparent)
                    $frameGraphics.CompositingMode = [System.Drawing.Drawing2D.CompositingMode]::SourceCopy
                    $frameGraphics.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::NearestNeighbor
                    $frameGraphics.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::Half
                    $frameGraphics.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::None

                    $scaleX = $atlas.Width / [double]$cell.Width
                    $scaleY = $atlas.Height / [double]$cell.Height
                    $scale = [Math]::Min($scaleX, $scaleY)
                    $drawWidth = [int][Math]::Max(1, [Math]::Round($cell.Width * $scale))
                    $drawHeight = [int][Math]::Max(1, [Math]::Round($cell.Height * $scale))
                    $drawLeft = [int][Math]::Floor(($atlas.Width - $drawWidth) / 2)
                    $drawTop = [int][Math]::Floor(($atlas.Height - $drawHeight) / 2)
                    $destination = New-Object System.Drawing.Rectangle($drawLeft, $drawTop, $drawWidth, $drawHeight)
                    $frameSource = New-Object System.Drawing.Rectangle(0, 0, $cell.Width, $cell.Height)
                    $frameGraphics.DrawImage(
                        $cell,
                        $destination,
                        $frameSource,
                        [System.Drawing.GraphicsUnit]::Pixel
                    )

                    $iconId = $atlas.FirstIconId + $frame
                    $targetPath = Join-Path $targetRoot ($iconId.ToString() + '.png')
                    $tempPath = Join-Path $targetRoot ($iconId.ToString() + '.tmp.png')
                    $frameImage.Save($tempPath, [System.Drawing.Imaging.ImageFormat]::Png)
                    Move-Item -LiteralPath $tempPath -Destination $targetPath -Force
                } finally {
                    $frameGraphics.Dispose()
                    $frameImage.Dispose()
                }
            } finally {
                $cellGraphics.Dispose()
                $cell.Dispose()
            }
        }
    } finally {
        $sourceImage.Dispose()
    }
}

$reviewGroups = @(
    @{ Label = 'HEAD FRAMES'; FirstIconId = 16031; Count = 2; Rows = 1 },
    @{ Label = 'BODY FRAMES'; FirstIconId = 16033; Count = 16; Rows = 4 },
    @{ Label = 'LEG FRAMES'; FirstIconId = 16049; Count = 13; Rows = 4 }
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

    $reviewPath = Join-Path (Join-Path $repoRoot 'docs/assets/de-tu-lan-sam') 'lan-sam-x4-frames-review.png'
    $reviewImage.Save($reviewPath, [System.Drawing.Imaging.ImageFormat]::Png)
} finally {
    $reviewGraphics.Dispose()
    $reviewImage.Dispose()
}

Write-Output 'Prepared Lan Sam x4 frames: 2 head, 16 body, 13 legs (31 icons total).'
Write-Output "Review sheet: $reviewPath"

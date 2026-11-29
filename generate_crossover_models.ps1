"""
* This file is part of AE2 ME Cable Crossover.
* Copyright (C) 2026 Scurvyez.
*
* SPDX-License-Identifier: LGPL-3.0-or-later
*
* See the LICENSE and COPYING files for license details.
"""

$root = Join-Path $PSScriptRoot "src/main/resources/assets/ae2mecablecrossover"
$modelPath = Join-Path $root "models/block/crossover"
$statePath = Join-Path $root "blockstates"

New-Item -ItemType Directory -Force -Path $modelPath | Out-Null

$directions = @(
    @{ Name = "down";  Tint = 1; X = 90;  Y = 0   }
    @{ Name = "up";    Tint = 2; X = 270; Y = 0   }
    @{ Name = "north"; Tint = 3; X = 0;   Y = 0   }
    @{ Name = "south"; Tint = 4; X = 0;   Y = 180 }
    @{ Name = "west";  Tint = 5; X = 0;   Y = 270 }
    @{ Name = "east";  Tint = 6; X = 0;   Y = 90  }
)

$variants = @(
    @{
        Name = "standard"
        Block = "me_crossover"
        From = @(6, 6, 0)
        To = @(10, 10, 4)

        EndUV = @(0, 0, 4, 4)
        SideUV = @(0, 10, 4, 14)
    },
    @{
        Name = "dense"
        Block = "me_dense_crossover"
        From = @(4, 4, 0)
        To = @(12, 12, 2)

        EndUV = @(0, 0, 8, 8)
        SideUV = @(0, 10, 8, 12)
    }
)

$utf8 = [System.Text.UTF8Encoding]::new($false)

foreach ($variant in $variants) {

    $multipart = @(
        @{
            apply = @{
                model = "ae2mecablecrossover:block/crossover/$($variant.Name)_core"
            }
        }
    )

    foreach ($direction in $directions) {

        $name = "$($variant.Name)_arm_$($direction.Name)"

        $faces = [ordered]@{}

        # Outward-facing cable end.
        $faces["north"] = @{
            uv = $variant.EndUV
            texture = "#cable"
            tintindex = $direction.Tint
        }

        # Longitudinal cable surfaces.
        $faces["up"] = @{
            uv = $variant.SideUV
            texture = "#cable"
            tintindex = $direction.Tint
        }

        $faces["down"] = @{
            uv = $variant.SideUV
            rotation = 180
            texture = "#cable"
            tintindex = $direction.Tint
        }

        $faces["east"] = @{
            uv = $variant.SideUV
            rotation = 90
            texture = "#cable"
            tintindex = $direction.Tint
        }

        $faces["west"] = @{
            uv = $variant.SideUV
            rotation = 270
            texture = "#cable"
            tintindex = $direction.Tint
        }

        $model = [ordered]@{
            parent = "minecraft:block/block"

            textures = @{
                cable = "ae2mecablecrossover:block/crossover/$($variant.Name)_arm"
                particle = "#cable"
            }

            elements = @(
                @{
                    from = $variant.From
                    to = $variant.To
                    faces = $faces
                }
            )
        }

        $json = $model | ConvertTo-Json -Depth 20

        $output = Join-Path $modelPath "$name.json"

        [System.IO.File]::WriteAllText(
            $output,
            $json,
            $utf8
        )

        $condition = @{}
        $condition[$direction.Name] = "true"

        $apply = [ordered]@{
            model = "ae2mecablecrossover:block/crossover/$name"
        }

        if ($direction.X -ne 0) {
            $apply["x"] = $direction.X
        }

        if ($direction.Y -ne 0) {
            $apply["y"] = $direction.Y
        }

        $multipart += @{
            when = $condition
            apply = $apply
        }

        Write-Host "Generated model: $name"
    }

    $blockstate = @{
        multipart = $multipart
    }

    $json = $blockstate | ConvertTo-Json -Depth 20

    $output = Join-Path $statePath "$($variant.Block).json"

    [System.IO.File]::WriteAllText(
        $output,
        $json,
        $utf8
    )

    Write-Host "Updated blockstate: $($variant.Block)"
}

Write-Host "Crossover model generation complete!"

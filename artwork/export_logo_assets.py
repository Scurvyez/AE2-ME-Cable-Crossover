
from pathlib import Path

from PIL import Image


# --------------------------------------------------
# Configuration
# --------------------------------------------------

ARTWORK_DIRECTORY = Path(__file__).resolve().parent

RENDER_DIRECTORY = ARTWORK_DIRECTORY / "renders"

MASTER_IMAGE = (
    RENDER_DIRECTORY / "crossover_master.png"
)

OUTPUTS = {
    "crossover_1024.png": 1024,
    "crossover_512.png": 512,
    "logo.png": 256
}


# --------------------------------------------------
# Image export
# --------------------------------------------------

def export_images():
    if not MASTER_IMAGE.is_file():
        raise FileNotFoundError(
            f"Master render not found: {MASTER_IMAGE}"
        )

    with Image.open(MASTER_IMAGE) as source:
        source = source.convert("RGBA")

        if source.width != source.height:
            raise ValueError(
                "Expected a square master image."
            )

        print(f"Master image: {source.size}")

        for filename, resolution in OUTPUTS.items():
            resized = source.resize(
                (resolution, resolution),
                resample=Image.Resampling.LANCZOS
            )

            output_path = (
                RENDER_DIRECTORY / filename
            )

            resized.save(
                output_path,
                format="PNG",
                optimize=True
            )

            print(
                f"Exported {filename}: "
                f"{resolution} x {resolution}"
            )

    print("All logo assets exported successfully!")


if __name__ == "__main__":
    export_images()

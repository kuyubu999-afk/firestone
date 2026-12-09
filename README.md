# VOLCANO LAB · 火山成岩实验室

Android prototype for visualizing a volcano cross-section and comparing typical volcanic-rock textures.

## Current prototype
- Volcano cross-section concept view with magma chamber and conduit.
- Select basalt, pumice, obsidian, rhyolite, andesite, or scoria.
- Adjustable magma-temperature, volatile-content, and cooling-rate parameters.
- Android APK build through GitHub Actions.

## Important scientific note
This first version is an educational visualization prototype. Its drawings and parameter controls are conceptual, not a validated fluid-dynamics, thermodynamics, or crystallization solver. Later versions should separate measured geological data, model calculations, and illustrative renderings.

## Build
GitHub Actions runs on pushes to `main` and manual dispatch. Download the `firestone-debug-apk` artifact from the workflow run.

## Real specimen photo gallery
The six rock profiles now show real hand-specimen photographs, separate from the app-generated conceptual texture illustration. The CI build downloads resized copies into the APK assets, so the photos remain available offline after installation.

Photo credits and source pages:
- Basalt: Tecty, "Lotterberg basalt", CC BY-SA 3.0 — https://commons.wikimedia.org/wiki/File:Lotterberg_basalt.jpg
- Pumice: Mike Davis / Geoscience Digital Image Library, "Pumice (GeoDIL number - 415)", CC0 1.0 — https://commons.wikimedia.org/wiki/File:Pumice_(GeoDIL_number_-_415).jpg
- Obsidian: Ziongarage, "Obsidian stone", CC0 1.0 — https://commons.wikimedia.org/wiki/File:Obsidian_stone.jpg
- Rhyolite: Natalie Winsor, "Rhyolite Sample", CC BY-SA 4.0 — https://commons.wikimedia.org/wiki/File:Rhyolite_Sample.jpg
- Andesite: Andrea R Bair, "Andesite", CC BY-SA 4.0 — https://commons.wikimedia.org/wiki/File:Andesite.jpg
- Scoria: B. Domangue, "Scoria - Igneous Rock", CC BY-SA 4.0 — https://commons.wikimedia.org/wiki/File:Scoria_-_Igneous_Rock.jpg

The app labels the photos as real specimen photographs and keeps the original generated texture illustration clearly labeled as a conceptual rendering. Display copies are resized for the app; the linked Commons file pages contain the full source and license details.

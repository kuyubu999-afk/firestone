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

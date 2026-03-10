ChaoticRGB
==========

NeoForge `1.21.1` addon for Draconic Evolution `3.1.x` that adds a custom RGB color editor for the Chaotic Chestpiece shader effect.

How To Open The Color GUI
=========================

1. Open the Draconic Evolution modular item GUI for your Chaotic Chestpiece.
2. Click the `Chaotic RGB` button added in the top-right area of that menu.
3. Adjust `R`, `G`, `B` sliders and click `Apply`.
4. Click `Reset` to remove custom color and restore default shader behavior.

NBT / Item Data Format
======================

Color is stored in the chestpiece `CUSTOM_DATA` component under:

- Root compound: `chaoticrgb`
- Int field: `shader_color`
- Format: ARGB int (`0xFFRRGGBB`, alpha forced to `FF`)

If `chaoticrgb.shader_color` is missing, the renderer uses Draconic Evolution's default shield/gem color pipeline.

Shader / Render Hook
====================

- Client render hook uses a Mixin on `RenderModularChestpiece`.
- It intercepts DE's `ShieldControlEntity#getShieldColour()` call for modular chestpiece rendering.
- If custom color is present on `draconicevolution:chaotic_chestpiece`, that color is used for the shader uniform path.
- Otherwise behavior is unchanged (fallback to vanilla DE logic).

Compatibility Notes
===================

- This addon does not replace DE shaders globally; it only changes the color value fed into DE chestpiece rendering.
- Existing module logic remains untouched.
- Designed to minimize conflicts with other shader/render mods by patching only the chestpiece color source.

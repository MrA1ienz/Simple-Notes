---
name: "Paper & Carbon"
description: "Daylight-first monochrome system on matte off-white #F4F4F4 with #FFFFFF flat cards, #0A0A0A carbon-black ink, Space Grotesk + IBM Plex Mono typography, and 6px precision corners for FocusLauncher and SimpleNotes."
---

## Overview

Paper & Carbon is a daylight-first, tactile monochrome design system inspired by matte e-ink displays and Swiss precision instruments for **FocusLauncher** and **SimpleNotes**. It pairs a matte `#F4F4F4` paper ground with crisp `#FFFFFF` flat surfaces, `1px` `#D4D4D4` hairline borders, `#0A0A0A` carbon-black primary actions, and a dual-voice typographic pairing of **Space Grotesk** for display/UI copy and **IBM Plex Mono** for tabular metadata and values.

## Colors

Default mode is **light** (`#F4F4F4` paper ground, `#FFFFFF` elevated flat card, `#E8E8E8` recessed control fill, `#D4D4D4` `1px` hairline border, `#0A0A0A` primary ink/CTA, `#5E5E5E` secondary grey, `#8A8A8A` faint grey). Strictly neutral black, white, and greys with zero accent colour, gradients, glows, or shadows.

```yaml
colors:
  light:
    primary: "#0A0A0A"
    on-primary: "#FFFFFF"
    primary-container: "#E8E8E8"
    on-primary-container: "#0A0A0A"
    secondary: "#5E5E5E"
    on-secondary: "#FFFFFF"
    secondary-container: "#EBEBEB"
    on-secondary-container: "#0A0A0A"
    background: "#F4F4F4"
    on-background: "#0A0A0A"
    surface: "#F4F4F4"
    surface-dim: "#E8E8E8"
    surface-bright: "#FFFFFF"
    surface-container-lowest: "#FFFFFF"
    surface-container-low: "#FFFFFF"
    surface-container: "#EAEAEA"
    surface-container-high: "#E2E2E2"
    surface-container-highest: "#D8D8D8"
    on-surface: "#0A0A0A"
    on-surface-variant: "#5E5E5E"
    outline: "#8A8A8A"
    outline-variant: "#D4D4D4"
    inverse-surface: "#0A0A0A"
    inverse-on-surface: "#FFFFFF"
    scrim: "#0A0A0A"
  dark:
    primary: "#FFFFFF"
    on-primary: "#0A0A0A"
    primary-container: "#1F1F1F"
    on-primary-container: "#FFFFFF"
    secondary: "#9E9E9E"
    on-secondary: "#0A0A0A"
    secondary-container: "#242424"
    on-secondary-container: "#FFFFFF"
    background: "#0A0A0A"
    on-background: "#FFFFFF"
    surface: "#0A0A0A"
    surface-dim: "#0A0A0A"
    surface-bright: "#1A1A1A"
    surface-container-lowest: "#0A0A0A"
    surface-container-low: "#121212"
    surface-container: "#181818"
    surface-container-high: "#222222"
    surface-container-highest: "#2C2C2C"
    on-surface: "#FFFFFF"
    on-surface-variant: "#9E9E9E"
    outline: "#757575"
    outline-variant: "#2E2E2E"
    inverse-surface: "#FFFFFF"
    inverse-on-surface: "#0A0A0A"
    scrim: "#000000"
```

## Typography

**Space Grotesk** handles display numerals, headings, and body copy; **IBM Plex Mono** handles tabular metadata, timestamps, presets, and right-aligned settings values. Clock and timer digits are `88px` Light (`300`) on a single line.

```yaml
typography:
  display-clock:
    fontFamily: "Space Grotesk"
    fontSize: 88px
    fontWeight: 300
    lineHeight: 92px
    letterSpacing: -3px
  display-clock-mobile:
    fontFamily: "Space Grotesk"
    fontSize: 32px
    fontWeight: 300
    lineHeight: 36px
    letterSpacing: -0.5px
  headline-lg:
    fontFamily: "Space Grotesk"
    fontSize: 24px
    fontWeight: 500
    lineHeight: 30px
    letterSpacing: -0.5px
  title-lg:
    fontFamily: "Space Grotesk"
    fontSize: 18px
    fontWeight: 500
    lineHeight: 24px
  title-md:
    fontFamily: "Space Grotesk"
    fontSize: 16px
    fontWeight: 500
    lineHeight: 22px
  body-lg:
    fontFamily: "Space Grotesk"
    fontSize: 16px
    fontWeight: 400
    lineHeight: 24px
  body-md:
    fontFamily: "Space Grotesk"
    fontSize: 14px
    fontWeight: 400
    lineHeight: 20px
  label-lg:
    fontFamily: "IBM Plex Mono"
    fontSize: 13px
    fontWeight: 500
    lineHeight: 18px
  label-md:
    fontFamily: "IBM Plex Mono"
    fontSize: 12px
    fontWeight: 400
    lineHeight: 16px
  label-sm:
    fontFamily: "IBM Plex Mono"
    fontSize: 11px
    fontWeight: 400
    lineHeight: 14px
```

## Layout & Spacing

Every mobile screen uses a uniform single-column layout with `24px` left/right margins and `24px–32px` between sections.

```yaml
spacing:
  gutter-xs: 4px
  gutter-sm: 8px
  gutter-md: 16px
  gutter-lg: 24px
  gutter-xl: 32px
  section: 40px
  page-margin: 24px
```

## Elevation & Depth

Strictly flat with zero shadows, glows, or gradients. Hierarchy is established by matte ground (`#F4F4F4`), crisp `#FFFFFF` flat cards with `1px solid #D4D4D4` borders, `#E8E8E8` recessed controls, and `#0A0A0A` carbon-black primary actions.

## Shapes

Precision-cut `6px` corners for cards, buttons, inputs, and modals, with `9999px` reserved for pills and toggle tracks.

```yaml
rounded:
  sm: 4px
  DEFAULT: 6px
  md: 6px
  lg: 10px
  full: 9999px
```

## Motion & Micro-interaction

Crisp mechanical transitions with zero bounce.

```yaml
motion:
  state-change:
    duration: 120ms
    delay: 0ms
    timingFunction: ease-out
  surface-enter:
    duration: 200ms
    delay: 0ms
    timingFunction: cubic-bezier(0.2, 0, 0, 1)
  surface-exit:
    duration: 150ms
    delay: 0ms
    timingFunction: cubic-bezier(0.3, 0, 1, 1)
```

## Voice & Content Strategy

Concise, calm, sentence-case UI labels paired with uppercase `IBM Plex Mono` section headers and tabular values.

## Components

- [Button](components/button.html) — `button-primary`, `button-icon`, `button-with-icon`
- [Input Field](components/input-field.html) — `input-field-text`, `input-field-icon`
- [List](components/list.html) — `list-single`, `list-two-line`, `list-leading-icon`, `list-trailing-action`, `list-interactive`, `list-interactive-2`
- [Tabs](components/tabs.html) — `tabs-horizontal`, `tabs-with-icon`
- [Toggle](components/toggle.html) — `toggle-standard`, `toggle-label`, `toggle-description`
- [Stepper](components/stepper.html) — `stepper-standard`, `stepper-invalid`
- [Modal](components/modal.html) — `modal-standard`, `modal-alert`, `modal-drawer`

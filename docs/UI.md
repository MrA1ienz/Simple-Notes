# UI — style guide (shared by FocusLauncher and SimpleNotes)

Every screen must follow this. Screens designed in Google Stitch are saved in `docs/ui/` as reference pictures.
**Stitch's exported HTML code is NOT used.** Rebuild each screen in Jetpack Compose to match the picture and this guide.

## 1. Feeling
Calm, quiet and premium. **Pure monochrome: no colour anywhere** (only black, white and greys).
Nothing should pull attention. Lots of empty space. Flat, with no gradients, no glows and no busy shadows.

## 2. Colours per theme
| Role | AMOLED (default) | Dark | Light |
|---|---|---|---|
| Background | `#000000` | `#121212` | `#FFFFFF` |
| Panel (dock, search box, preset buttons, cards) | `#121212` | `#1E1E1E` | `#F2F2F2` |
| Raised panel (pop-ups, pressed state) | `#1C1C1C` | `#2A2A2A` | `#E6E6E6` |
| Hairline border | `#262626` | `#333333` | `#DADADA` |
| Main text | `#F5F5F5` | `#EDEDED` | `#111111` |
| Secondary text | `#9E9E9E` | `#A0A0A0` | `#666666` |
| Faint / disabled | `#5C5C5C` | `#5C5C5C` | `#B0B0B0` |
| Primary button | fill `#F5F5F5`, text `#000000` | fill `#EDEDED`, text `#121212` | fill `#111111`, text `#FFFFFF` |

- Backgrounds are always **one solid colour**.
- On AMOLED nothing can be darker than pure black, so panels are **separated** by the slightly lighter panel colour **plus a 1dp hairline border**. This satisfies the SPEC's "darker or separated" rule.
- Warnings, blocks and delete confirmations use **wording and bold text, never red**.

## 3. Type
- Font: **Inter** (bundled in the app, so it works offline).
- **Clock:** Inter **Light (300)**, about 96sp, with tabular (even-width) numbers. Never shrink it on a phone screen. The date goes below in 15sp Regular, secondary colour.
- **Timer digits:** Inter **Light (300)**, about 64sp, tabular. Screen-time total stays Inter Thin.
- Screen titles: Inter Medium, 22sp.
- Body / note text: Inter Regular, 16sp, line height 1.5.
- Small labels: Inter Medium, 12sp, letter-spacing +0.5, secondary colour. UPPERCASE only for section labels.

## 4. Shapes and spacing
- Spacing grid: **8dp**. Screen side padding: **24dp**.
- Corners: dock panel 24dp · cards and search box 16dp · buttons 14dp · preset chips and pills fully rounded.
- App icons: **48dp, greyscale** (desaturated real app icons), with no labels on the Tab 1 dock.
- **Search results (Tab 2):** a grid of tiles, 4 per row, each tile = 56dp greyscale icon with the app name centred under it (one line, cut off with …). The **first result is highlighted** (panel #121212 + 1dp border + 16dp corners) and opens when the keyboard's Enter/Search key is pressed. No list rows.
- UI icons: thin outline style (Material Symbols Outlined, weight 300), 24dp.
- Touch targets at least 48dp.

## 5. Recurring parts
- **Dock (Tab 1):** one rounded panel at the bottom holding exactly 4 greyscale icons, evenly spaced.
- **Screen-time pill:** a small pill top-right, e.g. "2h 14m", that can be tapped.
- **Pop-up:** raised panel, 24dp corners, centred, background dimmed to 60% black.
- **Timer ring:** a thin 3dp circle. The track is the hairline colour and the progress is the main text colour.
- **Block state:** the widget area becomes the custom message in large Light 28sp text, centred, with a small outline lock icon above it.
- **Lists in Notes:** numbers/bullets in secondary colour, text in main colour.

## 6. Motion
Minimal and quiet. No bounce, no confetti, no attention-grabbing animation. Numbers live ONCE in the theme file (`Motion` in `ui/theme/Theme.kt`); never hard-code a duration elsewhere.
- **Duration:** 200 ms for everything. **Easing:** one curve, `CubicBezierEasing(0.2, 0, 0, 1)`.
- **Screen changes (B1, B2, B4, Settings):** short slide (1/8 of the screen) + fade; going back slides the other way.
- **Dialogs (action panel, rename, delete, B1 questions):** dim and panel fade in while the panel rises 8 dp; on dismiss the same in reverse. Touches are ignored while one is leaving.
- **Press feedback:** buttons, icon buttons, note cards, the + button, pills and dialog actions shrink to 97% while pressed and return on release (`Modifier.pressable`). No ripples anywhere.
- **Never animated:** the note text field and typing, anything that must react at once. No staggered or entrance animations on lists.
- **"Remove animations" (Android, animator scale 0):** no motion at all. Screens and dialogs switch instantly; pressed items only dim briefly.

## 7. Saved Stitch screens (`docs/ui/`)
Save each approved screen as a PNG with these names, so the AI can find them:
- Launcher: `L01-home.png` `L02-search.png` `L03-time-popup.png` `L04-cooldown.png` `L05-timer-idle.png` `L06-timer-running.png` `L07-home-blocked.png` `L08-screentime.png` `L09-settings.png` `L10-blocker-settings.png` `L11-app-picker.png`
- Notes: `N01-write.png` `N02-write-list.png` `N03-browse.png` `N04-browse-menu.png` `N05-read.png` `N06-settings.png`
- Optional: Stitch's `DESIGN.md` export, saved as `docs/ui/stitch-DESIGN.md` (reference only. This file, UI.md, wins any disagreement).

## Styles
Settings → Style switches the look (saved, applies at once).
- **Classic** (default) = the look described above.
- **Polished** = same look with one 16dp radius for cards and buttons, 48dp tall pills and buttons.

**Style: Minimal** — values read from `refrence/Design/minimal/` + its design system: no cards/fills/borders anywhere (`panel`/`raised` = background), dividers 12% white `#1F1F1F` 1dp, Inter body 17sp (noteText), list rows are plain lines (title one line + preview one line, grey) under sentence-case date labels (`Today` — the app's own date wording, not the mock's `Dec 3 2026`), Named/Quick are plain text tabs (selected white), settings gear stays a plain icon top-right, add-note is a thin plain `+` at bottom centre (no filled circle), write screen has no boxes and one full-width 56dp white pill `Save`, list-mode toggle is a plain `List` text (active = white Medium), read actions are plain text `Back` / `Edit` / `Share`, long-press menu is an open sheet (no box), settings panels have no box — rows split by hairlines. Kept from Classic on purpose: the reference's separate `Numbers`/`Bullets` write toggles would change the saved list-style setting (behaviour), so the existing single list-mode toggle stays.

**Style: Mono** — same layout, platform monospace (JetBrains Mono not bundled; no new files/deps), square corners, `#333333` 1dp lines, `[ named ]` selected tab, `[*]` gear, `-- Today --` headers, `title - preview` single lines, `[ + ]`, `<-` back, `[ list ]`, `[ save ]`, `[ back ] [ edit ] [ share ]`, `> Rename` first menu item.


## Style: Supreme

**The idea (one):** weight contrast. Every screen is read as heavy against light: headings and labels are Inter Medium (500) and larger, all running text is Inter Light (300). Nothing else is added: no fills, no borders, no cards.

**Tokens**
| Token | Value | Why |
|---|---|---|
| font | Inter (bundled Light/Regular/Medium) | no new files or dependencies |
| note text | Light 300, 18sp, line height 1.5 | the light half of the contrast; 18sp keeps Light readable |
| headlineMedium / titleLarge / titleMedium | Medium, 28 / 24 / 20sp (Classic 22 / 20 / 18) | the heavy half; size gap makes hierarchy without colour |
| bodyLarge / bodyMedium | Light 300 | list lines, settings labels read as quiet text |
| labels, buttons | Medium 500 (unchanged) | actions stay the heaviest thing on screen |
| layout | open: no panels, no borders (same as Minimal tokens: panelFilled=false, TEXT list, LINE dividers) | same layouts and behaviour |
| divider colour (AMOLED) | #2E2E2E hairline | a rule, not decoration; Dark/Light keep the theme hairline |
| corners | 0 dp, square filled Save (48 dp tall) | a block of weight to match the heavy type |
| colours | theme colours only (black/white/grey) | works in AMOLED/Dark/Light, contrast unchanged (text 16-19:1) |
| motion | same tokens: 200 ms, one easing, none when system animations are off | |

**Reasons:** Minimal already owns "typography only" (Inter Regular/Light digits + pill) and Mono owns "terminal". Supreme differs by *weight*, not by shape: the same layout reads differently because Light and Medium are far apart. Settings -> Style shows the five styles in two short rows (3 + 2) so labels never squeeze or wrap at font scale 1.3.

**Not verified on screen:** no emulator or phone was available (E-STYLE-01); verified by build, tests and token review only.

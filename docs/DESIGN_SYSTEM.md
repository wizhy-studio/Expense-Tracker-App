# Design System — Wizhy Expense

Inspired by the **Sleek Expense Tracker** dark-mode fintech aesthetic, adapted into an original **Wizhy Studio** Material 3 design system.

## 1. Visual Direction
- **Dark-first OLED/Charcoal aesthetic** (initial default), with full **Light** and **Follow System** theme support.
- High-contrast typography, generous rounded surfaces, subtle hairline borders, and restrained electric-blue glow accents on hero balance cards.
- Strictly avoids cluttered gradients or decorative noise.

## 2. Semantic Color Tokens

### Dark Theme (Default)
| Token | Hex | Usage |
|---|---|---|
| `BackgroundPrimary` | `#0A0D14` | Main screen canvas |
| `SurfaceCard` | `#121722` | Standard cards, list containers |
| `SurfaceElevated` | `#1A2130` | Sheets, dialogs, elevated controls |
| `BorderSubtle` | `#242D3F` | 1dp card outlines & dividers |
| `AccentPrimary` | `#2979FF` | Electric blue primary CTAs, active nav, focus |
| `AccentGlow` | `#2979FF` (18% alpha) | Subtle hero card glow |
| `IncomeMint` | `#00E676` | Income amounts, positive trends |
| `ExpenseCoral` | `#FF5252` | Expense amounts, over-budget alerts |
| `WarningAmber` | `#FFB300` | 75%–90% budget threshold warnings |
| `TransferCyan` | `#00B0FF` | Transfer indicators |
| `TextPrimary` | `#F4F7FC` | Primary headings & amounts |
| `TextSecondary` | `#94A3B8` | Labels, timestamps, subtitles |

### Light Theme
| Token | Hex | Usage |
|---|---|---|
| `BackgroundPrimary` | `#F6F8FC` | Main screen canvas |
| `SurfaceCard` | `#FFFFFF` | Standard cards |
| `SurfaceElevated` | `#EEF2F8` | Sheets, chips, secondary surfaces |
| `BorderSubtle` | `#DCE3EE` | 1dp card outlines & dividers |
| `AccentPrimary` | `#1565C0` | Accessible blue on light surfaces |
| `IncomeMint` | `#008947` | High-contrast green for income |
| `ExpenseCoral` | `#D32F2F` | High-contrast red for expenses |
| `WarningAmber` | `#E65100` | High-contrast amber warning |
| `TextPrimary` | `#0F172A` | Primary text |
| `TextSecondary` | `#475569` | Secondary text |

## 3. Typography, Spacing & Shape Tokens
- **Typography:** Material 3 scale with tabular numerals (`fontFeatureSettings = "tnum"`) for all monetary amounts so columns align cleanly.
- **Spacing Scale:** `4dp` (`xs`), `8dp` (`sm`), `12dp` (`md`), `16dp` (`lg`), `24dp` (`xl`), `32dp` (`2xl`).
- **Corner Radii:** `12dp` (chips/buttons), `16dp` (transaction rows/inputs), `24dp` (hero cards/bottom sheets).
- **Accessibility:** Minimum `48dp x 48dp` touch targets, TalkBack `contentDescription` on all icon buttons/charts, and full support for system font scaling.

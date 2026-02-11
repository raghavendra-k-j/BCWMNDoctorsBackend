# Email Template Master Style Guide
### Hospital & Clinic Management System

> This document serves as the single source of truth for all outgoing email communications — including appointment booking, OTP, account notifications, reminders, and system alerts. All email templates must strictly follow these guidelines to maintain visual consistency across the platform.

---

## 1. Color System

> **Core Principle — Every background color must have an explicitly defined foreground (text/icon) color. The AI model must never assume a foreground color. Always use the paired foreground defined in this section.**

---

### 1.1 Primary Colors
Used in headers, primary CTA buttons, links, and key brand elements.
Tailwind reference: `blue-500 / blue-600 / blue-50`

| Token | Name | Hex | Tailwind Ref | Foreground Color | Foreground Hex | Usage |
|---|---|---|---|---|---|---|
| `--color-primary` | Blue | `#3B82F6` | `blue-500` | White | `#FFFFFF` | Header background, primary CTA button background |
| `--color-primary-soft` | Soft Blue | `#EFF6FF` | `blue-50` | Primary Dark | `#1D4ED8` | OTP block background, highlight bands, info sections |
| `--color-primary-dark` | Medium Blue | `#2563EB` | `blue-600` | White | `#FFFFFF` | Button hover state background, strong emphasis areas |

---

### 1.2 Secondary Colors
Used for subheadings, secondary actions, structural blocks, and the footer.
Tailwind reference: `slate-500 / slate-700 / slate-50`

| Token | Name | Hex | Tailwind Ref | Foreground Color | Foreground Hex | Usage |
|---|---|---|---|---|---|---|
| `--color-secondary` | Slate | `#64748B` | `slate-500` | White | `#FFFFFF` | Secondary button background, subheading text on light backgrounds |
| `--color-secondary-soft` | Soft Slate | `#F8FAFC` | `slate-50` | Slate Dark | `#334155` | Card backgrounds, sidebar blocks |
| `--color-secondary-dark` | Slate Dark | `#334155` | `slate-700` | White | `#FFFFFF` | Footer background |

---

### 1.3 Neutral / Tonal Colors
Used for the email body, text hierarchy, dividers, and table backgrounds.

| Token | Name | Hex | Foreground Color | Foreground Hex | Usage |
|---|---|---|---|---|---|
| `--color-neutral-100` | White | `#FFFFFF` | Near Black | `#1A1D23` | Main email body background |
| `--color-neutral-200` | Off White | `#F8F9FA` | Dark Gray | `#343A40` | Table/card backgrounds, action item block background |
| `--color-neutral-300` | Light Gray | `#E9ECEF` | Dark Gray | `#343A40` | Outer email wrapper background, dividers |
| `--color-neutral-400` | Mid Gray | `#CED4DA` | Dark Gray | `#343A40` | Borders, input outlines — not used as a text background |
| `--color-neutral-600` | Body Gray | `#6C757D` | White | `#FFFFFF` | Used as text color on white/light backgrounds only, not as a background |
| `--color-neutral-800` | Dark Gray | `#343A40` | White | `#FFFFFF` | Primary body text color, action item left border, dark badge backgrounds |
| `--color-neutral-900` | Near Black | `#1A1D23` | White | `#FFFFFF` | Heading text color — not used as a background in emails |

> **Note on neutrals:** `--color-neutral-600`, `--color-neutral-800`, and `--color-neutral-900` are primarily used as **text colors on light backgrounds**, not as backgrounds themselves. If ever used as a background (e.g. a dark badge), the foreground must be `#FFFFFF`.

---

### 1.4 Accent Colors
Used sparingly for badges, pills, and callout icons only — never for large areas.
Tailwind reference: `amber-500 / amber-50 / violet-500 / violet-50`

| Token | Name | Hex | Tailwind Ref | Foreground Color | Foreground Hex | Usage |
|---|---|---|---|---|---|---|
| `--color-accent-amber` | Amber | `#F59E0B` | `amber-500` | Near Black | `#1A1D23` | Badge background, icon color — amber is mid-tone, requires dark text |
| `--color-accent-amber-soft` | Soft Amber | `#FFFBEB` | `amber-50` | Amber Dark | `#B45309` | Accent pill/badge background |
| `--color-accent-violet` | Violet | `#8B5CF6` | `violet-500` | White | `#FFFFFF` | Special notice background, footer accent links |
| `--color-accent-violet-soft` | Soft Violet | `#F5F3FF` | `violet-50` | Violet Dark | `#5B21B6` | Special notice block background |

---

### 1.5 Semantic Colors
Used to communicate status, outcomes, and urgency across all template types.
Tailwind reference: `green-500 / amber-500 / red-500 / sky-500` with their `-50` soft backgrounds.

Each semantic color has two states — **solid** (used for left border, icon, and badge) and **soft** (used as the block background fill). Each state has its own foreground.

#### Success
| State | Token | Hex | Tailwind Ref | Foreground | Foreground Hex |
|---|---|---|---|---|---|
| Solid | `--color-success` | `#22C55E` | `green-500` | White | `#FFFFFF` |
| Soft | `--color-success-soft` | `#F0FDF4` | `green-50` | Green Dark | `#15803D` |

#### Warning
| State | Token | Hex | Tailwind Ref | Foreground | Foreground Hex |
|---|---|---|---|---|---|
| Solid | `--color-warning` | `#F59E0B` | `amber-500` | Near Black | `#1A1D23` |
| Soft | `--color-warning-soft` | `#FFFBEB` | `amber-50` | Amber Dark | `#B45309` |

#### Danger
| State | Token | Hex | Tailwind Ref | Foreground | Foreground Hex |
|---|---|---|---|---|---|
| Solid | `--color-danger` | `#EF4444` | `red-500` | White | `#FFFFFF` |
| Soft | `--color-danger-soft` | `#FEF2F2` | `red-50` | Red Dark | `#B91C1C` |

#### Info
| State | Token | Hex | Tailwind Ref | Foreground | Foreground Hex |
|---|---|---|---|---|---|
| Solid | `--color-info` | `#0EA5E9` | `sky-500` | White | `#FFFFFF` |
| Soft | `--color-info-soft` | `#F0F9FF` | `sky-50` | Sky Dark | `#0369A1` |

> **Note:** Info uses `sky-500` instead of `blue-500` to remain visually distinct from the primary brand blue. Warning uses `amber-500` which is a mid-brightness color — it requires dark `#1A1D23` text, not white.

**Rule:** Semantic solid colors are used only as left borders and icons. Semantic soft colors are the block background fill. Text inside the block always uses the soft foreground color, not the solid color.

---

### 1.6 Color Pairing Quick Reference

This table is the single reference an AI model or developer must consult before placing any text on any background.

| Background Token | Background Hex | Text / Icon Color | Text Hex |
|---|---|---|---|
| `--color-primary` | `#3B82F6` | White | `#FFFFFF` |
| `--color-primary-soft` | `#EFF6FF` | `--color-primary-dark` | `#1D4ED8` |
| `--color-primary-dark` | `#2563EB` | White | `#FFFFFF` |
| `--color-secondary` | `#64748B` | White | `#FFFFFF` |
| `--color-secondary-soft` | `#F8FAFC` | `--color-secondary-dark` | `#334155` |
| `--color-secondary-dark` | `#334155` | White | `#FFFFFF` |
| `--color-neutral-100` | `#FFFFFF` | `--color-neutral-900` | `#1A1D23` |
| `--color-neutral-200` | `#F8F9FA` | `--color-neutral-800` | `#343A40` |
| `--color-neutral-300` | `#E9ECEF` | `--color-neutral-800` | `#343A40` |
| `--color-success` (solid) | `#22C55E` | White | `#FFFFFF` |
| `--color-success-soft` | `#F0FDF4` | Green Dark | `#15803D` |
| `--color-warning` (solid) | `#F59E0B` | Near Black | `#1A1D23` |
| `--color-warning-soft` | `#FFFBEB` | Amber Dark | `#B45309` |
| `--color-danger` (solid) | `#EF4444` | White | `#FFFFFF` |
| `--color-danger-soft` | `#FEF2F2` | Red Dark | `#B91C1C` |
| `--color-info` (solid) | `#0EA5E9` | White | `#FFFFFF` |
| `--color-info-soft` | `#F0F9FF` | Sky Dark | `#0369A1` |
| `--color-accent-amber` | `#F59E0B` | Near Black | `#1A1D23` |
| `--color-accent-amber-soft` | `#FFFBEB` | Amber Dark | `#B45309` |
| `--color-accent-violet` | `#8B5CF6` | White | `#FFFFFF` |
| `--color-accent-violet-soft` | `#F5F3FF` | Violet Dark | `#5B21B6` |



---

## 2. Typography

| Role | Font | Weight | Size | Color Token |
|---|---|---|---|---|
| Email Title / H1 | Arial, sans-serif | 700 | 22px | `--color-neutral-900` |
| Section Heading / H2 | Arial, sans-serif | 600 | 18px | `--color-neutral-900` |
| Sub Heading / H3 | Arial, sans-serif | 600 | 15px | `--color-secondary` |
| Body Text | Arial, sans-serif | 400 | 14px | `--color-neutral-800` |
| Secondary Text / Caption | Arial, sans-serif | 400 | 12px | `--color-neutral-600` |
| CTA Button — Primary / Danger | Arial, sans-serif | 700 | 14px | `#FFFFFF` (white — on dark solid background) |
| CTA Button — Secondary / Ghost | Arial, sans-serif | 700 | 14px | `--color-primary` or `--color-neutral-800` (matches border color) |
| Footer Text | Arial, sans-serif | 400 | 11px | `--color-neutral-600` |

**Rule:** Use Arial as the primary font stack to guarantee rendering across all email clients. Do not use web fonts or Google Fonts.

---

## 3. Shape & Corner Rule

> **All elements must use sharp, square corners. Border radius is `0px` everywhere — no exceptions. This includes the email card, header, buttons, alert boxes, tables, OTP blocks, badges, and the footer. This gives the template a formal, clinical, and structured appearance consistent with a hospital management system.**

---

## 4. Layout & Structural Specifications

### 4.1 Email Wrapper
- Outer wrapper background: `--color-neutral-300` (`#E9ECEF`)
- The email card must be horizontally centered within the wrapper
- Max width: `600px`
- Border: `1px solid #DEE2E6`
- Border radius: `0px` — sharp corners
- Box shadow: `0 2px 10px rgba(0, 0, 0, 0.07)`
- Background: `--color-neutral-100` (`#FFFFFF`)

### 4.2 Header Block
- Background: `--color-primary` (`#3B82F6`)
- Height: Minimum `48px`
- Padding: `12px 20px`
- Contains: Logo (left-aligned) + optional tagline (right-aligned) OR logo centered
- Logo must be white/inverted version on the primary blue header background
- Do not place any body content in the header block

### 4.3 Content Area
- Background: `#FFFFFF`
- Padding: `24px 28px`
- All text left-aligned
- Greeting line (`Dear [Name],`) must always be the first text element after the header
- Spacing between sections: `16px` margin — do not add excessive whitespace

### 4.4 Semantic Alert Box (for status notifications)
- Border radius: `0px`
- **Left border: `4px solid [semantic color — solid variant]`** — this is the primary visual signal of the alert type
- Background fill: soft version of the semantic color
- Padding: `12px 16px`
- Icon (optional): 14px icon matching the solid semantic color, placed left of the text
- This block must be used for every status message — confirmed, cancelled, warning, info

### 4.5 Action Item Block
Used whenever the email requires the user to take an action (e.g. verify OTP, confirm appointment, reset password, pay a bill).
- Border radius: `0px`
- **Left border: `4px solid --color-neutral-800`** — a strong dark neutral border signals that user action is required
- Background: `--color-neutral-200` (`#F8F9FA`)
- Padding: `12px 16px`
- Label: 12px, `--color-neutral-600`, uppercase, letter-spacing `0.5px` — e.g. `ACTION REQUIRED`
- Body text: 14px, `--color-neutral-800`

> **Left Border Rule — Summary:** Every block that communicates a status or requires attention must have a left border. The border color maps as follows:
> - Success action or confirmation → `--color-success` (`#22C55E`)
> - Warning or pending → `--color-warning` (`#F59E0B`)
> - Danger or cancellation → `--color-danger` (`#EF4444`)
> - Information or reminder → `--color-info` (`#0EA5E9`)
> - Neutral action required → `--color-neutral-800` (`#343A40`)

### 4.6 Detail / Data Table (for appointment info, booking details)
- Background: `--color-neutral-200` (`#F8F9FA`)
- Border: `1px solid --color-neutral-300`
- Border radius: `0px`
- Cell padding: `8px 14px`
- Label column: 11px, `--color-neutral-600`, uppercase, letter-spacing `0.5px`
- Value column: 14px, `--color-neutral-800`, font-weight `600`
- Row divider: `1px solid --color-neutral-300`

### 4.7 CTA Button
- Primary CTA: Background `--color-primary` (`#3B82F6`), text `#FFFFFF`, border-radius `0px`, padding `8px 20px`
- Secondary CTA: Background `#FFFFFF`, border `2px solid --color-primary` (`#3B82F6`), text `--color-primary` (`#3B82F6`), border-radius `0px`, padding `7px 20px`
- Danger CTA (e.g. Cancel Appointment): Background `--color-danger` (`#EF4444`), text `#FFFFFF`, border-radius `0px`, padding `8px 20px`
- Ghost / Neutral CTA (e.g. View Details): Background `--color-neutral-200` (`#F8F9FA`), border `1px solid --color-neutral-400` (`#CED4DA`), text `--color-neutral-800` (`#343A40`), border-radius `0px`, padding `8px 20px`
- Minimum width: `120px`

> **Button Text Color Rule:** Button text color is always determined by the button background — never by the brand color alone.
> - Dark/solid background (primary blue, danger red) → always use `#FFFFFF` white text
> - Light/outline background (secondary, ghost) → always use the border color or a dark neutral as text color
> - Never place blue text on a blue background or red text on a red background
- Centered, placed on its own row with `12px` margin above and below
- Never use more than 2 buttons in one email
- OTP and PIN codes must be displayed in a styled block — not as a button

### 4.8 OTP / Code Block
- Background: `--color-primary-soft` (`#EFF6FF`)
- Border: `1px solid --color-primary`
- **Left border: `4px solid --color-primary`** — consistent with the left border treatment
- Border radius: `0px`
- Padding: `14px 16px`
- Code font size: `30px`, font-weight `700`, color `--color-primary-dark`, letter-spacing `8px`, centered
- Expiry note below the code: 12px, `--color-neutral-600`

### 4.9 Divider
- `1px solid --color-neutral-300`
- Margin: `16px 0`

### 4.10 Footer Block
- Background: `--color-secondary-dark` (`#334155`)
- Padding: `12px 20px`
- Text color: `#FFFFFF` at 70% opacity for body, 100% for links
- Contains: Hospital/Clinic name, contact info, unsubscribe link, legal disclaimer
- Font size: `11px`
- All footer links must be underlined

---

## 5. Template Types & Their Semantic Color Mapping

| Template | Semantic Color | Alert Type |
|---|---|---|
| Appointment Confirmed | `--color-success` | Success |
| Appointment Reminder | `--color-info` | Info |
| Appointment Rescheduled | `--color-warning` | Warning |
| Appointment Cancelled | `--color-danger` | Danger |
| OTP Verification | `--color-info` | Info (use OTP block, not alert box) |
| Account Created | `--color-success` | Success |
| Password Reset | `--color-warning` | Warning |
| Test / Lab Results Ready | `--color-info` | Info |
| Payment Confirmation | `--color-success` | Success |
| Payment Failed | `--color-danger` | Danger |
| System Notification | `--color-info` | Info |

---

## 6. Content Structure Rules

Every email must follow this exact block order:

```
1.  Header Block        — Logo, brand identity
2.  Greeting            — "Dear [Patient/User Name],"
3.  Purpose Statement   — One short paragraph: what this email is about
4.  Semantic Alert Box  — Status summary (success / warning / danger / info)
5.  Action Item Block   — Only if the user must take an action (left dark border)
6.  Detail Table        — Appointment/booking/account details (if applicable)
7.  OTP Block           — Only for OTP emails (replaces detail table)
8.  Body Copy           — Additional instructions, notes, or context
9.  CTA Button          — Primary action button (if applicable)
10. Divider
11. Support Note        — "If you have questions, contact us at [email/phone]"
12. Footer Block        — Branding, legal, links
```

---

## 7. Tone & Writing Guidelines

- **Formal and clinical.** Avoid casual language, slang, or emojis.
- **Short and scannable.** No paragraph should exceed 3 sentences.
- **Patient-first language.** Address the user directly ("Your appointment", "You have").
- **Action clarity.** If an action is required, state it clearly in one sentence before the CTA button.
- **No marketing language.** These are transactional emails — avoid promotional tone.

---

## 8. Strict Do's and Don'ts

### Do's
- Always use white email body background
- Always use the semantic alert box to communicate status
- Always use the left border treatment on every alert, action, and OTP block
- Always include the hospital/clinic name and contact in the footer
- Always state OTP expiry time clearly
- Always keep the email between 400–600 words maximum
- Always refer to Section 1.6 Color Pairing Quick Reference before assigning any text or icon color

### Don'ts
- Do not use rounded corners anywhere — `border-radius` must always be `0px`
- Do not use gradients anywhere in the template
- Do not add excessive padding or whitespace — keep spacing compact and purposeful
- Do not use more than 2 font sizes in the body content area
- Do not use color fills other than the defined color tokens
- Do not include more than one primary CTA button per email
- Do not embed images other than the logo — use icon fonts or Unicode symbols if needed
- Do not use red color in any context other than the danger/cancel semantic
- Do not use all-caps for body text (only permitted for table labels and action item labels)
- Do not use the same text color across all button types — text color must always contrast against the button's own background
- Do not place any text on a background without consulting the Color Pairing Quick Reference in Section 1.6 — every background has one correct foreground, never guess

---

## 9. Responsive Behavior Notes

- All templates must be designed at `600px` max width
- On screens below `480px`, padding reduces to `12px 14px`
- CTA button becomes full-width on mobile
- Detail table stacks vertically (label above value) on mobile
- Font sizes remain unchanged on mobile — do not reduce below 12px
- Left border treatment on all blocks must be preserved on mobile

---

*Version 1.3 — This style guide governs all email communications for the hospital and clinic management platform. Any new template must be validated against this guide before deployment.*
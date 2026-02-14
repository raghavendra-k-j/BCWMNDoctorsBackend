# Email Template Master Style Guide
### Hospital & Clinic Management System

> This document serves as the single source of truth for all outgoing email communications — including appointment booking, OTP, account notifications, reminders, and system alerts. All email templates must strictly follow these guidelines to maintain visual consistency across the platform.

---

## 1. Color System

> **Core Principle — Every background color must have an explicitly defined foreground (text/icon) color. The AI model must never assume a foreground color. Always use the paired foreground defined in this section.**

---

### 1.1 Primary Colors
Used in headers, primary CTA buttons, links, and key brand elements.
Tailwind reference: `blue-600 / blue-700 / blue-50`

| Token | Name | Hex | Tailwind Ref | Foreground Color | Foreground Hex | Usage |
|---|---|---|---|---|---|---|
| `--color-primary` | Royal Blue | `#2563EB` | `blue-600` | White | `#FFFFFF` | Header background, primary CTA button background |
| `--color-primary-soft` | Soft Blue | `#EFF6FF` | `blue-50` | Royal Blue | `#2563EB` | OTP block background, highlight bands, info sections |
| `--color-primary-dark` | Deep Blue | `#1D4ED8` | `blue-700` | White | `#FFFFFF` | Button hover state background, strong emphasis areas |

---

### 1.2 Secondary Colors
Used for subheadings, secondary actions, structural blocks, and supporting elements.
Tailwind reference: `indigo-500 / indigo-600 / indigo-50`

| Token | Name | Hex | Tailwind Ref | Foreground Color | Foreground Hex | Usage |
|---|---|---|---|---|---|---|
| `--color-secondary` | Indigo | `#6366F1` | `indigo-500` | White | `#FFFFFF` | Secondary button background, accent links |
| `--color-secondary-soft` | Soft Indigo | `#EEF2FF` | `indigo-50` | Indigo Dark | `#4338CA` | Card backgrounds, sidebar blocks |
| `--color-secondary-dark` | Indigo Dark | `#4338CA` | `indigo-600` | White | `#FFFFFF` | Supporting dark areas, badges |

---

### 1.3 Surface & Panel Colors
Clean, modern surfaces with subtle warmth instead of pure grays.
Tailwind reference: `blue-gray` / `warm-gray` palette

| Token | Name | Hex | Foreground Color | Foreground Hex | Usage |
|---|---|---|---|---|---|
| `--color-surface-primary` | White | `#FFFFFF` | Near Black | `#0F172A` | Main email body background |
| `--color-surface-secondary` | Cool White | `#F8FAFC` | Slate Dark | `#334155` | Table/card backgrounds, elevated panels |
| `--color-surface-tertiary` | Light Slate | `#F1F5F9` | Slate | `#475569` | Action item blocks, alternate backgrounds |
| `--color-border-light` | Border Gray | `#E2E8F0` | Slate | `#475569` | Dividers, card borders |
| `--color-border-medium` | Border Slate | `#CBD5E1` | Slate | `#475569` | Input borders, stronger dividers |

---

### 1.4 Text Hierarchy Colors
Rich, readable text colors with proper contrast.

| Token | Name | Hex | Usage |
|---|---|---|---|
| `--color-text-primary` | Near Black | `#0F172A` | Primary body text, headings on white |
| `--color-text-secondary` | Slate | `#475569` | Secondary text, captions, labels |
| `--color-text-tertiary` | Light Slate | `#64748B` | Tertiary text, footnotes, timestamps |
| `--color-text-inverse` | White | `#FFFFFF` | Text on dark backgrounds |

---

### 1.5 Accent Colors
Used sparingly for badges, pills, and callout icons — never for large areas.
Tailwind reference: `emerald-500 / violet-500`

| Token | Name | Hex | Tailwind Ref | Foreground Color | Foreground Hex | Usage |
|---|---|---|---|---|---|---|
| `--color-accent-emerald` | Emerald | `#10B981` | `emerald-500` | White | `#FFFFFF` | Medical/health accent badges, "Verified" badges |
| `--color-accent-emerald-soft` | Soft Emerald | `#ECFDF5` | `emerald-50` | Emerald Dark | `#047857` | Emerald accent pill background |
| `--color-accent-violet` | Violet | `#8B5CF6` | `violet-500` | White | `#FFFFFF` | Premium badges, special notices |
| `--color-accent-violet-soft` | Soft Violet | `#F5F3FF` | `violet-50` | Violet Dark | `#6D28D9` | Violet accent block background |

---

### 1.6 Semantic Colors
Used to communicate status, outcomes, and urgency across all template types.
Tailwind reference: `emerald-500 / amber-500 / rose-500 / sky-500` with their `-50` soft backgrounds.

Each semantic color has two states — **solid** (used for left border, icon, and badge) and **soft** (used as the block background fill). Each state has its own foreground.

#### Success
| State | Token | Hex | Tailwind Ref | Foreground | Foreground Hex |
|---|---|---|---|---|---|
| Solid | `--color-success` | `#10B981` | `emerald-500` | White | `#FFFFFF` |
| Soft | `--color-success-soft` | `#ECFDF5` | `emerald-50` | Emerald Dark | `#047857` |

#### Warning
| State | Token | Hex | Tailwind Ref | Foreground | Foreground Hex |
|---|---|---|---|---|---|
| Solid | `--color-warning` | `#F59E0B` | `amber-500` | Near Black | `#0F172A` |
| Soft | `--color-warning-soft` | `#FFFBEB` | `amber-50` | Amber Dark | `#D97706` |

#### Danger
| State | Token | Hex | Tailwind Ref | Foreground | Foreground Hex |
|---|---|---|---|---|---|
| Solid | `--color-danger` | `#F43F5E` | `rose-500` | White | `#FFFFFF` |
| Soft | `--color-danger-soft` | `#FFF1F2` | `rose-50` | Rose Dark | `#BE123C` |

#### Info
| State | Token | Hex | Tailwind Ref | Foreground | Foreground Hex |
|---|---|---|---|---|---|
| Solid | `--color-info` | `#0EA5E9` | `sky-500` | White | `#FFFFFF` |
| Soft | `--color-info-soft` | `#F0F9FF` | `sky-50` | Sky Dark | `#0369A1` |

> **Note:** Success uses `emerald-500` instead of plain green for a more modern, fresh medical aesthetic. Danger uses `rose-500` instead of pure red for a softer, less aggressive appearance. Info uses `sky-500` to remain visually distinct from the primary blue.

**Rule:** Semantic solid colors are used only as left borders and icons. Semantic soft colors are the block background fill. Text inside the block always uses the soft foreground color, not the solid color.

---

### 1.7 Color Pairing Quick Reference

This table is the single reference an AI model or developer must consult before placing any text on any background.

| Background Token | Background Hex | Text / Icon Color | Text Hex |
|---|---|---|---|
| `--color-primary` | `#2563EB` | White | `#FFFFFF` |
| `--color-primary-soft` | `#EFF6FF` | `--color-primary` | `#2563EB` |
| `--color-primary-dark` | `#1D4ED8` | White | `#FFFFFF` |
| `--color-secondary` | `#6366F1` | White | `#FFFFFF` |
| `--color-secondary-soft` | `#EEF2FF` | `--color-secondary-dark` | `#4338CA` |
| `--color-secondary-dark` | `#4338CA` | White | `#FFFFFF` |
| `--color-surface-primary` | `#FFFFFF` | `--color-text-primary` | `#0F172A` |
| `--color-surface-secondary` | `#F8FAFC` | `--color-text-primary` | `#334155` |
| `--color-surface-tertiary` | `#F1F5F9` | `--color-text-secondary` | `#475569` |
| `--color-success` (solid) | `#10B981` | White | `#FFFFFF` |
| `--color-success-soft` | `#ECFDF5` | Emerald Dark | `#047857` |
| `--color-warning` (solid) | `#F59E0B` | Near Black | `#0F172A` |
| `--color-warning-soft` | `#FFFBEB` | Amber Dark | `#D97706` |
| `--color-danger` (solid) | `#F43F5E` | White | `#FFFFFF` |
| `--color-danger-soft` | `#FFF1F2` | Rose Dark | `#BE123C` |
| `--color-info` (solid) | `#0EA5E9` | White | `#FFFFFF` |
| `--color-info-soft` | `#F0F9FF` | Sky Dark | `#0369A1` |
| `--color-accent-emerald` | `#10B981` | White | `#FFFFFF` |
| `--color-accent-emerald-soft` | `#ECFDF5` | Emerald Dark | `#047857` |
| `--color-accent-violet` | `#8B5CF6` | White | `#FFFFFF` |
| `--color-accent-violet-soft` | `#F5F3FF` | Violet Dark | `#6D28D9` |



---

## 2. Typography

| Role | Font | Weight | Size | Color Token | Notes |
|---|---|---|---|---|---|
| Header Title (H2) | Arial, sans-serif | 600 | 20px | `--color-text-primary` (`#0F172A`) | Used in email header |
| Section Heading (H3) | Arial, sans-serif | 600 | 16px | `--color-text-primary` (`#0F172A`) | Rarely needed in emails |
| Body Text / Message | Arial, sans-serif | 400 | 14px | `--color-text-secondary` (`#475569`) | Main message paragraphs |
| Highlight Box — Date/Title | Arial, sans-serif | 600 | 16px | `#FFFFFF` | Inside colored content boxes |
| Highlight Box — Time/Subtitle | Arial, sans-serif | 400 | 14px | `#FFFFFF` (opacity 0.9) | Inside colored content boxes |
| Highlight Box — Info Text | Arial, sans-serif | 400 | 13px | `#FFFFFF` | Tertiary info in colored boxes |
| Detail Row — Label | Arial, sans-serif | 400 | 13px | `--color-text-secondary` | Data table labels |
| Detail Row — Value | Arial, sans-serif | 500 | 13px | `--color-text-primary` | Data table values |
| Alert Title | Arial, sans-serif | 600 | 14px | Semantic dark color | Title in alert/info boxes |
| Alert Body | Arial, sans-serif | 400 | 13px | Semantic dark color | Body text in alert/info boxes |
| Button Label | Arial, sans-serif | 600 | 14px | Determined by button background | See Section 4.9 |
| Status Badge | Arial, sans-serif | 600 | 12px | Determined by badge background | See Section 4.4 |
| Note / Help Text | Arial, sans-serif | 400 | 12px | `--color-text-tertiary` (`#64748B`) | Disclaimers, small print |
| Footer Text | Arial, sans-serif | 400 | 13px | `--color-text-secondary` (`#475569`) | Body footer text |
| Facility Name (Footer) | Arial, sans-serif | 600 | 13px | `--color-text-primary` (`#0F172A`) | Emphasized name in footer |

**Font Stack Rule:** Use Arial as the primary font. For maximum compatibility across email clients, use the following fallback stack:
```
font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Arial, sans-serif;
```

**Line Height:** Always use `1.5` for body text and `1.2` for headings.

---

## 3. Shape & Corner Rule

> **Use subtle corner radius for a modern, approachable aesthetic. Most elements have no radius (sharp corners), but key interactive and content blocks use small 4px radius for visual softness. Never use large rounded corners.**

**Border Radius Rules:**
- Email card wrapper: `0px` (sharp)
- Header: `0px` (sharp)
- Footer: `0px` (sharp)
- Alert boxes, info boxes, location boxes: `0px` (sharp — the left border is the visual indicator)
- CTA buttons: `0px` (sharp and formal)
- Content highlight boxes (appointment box, data cards): `0px` (sharp)
- Status badges: `0px` (sharp)
- Detail/data tables: `0px` (sharp)

---

## 4. Layout & Structural Specifications

### 4.1 Email Wrapper
- Outer wrapper background: `--color-border-light` (`#E2E8F0`)
- The email card must be horizontally centered within the wrapper
- Max width: `560px` (optimized for readability)
- Margin: `16px auto`
- Padding: `24px`
- Border: `1px solid --color-border-medium` (`#CBD5E1`)
- Border radius: `0px`
- Background: `--color-surface-primary` (`#FFFFFF`)

### 4.2 Header Block
- Background: transparent (no colored header block)
- Border-bottom: `2px solid --color-primary` (`#2563EB`)
- Padding-bottom: `12px`
- Margin-bottom: `16px`
- Contains: Title (H2) + inline status badge if applicable
- **No full-width colored header** — keep the email body clean and minimal

**Title styling:**
- Font size: `20px`
- Font weight: `600`
- Color: `--color-text-primary` (`#0F172A`)
- Margin: `0`

**Status Badge (inline next to or below title):**
- Display: `inline-block`
- Background: depends on status (see section 4.4)
- Padding: `4px 10px`
- Font size: `12px`
- Font weight: `600`
- Border-radius: `0px`
- Margin-top: `8px` (if placed below title)

### 4.3 Content Area
- Background: `--color-surface-primary` (`#FFFFFF`)
- Padding: included in email wrapper (24px)
- All text left-aligned
- Greeting line (`Dear [Name],`) immediately follows the header
- Body messages use `--color-text-secondary` (`#475569`), font-size `14px`
- Spacing between sections: `12px` to `16px` margin

### 4.4 Status Badges

Status badges appear inline in the header, NOT as full-width alert boxes.

| Status | Background | Text Color | Use Case |
|---|---|---|---|
| Confirmed | `#ECFDF5` (emerald-50) | `#047857` (emerald-700) | Appointment confirmed, payment complete |
| Pending Payment | `#FFFBEB` (amber-50) | `#92400E` (amber-800) | Payment required, action needed |
| Cancelled | `#FFF1F2` (rose-50) | `#BE123C` (rose-700) | Appointment cancelled |
| Rescheduled | `#EFF6FF` (blue-50) | `#1E40AF` (blue-800) | Appointment rescheduled |

### 4.5 Content Highlight Box (Primary Emphasis Block)

Used for the most important information — appointment details, booking summary, OTP code display.

**Appointment Box Variant** (colored background):
- Background: `--color-primary` (`#2563EB`) OR `--color-secondary` (`#6366F1`)
- Text color: `#FFFFFF`
- Padding: `16px`
- Margin: `16px 0`
- Border-radius: `0px`

**Content structure inside:**
- Date/Title: `16px`, font-weight `600`, margin-bottom `4px`
- Time/Subtitle: `14px`, opacity `0.9`
- Additional info: `13px`, margin-top `10px`, padding-top `10px`, border-top `1px solid rgba(255,255,255,0.3)`

**OTP Code Block Variant** (soft background):
- Background: `--color-primary-soft` (`#EFF6FF`)
- Border-left: `4px solid --color-primary` (`#2563EB`)
- Padding: `16px`
- Border-radius: `0px`
- Code font size: `32px`, font-weight `700`, color `--color-primary-dark` (`#1D4ED8`), letter-spacing `8px`, centered
- Expiry note: `12px`, color `--color-text-secondary`, centered, margin-top `8px`

### 4.6 Alert / Action Required Box

Used when the user must take immediate action or be aware of important information.

- Background: semantic soft color (see section 1.6)
- Border-left: `4px solid [semantic solid color]`
- Padding: `12px`
- Margin: `16px 0`
- Border-radius: `0px`

**Title (optional):** `14px`, font-weight `600`, color matches semantic dark shade, margin-bottom `6px`
**Body text:** `13px`, color matches semantic dark shade

**Nested detail box** (e.g., payment amount inside alert):
- Background: `--color-surface-secondary` (`#F8FAFC`)
- Padding: `12px`
- Margin-top: `8px`
- Use the detail row format (label/value pairs)

### 4.7 Info / Location Box

Used for supplementary information like visit locations, instructions, or notes.

- Background: `--color-info-soft` (`#F0F9FF`) or other semantic soft
- Border-left: `4px solid --color-info` (`#0EA5E9`)
- Padding: `12px`
- Margin: `12px 0`
- Border-radius: `0px`

**Title:** `13px`, font-weight `600`, color `--color-info` dark shade (`#0369A1`), margin-bottom `4px`
**Body text:** `13px`, color matches semantic dark shade, margin `0`

### 4.8 Detail / Data Section (Light Background)

Used for displaying structured data like appointment details, patient info, invoice breakdowns.

- Background: `--color-surface-secondary` (`#F8FAFC`)
- Padding: `12px`
- Margin: `12px 0`
- Border: none OR `1px solid --color-border-light`
- Border-radius: `0px`

**Detail Row Format:**
```
Display: flex
Justify-content: space-between
Padding: 6px 0
Font-size: 13px
```
- Label: `--color-text-secondary` (`#475569`)
- Value: `--color-text-primary` (`#0F172A`), font-weight `500`

### 4.9 CTA Buttons

Buttons appear in a button section with `margin: 20px 0`. Multiple buttons can appear side-by-side with `margin-right: 8px` between them.

**Button variants:**

| Type | Background | Text | Border | Use Case |
|---|---|---|---|---|
| Primary | `--color-primary` (`#2563EB`) | `#FFFFFF` | none | Main action (View Appointment) |
| Secondary / Pay | `--color-warning` (`#F59E0B`) | `#FFFFFF` | none | Payment, confirm payment |
| Danger | `--color-danger` (`#F43F5E`) | `#FFFFFF` | none | Cancel appointment |
| Ghost | `--color-surface-secondary` (`#F8FAFC`) | `--color-text-primary` | `1px solid --color-border-medium` | Reschedule, secondary actions |

**Button styling:**
- Display: `inline-block`
- Padding: `10px 24px`
- Font-size: `14px`
- Font-weight: `600`
- Border-radius: `0px`
- Text-decoration: `none`
- Margin-right: `8px` (for side-by-side buttons)
- Margin-bottom: `8px` (allows wrapping on mobile)

### 4.10 Footer Block

- Margin-top: `20px`
- Padding-top: `12px`
- Border-top: `1px solid --color-border-light` (`#E2E8F0`)
- Font-size: `13px`
- Color: `--color-text-secondary` (`#475569`)

**Facility name:** font-weight `600`, color `--color-text-primary` (`#0F172A`)

**Note text** (disclaimers, help text):
- Font-size: `12px`
- Color: `--color-text-tertiary` (`#64748B`)
- Margin-top: `12px`

**No heavy footer background** — keep it minimal with just a top border separator.

### 4.11 Divider
- `1px solid --color-border-light` (`#E2E8F0`)
- Margin: `16px 0` (use sparingly — section spacing is usually enough)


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

Every email must follow this structure, but not all blocks are required in every template — use only what's needed:

```
1.  Header                     — Title + inline status badge (if applicable)
2.  Greeting                   — "Dear [Patient/User Name],"
3.  Opening Message            — 1-2 sentences: what this email is about
4.  Content Highlight Box      — Main content (appointment details, OTP code, etc.)
5.  Info / Location Box        — Supplementary info (if applicable)
6.  Alert / Action Box         — Payment due, action required (if applicable)
7.  Detail Section             — Structured data table (if applicable)
8.  Button Section             — Primary action buttons (1-2 max)
9.  Note / Help Text           — Small gray text with instructions or disclaimers
10. Footer                     — Facility name, signature
```

**Key differences from previous structure:**
- No full-width colored header block — use minimal header with bottom border
- Status is shown as an inline badge, not a full-width alert
- Main content goes in a colored highlight box (like the purple appointment box)
- Alert boxes are only used when action is truly required (payment, verification, etc.)
- Footer is minimal — no dark background, just a top border separator


---

## 7. Template Pattern Examples

These patterns show how to structure common email types using the building blocks defined above.

### 7.1 Appointment Booking (Payment Pending)
```
1. Header with "Appointment Booked" title + "PAYMENT PENDING" badge (amber)
2. Greeting + opening message explaining reservation
3. Content Highlight Box (primary blue) — appointment date, time, doctor, mode
4. Location Box (if in-person) — blue left border, soft blue background
5. Alert Box (amber) — payment due, expiry time, amount breakdown in nested detail section
6. Button Section — "View Appointment" (primary) + "Pay Now" (amber)
7. Note text — reschedule/cancel instructions
8. Footer — facility name
```

### 7.2 Appointment Confirmed
```
1. Header with "Appointment Confirmed" title + "CONFIRMED" badge (emerald)
2. Greeting + confirmation message
3. Content Highlight Box (indigo/primary) — appointment details
4. Location Box (if in-person)
5. Detail Section — booking reference, patient info
6. Button Section — "View Details" (primary) OR "Add to Calendar" (primary)
7. Note text — "Need to reschedule? Contact us or visit your dashboard"
8. Footer
```

### 7.3 OTP Verification
```
1. Header with "Verify Your Account" title (no badge)
2. Greeting + explanation
3. OTP Code Block — large code with expiry note
4. Note text — "Don't share this code" + "Didn't request? Contact us"
5. Footer
```

### 7.4 Appointment Reminder
```
1. Header with "Appointment Reminder" title + "UPCOMING" badge (blue)
2. Greeting + reminder message
3. Content Highlight Box (indigo) — appointment details
4. Location Box (if in-person)
5. Button Section — "View Details" (primary) + "Reschedule" (ghost)
6. Note text — cancellation policy
7. Footer
```

### 7.5 Payment Confirmation
```
1. Header with "Payment Received" title + "PAID" badge (emerald)
2. Greeting + thank you message
3. Detail Section — invoice breakdown, payment method, transaction ID
4. Button Section — "Download Receipt" (primary)
5. Note text — refund policy reference
6. Footer
```

### 7.6 Appointment Cancelled
```
1. Header with "Appointment Cancelled" title + "CANCELLED" badge (rose)
2. Greeting + cancellation acknowledgment
3. Detail Section — cancelled appointment details, cancellation time
4. Info Box (blue) — refund status or next steps
5. Button Section — "Book New Appointment" (primary)
6. Footer
```

**Pattern Principles:**
- Status badges replace full-width alert boxes for simple status display
- Content highlight boxes use solid colors (primary/secondary) for emphasis
- Alert boxes with left borders are only used when action is required
- Buttons appear after all content, never before
- Note text provides additional context without adding visual weight

---

## 8. Tone & Writing Guidelines

- **Formal and clinical.** Avoid casual language, slang, or emojis.
- **Short and scannable.** No paragraph should exceed 3 sentences.
- **Patient-first language.** Address the user directly ("Your appointment", "You have").
- **Action clarity.** If an action is required, state it clearly in one sentence before the CTA button.
- **No marketing language.** These are transactional emails — avoid promotional tone.

---

## 9. Strict Do's and Don'ts

### Do's
- Always use white email body background
- Always use inline status badges in the header, not full-width alert boxes for status
- Always use colored content highlight boxes for the most important information
- Always use left borders on alert/info boxes (4px solid, semantic color)
- Always keep the footer minimal — no dark background, just a top border
- Always keep button text contrasting against button background
- Always refer to Section 1.7 Color Pairing Quick Reference before assigning text colors
- Always allow multiple buttons side-by-side when both actions are equally important

### Don'ts
- Do not use rounded corners — `border-radius` must always be `0px`
- Do not use a full-width colored header block — keep header minimal with title + border
- Do not use gradients anywhere
- Do not use semantic alert boxes for simple status display — use inline badges instead
- Do not use alert boxes unless an action is truly required
- Do not add excessive padding or whitespace — keep spacing compact and purposeful
- Do not use more than 2 font sizes in body content
- Do not use color fills other than the defined color tokens
- Do not embed images other than logos
- Do not use rose/red color except for danger/cancel semantic
- Do not use the same text color across all button types
- Do not place any text on a background without consulting Section 1.7
- Do not use a heavy footer with dark background — keep it light and minimal

---

## 10. Responsive Behavior Notes

- All templates must be designed at `600px` max width
- On screens below `480px`, padding reduces to `12px 14px`
- CTA button becomes full-width on mobile
- Detail table stacks vertically (label above value) on mobile
- Font sizes remain unchanged on mobile — do not reduce below 12px
- Left border treatment on all blocks must be preserved on mobile

---

*Version 3.0 — Major redesign based on proven template patterns. Cleaner structure with inline status badges, colored content highlight boxes, and minimal header/footer. This style guide governs all email communications for the hospital and clinic management platform. Any new template must be validated against this guide before deployment.*
---
name: wmn-healthcare-email-templates
description: >
  Generate styled HTML email templates for WMN Healthcare (Thymeleaf / Spring Boot).
  Use this skill for ALL healthcare email templates in this project — appointment confirmations,
  cancellations, reschedules, account creation, payment alerts, missed appointments, and any
  other transactional emails. Always read this full skill before generating any template.
---

# WMN Healthcare Email Template Skill

Templates are **styled, structured cards** — color-coded by status, table-based layout, inline styles only. The design uses a white card on a light gray page background, with a colored top border indicating the email's intent. All content (header, body, buttons, footer) is **left-aligned** — never centered.

> **Core rule: All styles must be inline. No `<style>` blocks. No CSS classes. This is required for Gmail compatibility.**

---

# Color and Theming

## Status Colors
Used on the **top border** of the card. Pick based on email intent.

| Intent | Color | Hex |
|---|---|---|
| Confirmed, active, payment, informational | Blue | `#2563EB` |
| Completed, success, account created | Green | `#059669` |
| Warning, cancelled, rescheduled, pending | Amber | `#F59E0B` |
| Expired, no-show, neutral | Gray | `#475569` |

## Text Colors

| Role | Hex |
|---|---|
| Headings / titles | `#0F172A` |
| Body text | `#475569` |
| Muted / secondary text | `#64748B` |

## Background Colors

| Role | Hex |
|---|---|
| Page background | `#FFFFFF` |
| Card background | `#FFFFFF` |
| Card border | `#CBD5E1` (1px solid, all sides) |

## Appointment Detail Box (solid colored rows)

Used to display structured appointment data inside a colored box.

| Status | Background |
|---|---|
| Confirmed / active | `#2563EB` (blue) |
| Cancelled / expired | `#475569` (gray) |

Row label color (inside blue box): `#BFDBFE`
Row label color (inside gray box): `#CBD5E1`
Row value color (all boxes): `#FFFFFF`
Row divider: `border-bottom: 1px solid rgba(255,255,255,0.15)`

## Alert / Notice Box (tinted with left border)

| Type | Background | Left Border | Text |
|---|---|---|---|
| Warning / urgency | `#FFFBEB` | `#F59E0B` | `#92400E` (highlight: `#78350F`) |
| Success / confirmed | `#ECFDF5` | `#10B981` | `#065F46` |
| Informational | `#EFF6FF` | `#2563EB` | `#1E40AF` |
| Neutral note | `#F8FAFC` | `#94A3B8` | `#334155` |

## Buttons

| Type | Background | Text Color | Border |
|---|---|---|---|
| Primary | `#2563EB` | `#FFFFFF` | none |
| Pay / success | `#10B981` | `#FFFFFF` | none |
| Ghost / secondary | `#FFFFFF` | `#0F172A` | `1px solid #CBD5E1` |

## Links

| Type | Color | Weight |
|---|---|---|
| Primary / action | `#2563EB` | normal |
| Facility name | `#0F172A` | bold (`font-weight: bold`) |
| Support (phone / email) | `#2563EB` | normal |
| Footer muted | `#64748B` | normal |

## Typography

- Font: `Arial, Helvetica, sans-serif` — system fonts only, no web fonts
- Sizes: `11px` (copyright), `12px` (muted), `13px` (footer body), `14px`–`15px` (body), `20px` (heading)
- Line height: `1.5` or `1.6` unitless
- All sizes in `px` only — never `em`, `rem`, `%`
- All colors in hex only — never `rgb()`, `rgba()`, `hsl()`
- **Text alignment: `left` for all content** — headers, body, buttons, and footer. Never center-align content.

---

# Formatting Guidelines

These rules exist for **email client compatibility** — especially Gmail (strips `<style>`) and Outlook (uses Word engine). Even though the templates look like web components, they must be built like it's 2005.

## Layout Rules

**USE — table-based layout only:**
- `<table>`, `<tr>`, `<td>` for all structure
- `width="560"` as an HTML attribute directly on `<table>` (not CSS `width`)
- `align="center"` on the outer `<table>` to center the card
- `valign` and `align` attributes on `<td>` elements
- Single-column layout only

**NEVER USE:**
- `<div>`, `<section>`, `<header>`, `<footer>`, `<main>` for layout
- `display: flex` or `display: grid` — Outlook ignores both
- `float`, `position`, `z-index`
- `margin: auto` — Outlook ignores it; use `align="center"` on the table
- Multi-column layouts

## Allowed HTML Tags

**Structure:** `<table>`, `<tr>`, `<td>`, `<th>`
**Text:** `<p>`, `<span>`, `<br>`, `<hr>`, `<h1>`–`<h6>`, `<strong>`, `<em>`, `<b>`, `<i>`, `<u>`, `<small>`
**Links:** `<a href="...">` — for all links, CTAs, and buttons
**Images:** `<img>` — always include `width`, `height`, `alt`, `border="0"`

**NEVER USE:**
- `<button>` — use `<a>` styled as a button
- `<form>`, `<input>`, `<select>`, `<textarea>` — stripped by all clients
- `<svg>`, `<video>`, `<audio>`, `<picture>`, `<source>` — not safe
- `<script>`, `<link>`, `<style>` — stripped by Gmail

## Safe Inline CSS Properties

All styles go inline on the element. No exceptions.

```
font-family: Arial, Helvetica, sans-serif
font-size: 12px / 13px / 14px / 20px       ← px only
font-weight: normal | bold
font-style: normal | italic
color: #XXXXXX                               ← hex only
line-height: 1.5 | 1.6                      ← unitless
text-align: left | center | right
text-decoration: none | underline
margin: 0 0 16px 0                           ← on <p> elements, px only
padding: 24px                                ← on <td> only, px only
border: 1px solid #CBD5E1
border-top | border-bottom | border-left
background-color: #FFFFFF                    ← on <td> only
vertical-align: top | middle | bottom
display: none                                ← for hidden elements only
```

**NEVER use these — they break in Outlook or get stripped by Gmail:**
```
max-width, min-height, min-width
display: flex | grid | inline-block
margin: auto
border-radius
box-shadow, text-shadow
opacity
transform, transition, animation
filter, z-index, float
position: absolute | relative | fixed
em, rem, vw, vh, %
rgb(), rgba(), hsl()
CSS variables (--var-name)
```

## Component Templates

### Page Shell
```html
<!DOCTYPE html PUBLIC "-//W3C//DTD XHTML 1.0 Transitional//EN"
  "http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd">
<html xmlns="http://www.w3.org/1999/xhtml" xmlns:th="http://www.thymeleaf.org">
<head>
  <meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>Email Title</title>
</head>
<body style="margin: 0; padding: 0; background-color: #FFFFFF; font-family: Arial, Helvetica, sans-serif;">

  <table width="100%" cellpadding="0" cellspacing="0" border="0">
    <tr>
      <td align="center" style="padding: 24px 16px;">

        <!-- Card -->
        <table width="600" cellpadding="0" cellspacing="0" border="0"
               style="background-color: #FFFFFF; border: 1px solid #CBD5E1;">
          <tr>
            <td style="padding: 24px 28px;">

              <!-- HEADER -->

              <!-- BODY -->

              <!-- FOOTER -->

            </td>
          </tr>
        </table>

      </td>
    </tr>
  </table>

</body>
</html>
```

### Header
The header should be a full-width colored bar (left-aligned text, not centered).
```html
<!-- HEADER -->
<table width="100%" cellpadding="0" cellspacing="0" border="0">
  <tr>
    <td style="padding: 14px 28px; background-color: #2563EB; text-align: left;">
      <h1 style="margin: 0; color: #FFFFFF; font-size: 20px; font-weight: 600;">
        Email Title Here
      </h1>
    </td>
  </tr>
</table>
```
For appointment-related emails, add the Appointment ID below the header inside the body section, not in the header bar itself. Omit the Appointment ID line if the email has no appointment reference.

### Greeting & Body Text
```html
<p style="margin: 0 0 12px 0; font-size: 14px; color: #475569;">
  Hello <span th:text="${patientFullName}">Patient Name</span>,
</p>
<p style="margin: 0 0 16px 0; font-size: 14px; color: #475569; line-height: 1.6;">
  Your message here. Use <strong>bold</strong> for names, amounts, and key terms only.
</p>
```

### Appointment Detail Box
```html
<!-- Blue box for confirmed/active. Use background-color: #475569 on all <td>s for cancelled/expired. -->
<table width="100%" cellpadding="0" cellspacing="0" border="0" style="margin: 16px 0;">
  <tr>
    <td style="background-color: #2563EB; padding: 12px 24px; border-bottom: 1px solid rgba(255,255,255,0.15);">
      <span style="display: block; font-size: 11px; font-weight: bold; text-transform: uppercase;
                   letter-spacing: 1px; color: #BFDBFE; margin-bottom: 2px;">
        Appointment Date &amp; Time
      </span>
      <span style="display: block; font-size: 16px; font-weight: bold; color: #FFFFFF;">
        <span th:text="${apptDate}">15 Feb 2026</span>,
        <span th:text="${apptTime}">3:15 PM</span>
      </span>
    </td>
  </tr>
  <tr>
    <td style="background-color: #2563EB; padding: 12px 24px; border-bottom: 1px solid rgba(255,255,255,0.15);">
      <span style="display: block; font-size: 11px; font-weight: bold; text-transform: uppercase;
                   letter-spacing: 1px; color: #BFDBFE; margin-bottom: 2px;">Doctor</span>
      <span style="display: block; font-size: 16px; font-weight: bold; color: #FFFFFF;">
        <span th:text="${doctorFullName}">Dr. Name</span>
        <span style="font-weight: normal; font-size: 14px; color: #BFDBFE;">
          (<span th:text="${doctorSpecialization}">General Physician</span>)
        </span>
      </span>
    </td>
  </tr>
  <tr>
    <td style="background-color: #2563EB; padding: 12px 24px;">
      <span style="display: block; font-size: 11px; font-weight: bold; text-transform: uppercase;
                   letter-spacing: 1px; color: #BFDBFE; margin-bottom: 2px;">Consultation Fee</span>
      <span style="display: block; font-size: 20px; font-weight: bold; color: #FFFFFF;"
            th:text="${totalAmountDisplay}">₹500</span>
    </td>
  </tr>
</table>
```
Add or remove `<tr>` rows as needed. Last row has no `border-bottom`.

### Alert Boxes
```html
<!-- Warning (yellow) -->
<table width="100%" cellpadding="0" cellspacing="0" border="0"
       style="margin: 16px 0; border-left: 4px solid #F59E0B;">
  <tr>
    <td style="background-color: #FFFBEB; padding: 12px 16px; font-size: 14px;
               color: #92400E; line-height: 1.5;">
      Alert message. Use <strong style="color: #78350F;">bold</strong> for key values.
    </td>
  </tr>
</table>

<!-- Success (green) -->
<table width="100%" cellpadding="0" cellspacing="0" border="0"
       style="margin: 16px 0; border-left: 4px solid #10B981;">
  <tr>
    <td style="background-color: #ECFDF5; padding: 12px 16px; font-size: 14px;
               color: #065F46; line-height: 1.5;">
      Success message here.
    </td>
  </tr>
</table>

<!-- Informational (blue) -->
<table width="100%" cellpadding="0" cellspacing="0" border="0"
       style="margin: 16px 0; border-left: 4px solid #2563EB;">
  <tr>
    <td style="background-color: #EFF6FF; padding: 12px 16px; font-size: 14px;
               color: #1E40AF; line-height: 1.5;">
      Informational message here.
    </td>
  </tr>
</table>

<!-- Neutral note (gray) -->
<table width="100%" cellpadding="0" cellspacing="0" border="0"
       style="margin: 16px 0; border-left: 4px solid #94A3B8;">
  <tr>
    <td style="background-color: #F8FAFC; padding: 12px 16px; font-size: 14px;
               color: #334155; line-height: 1.5;">
      <strong>Note:</strong> Neutral message here.
    </td>
  </tr>
</table>
```

### Buttons
Buttons are always **left-aligned** — never centered. Use a wrapping table with `width="100%"` and `align="left"` on the `<td>`.
```html
<!-- Single primary button (left-aligned) -->
<table role="presentation" width="100%" cellpadding="0" cellspacing="0" border="0">
  <tr>
    <td align="left" style="padding: 12px 0;">
      <a th:href="${actionLink}" href="#"
         style="display: inline-block; padding: 12px 28px; background-color: #2563EB;
                font-size: 15px; font-weight: 600; color: #FFFFFF;
                text-decoration: none; font-family: Arial, Helvetica, sans-serif;">
        Button Label
      </a>
    </td>
  </tr>
</table>

<!-- Two buttons side by side (left-aligned) -->
<table cellpadding="0" cellspacing="0" border="0" style="margin: 20px 0;">
  <tr>
    <td style="padding-right: 12px;">
      <a th:href="${paymentLink}" href="#"
         style="display: inline-block; padding: 12px 24px; background-color: #10B981;
                font-size: 15px; font-weight: 600; color: #FFFFFF;
                text-decoration: none; font-family: Arial, Helvetica, sans-serif;">
        Confirm &amp; Pay <span th:text="${totalAmountDisplay}">₹500</span>
      </a>
    </td>
    <td style="border: 1px solid #CBD5E1;">
      <a th:href="${patientApptLink}" href="#"
         style="display: inline-block; padding: 12px 24px; font-size: 15px;
                font-weight: 600; color: #0F172A; text-decoration: none;
                font-family: Arial, Helvetica, sans-serif;">
        View Details
      </a>
    </td>
  </tr>
</table>
```
Always set `color` inline on `<a>` inside buttons — email clients override link colors automatically.

### Footer
The footer is always **left-aligned** — never centered. Uses `text-align: left` on the container `<td>`.
```html
<!-- FOOTER -->
<table width="100%" cellpadding="0" cellspacing="0" border="0"
       style="border-top: 1px solid #E2E8F0; margin-top: 20px;">
  <tr>
    <td style="padding: 20px 28px 16px 28px; text-align: left; font-size: 13px; color: #475569;">
      <p style="margin: 0 0 8px 0; font-size: 15px; color: #333333;">
        Best regards,<br />
        <strong th:text="${facilityName}">Facility Name</strong> Team
      </p>
      <p style="margin: 10px 0; font-size: 13px; color: #666666;">
        Need help? Reach us at
        <a th:href="${supportEmailLink}" href="mailto:support@example.com"
           style="color: #2563EB; text-decoration: none;"
           th:text="${supportEmailLabel}">support@example.com</a>
        <span th:if="${supportPhoneNumbers != null and !supportPhoneNumbers.empty}">
          or <span th:text="${#strings.listJoin(supportPhoneNumbers, ', ')}">+91 9876543210</span>
        </span>
      </p>
      <p style="margin: 10px 0;">
        <a th:href="${facilityWebsiteLink}" href="https://example.com"
           style="color: #2563EB; text-decoration: none; font-size: 13px;"
           th:text="${facilityWebsiteLabel}">example.com</a>
      </p>
      <p style="margin: 12px 0 0 0; font-size: 11px; color: #999999;">
        &copy; <span th:text="${currentYear}">2026</span>
        <span th:text="${facilityName}">Facility Name</span>. All rights reserved.
      </p>
    </td>
  </tr>
</table>
```

---

# Java Spring Boot Thymeleaf Guidelines

## Variable Syntax
```html
<!-- Output text -->
<span th:text="${variableName}">Fallback Value</span>

<!-- Output as link -->
<a th:href="${linkVar}" href="#">visible text</a>

<!-- Conditional block -->
<tr th:if="${condition}">...</tr>
<tr th:unless="${condition}">...</tr>

<!-- String comparison -->
<td th:if="${cancelledByUserType == 'STAFF'}">...</td>

<!-- Negated boolean -->
<td th:if="${!isFreeAppointment}">...</td>

<!-- Ternary in attribute -->
<p th:text="${isFreeAppointment} ? 'Free' : 'Paid'">Free</p>

<!-- Formatted date -->
<span th:text="${#temporals.format(date, 'dd MMM yyyy')}">15 Feb 2026</span>

<!-- Null check -->
<tr th:if="${cancellationReason != null}">...</tr>
```

Always include a **fallback value** inside every Thymeleaf tag. This lets the template render as plain HTML for local preview without a running server.

## Shared Footer Fragments
```html
<!-- Standard footer (need help + copyright) -->
<div th:replace="~{shared/footer :: footer}"></div>

<!-- With regards sign-off -->
<div th:replace="~{shared/footer :: footer-with-regards}"></div>

<!-- Minimal (support contact + copyright only) -->
<div th:replace="~{shared/footer :: footer-minimal}"></div>

<!-- Appointment-specific footer -->
<div th:replace="~{shared/appt-footer :: footer}"></div>
```

Use shared fragments whenever the project already has them. Only inline the footer when a template needs a custom variation.

## Email Type → Status Color Reference

| Email Type | Top Border | Appt Box |
|---|---|---|
| Appointment Confirmed | `#059669` Green | `#2563EB` Blue |
| Appointment Reserved (pending payment) | `#2563EB` Blue | `#2563EB` Blue |
| Appointment Rescheduled | `#F59E0B` Amber | `#2563EB` Blue |
| Appointment Cancelled | `#F59E0B` Amber | `#475569` Gray |
| Appointment Missed / Expired | `#F59E0B` Amber | `#475569` Gray |
| Appointment Completed | `#059669` Green | *(no box)* |
| Account Created / Welcome | `#059669` Green | *(no box)* |
| Email Verification | `#2563EB` Blue | *(no box)* |
| Password Reset | `#2563EB` Blue | *(no box)* |

## Output Checklist

- [ ] All styles are inline — no `<style>` block, no CSS classes
- [ ] Layout uses only `<table>`, `<tr>`, `<td>`
- [ ] No Flexbox, Grid, float, or position
- [ ] Font is `Arial, Helvetica, sans-serif` only
- [ ] All sizes in `px`, all colors in hex
- [ ] Buttons use `<a>` with `color` set inline explicitly
- [ ] No `border-radius` anywhere
- [ ] No `margin: auto` — use `align="center"` on table
- [ ] Every `th:text` and `th:href` has a fallback value
- [ ] Shared footer fragment used where available
- [ ] Appointment ID shown in header for appointment emails
- [ ] Single-column layout only
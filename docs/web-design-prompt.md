# Build the DayTine web design layer

You are building the **visual design layer only** for the web version of DayTine, an existing Android habit and daily routine app (tagline: "Your day, at a good pace."). This folder is empty: scaffold the project here.

Stack: **TypeScript (strict), Angular, Tailwind CSS.** Use the latest stable versions and check their official docs for current setup rather than relying on memory.

## Scope

In scope:
- Design tokens, theming (light, dark, system), typography, and icons.
- Presentational components and the four screens, driven by typed mock data.
- A `/gallery` route that shows every component in every state.
- Responsive layouts and accessibility.

Out of scope, do not build:
- Backend, HTTP calls, auth, or real persistence.
- Business logic: streak calculation, scheduling, notifications, weather or location access.
- State stores or services beyond the theme switcher and a small mock data file.

Components take data through `input()` and report actions through `output()`, so real logic can be connected later without changing them. Screens may keep local UI state in signals, such as which dialog is open, so the design can be clicked through.

## Angular conventions

- Standalone components, signals, `input()`/`output()`, built-in control flow (`@if`, `@for`), `ChangeDetectionStrategy.OnPush`.
- No UI kit (no Angular Material, PrimeNG, DaisyUI). Build components with Tailwind on top of semantic HTML.
- Structure: `src/app/design/` for reusable components, `src/app/screens/` for screens, `src/app/mocks/` for mock data and all UI strings.
- Prefix selectors with `dt-`.
- Add a README, `.gitignore`, lockfile, and ESLint + Prettier. Do not commit anything.

## Design character

Calm, soft, and rounded: Material 3 translated to the web, not a generic dashboard. Indigo is the main accent, and butter yellow is reserved for progress and tips. Large radii, tonal surfaces, little decoration. Keep this identity. Do not introduce new colors, gradients, or glass effects.

## Colors

Define every role below as a CSS variable, for both themes, and expose them through Tailwind v4's `@theme inline` (for example `bg-primary-container`, `text-on-surface`). Components must only use these roles, never raw hex values or Tailwind's default palette.

| Role | Light | Dark |
|---|---|---|
| primary | #4C5BD4 | #BCC2FF |
| on-primary | #FFFFFF | #14207F |
| primary-container | #DFE0FF | #3441B8 |
| on-primary-container | #0A1366 | #DFE0FF |
| inverse-primary | #BCC2FF | #4C5BD4 |
| secondary | #5A5D72 | #C3C5DD |
| on-secondary | #FFFFFF | #171B2C |
| secondary-container | #DFE1F9 | #424659 |
| on-secondary-container | #171B2C | #DFE1F9 |
| tertiary | #775A00 | #B07C0A |
| on-tertiary | #FFFFFF | #251A00 |
| tertiary-container | #FFE08A | #594400 |
| on-tertiary-container | #251A00 | #FFE08A |
| background, surface | #F8F8FB | #121318 |
| on-background, on-surface | #1B1B20 | #E4E1E9 |
| surface-variant | #ECECF2 | #292A2F |
| on-surface-variant | #5F6070 | #C7C5D0 |
| surface-container-lowest | #FFFFFF | #0D0E13 |
| surface-container-low | #F2F2F7 | #1B1B21 |
| surface-container | #ECECF2 | #1F1F25 |
| surface-container-high | #E6E6EC | #292A2F |
| surface-container-highest | #E0E0E7 | #34343A |
| inverse-surface | #303036 | #E4E1E9 |
| inverse-on-surface | #F2F0F7 | #303036 |
| outline | #777680 | #918F9A |
| outline-variant | #C8C8D3 | #46464F |
| error | #BA1A1A | #FFB4AB |
| on-error | #FFFFFF | #690005 |
| error-container | #FFDAD6 | #93000A |
| on-error-container | #410002 | #FFDAD6 |

Task cards and settings cards use the **on-secondary** role as their background on purpose: white in light mode, deep navy #171B2C in dark mode. Keep this.

Theme switching: `data-theme="light|dark"` on `<html>`, and when unset follow `prefers-color-scheme`. Wire Tailwind's `dark` variant to the same logic. A small `ThemeService` with a signal for `system | light | dark` is allowed, and persisting the choice in `localStorage` is fine.

## Typography

Roboto, self-hosted through a package (no Google Fonts CDN). Expose these as Tailwind text utilities:

| Token | Size / line height | Weight | Tracking |
|---|---|---|---|
| headline-small | 24 / 32 | 400 | 0 |
| title-large | 22 / 28 | 700 | 0 |
| title-medium | 16 / 24 | 600 | 0.15px |
| title-small | 14 / 20 | 500 | 0.1px |
| body-large | 16 / 24 | 400 | 0.5px |
| body-medium | 14 / 20 | 400 | 0.25px |
| body-small | 12 / 16 | 400 | 0.4px |
| label-large | 14 / 20 | 500 | 0.1px |
| label-medium | 12 / 16 | 500 | 0.5px |
| label-small | 11 / 16 | 500 | 0.5px |

Use `rem` so text scales with browser settings.

## Shape, spacing, elevation, motion

- Radii: 8px (small boxes, suggestion box), 12px (day selector), 16px (cards, inputs, stats), 28px (nav bar, dialogs, sheets), full (pills, buttons, bars).
- Spacing: page gutter 24px. 16px between sections, 8px between task rows. Other values come from a 4px scale.
- Shadows: cards use a soft shadow equal to Material elevation 4dp, the nav bar equal to 8dp. In dark mode, surface tone does most of the work, so keep shadows subtle.
- Motion: ring progress 800ms, weekly bars 600ms, skeleton pulse 800ms linear alternating between 20% and 60% alpha, color changes about 200ms. Hint swap: the new card slides in from the right with a fade while the old one exits left. Respect `prefers-reduced-motion`.

## Icons and logo

Use Material Symbols, self-hosted through a package, with the Rounded or Outlined style noted here:

- Nav: `home`, `task`, `settings` (Rounded, filled).
- Close `close`, delete `delete`, add `add_circle` (Rounded, filled).
- `lightbulb`, `local_fire_department`, `error`, `location_on`, `notifications_active`, `arrow_left`, `arrow_right` (Outlined).
- Weather (filled): `wb_sunny`, `wb_cloudy`, `cloud`, `umbrella`, `ac_unit`, `thunderstorm`.
- `check`, `arrow_back`.

Logo (brand colors #FCA311 and #14213D are used only here, not in the UI theme). Use it for the favicon and in the sidebar:

```svg
<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 512 512">
  <rect width="512" height="512" fill="#14213D"/>
  <g transform="translate(64 64) scale(.75)" fill="none" stroke-linecap="round">
    <g stroke="#FCA311" stroke-width="20">
      <path d="M385.9 245 420.5 225"/><path d="M331 190.1 351 155.5"/><path d="M256 170V130"/>
      <path d="M181 190.1 161 155.5"/><path d="M126.1 245 91.5 225"/>
    </g>
    <path d="M136 320A120 120 0 0 1 376 320Z" fill="#FCA311"/>
    <path d="M206 278 242 306 306 238" stroke="#14213D" stroke-width="24" stroke-linejoin="round"/>
    <path d="M90 350H422" stroke="#FCA311" stroke-width="16" stroke-opacity=".55"/>
    <path d="M150 384H362" stroke="#FCA311" stroke-width="16" stroke-opacity=".3"/>
  </g>
</svg>
```

## Components

Build each one with these specs. Sizes marked ~ are approximate.

**TaskItem.** Card, 16px radius, on-secondary background, elevation shadow, min height 64px, 4px vertical padding. Row: checkbox with 12px horizontal margin, then task name (label-large) over the time range `07:00 - 07:15` (label-medium). Checkbox: primary when checked with an on-primary check mark, outline border when unchecked, disabled when the task isn't on today (`isToday` input). Clicking the card opens edit, clicking the checkbox only toggles. Do not nest interactive elements: make the name area a real button beside the checkbox, with the card as a plain container.

**Delete affordance.** On Android, a task is swiped left to delete, revealing an error-colored 16px-radius background with a white `delete` icon 24px from the right. On the web: keep the swipe for touch (`pointer: coarse`), and on desktop show a `delete` icon button on row hover and keyboard focus. Both emit the same `delete` output, followed by a snackbar with Undo.

**TaskCompletionStat.** 16px radius, 1px outline-variant border, surface-container-high background, min height 120px, 18px gap. Left: SVG ring, 100px, 12px stroke, round caps, tertiary progress over on-surface-variant track, percentage centered (title-medium). Right, stacked with 8px gap: "Your day today" (label-large, on-surface-variant), "1 of 2 completed" (title-large), "You're doing great, almost there" (label-medium, primary).

**WeeklyStatView.** 16px radius, surface-variant background, 1px outline-variant border, 12px vertical padding. Seven columns, each with a 104px chart area and a bottom-aligned bar 28px wide with fully rounded ends. Bar height is the ratio clamped to 12% to 100%, and a null ratio shows the 12% minimum. Today's bar is primary, others primary at 25%. Narrow day label below (label-medium): today in bold primary, others on-surface-variant. Each column needs an accessible label such as "Monday: 50% done".

**SuggestionBox.** 8px radius, primary-container background, padding 16px horizontally and 8px vertically, 12px gap. Icon and title (title-medium) in on-primary-container, optional label (label-large), optional text action, optional close button. Error variant uses error-container and on-error-container. Do not use primary text on primary-container: it fails 4.5:1 in light mode.

**HintBox.** 16px radius, tertiary-container at 55% alpha, 1px tertiary border at 35% alpha, 5px solid tertiary strip on the left edge. Inside: 36px tertiary circle with a 20px on-tertiary `lightbulb`, title (title-small, on-tertiary-container), body (body-small at 80%), optional text action in tertiary (label-large), and a close button.

**WeatherComponent.** 16px radius, primary-container background, 1px inverse-primary border, 8px padding, 18px gap. Icon 24px, then column with 8px gap: "Today's forecast" (label-large at 80%), temperature (title-large), "Chance of rain: 20%" (label-medium). Then a column with Max and Min (label-large). All text on-primary-container.

**WeatherSkeleton.** 80px tall, 16px radius, surface-variant, 16px horizontal padding. A 24px circle, three bars (110×12, 80×18, 140×10), and two right-aligned bars (32×18, 32×12). Bars have 4px radius and use on-surface-variant with the skeleton pulse.

**DaySelector.** 12px radius, primary-container, min height 48px, 8px horizontal padding. Previous and next icon buttons at the sides, day name centered (title-medium), all on-primary-container. Day name is `aria-live="polite"`.

**AppTopBar.** Background color, no shadow. Small label (label-medium, on-background) above the title (title-medium, primary), for example "Welcome, Ana" over the date. Optional back button and actions slot.

**Add task action.** Stacked `add_circle` 24px over "Add task" (label-medium), primary, 12px radius hover area.

**Navigation.** Under `lg`: floating bar with 28px radius, surface-container background, 8dp shadow, 16px/12px outer margin, 8px inner padding, items evenly spaced. Items are pills, min height 48px, 16px/12px padding. The selected item has a primary-container background and on-primary-container icon with label (label-large) and animates its width. Unselected items show only the icon in on-surface-variant, with an accessible label. From `lg`: a left sidebar with the logo and the same pills, with labels always visible.

**Settings rows.** `SectionTitle`: title-small in primary. `CardSettingContainer`: same as the task card, with 1px outline-variant dividers inset 12px. `SingleLineSettingButton`: min height 56px, 12px padding, title-medium label on the left, value in label-large secondary, `arrow_right` icon on the right. `DoubleLineSetting`: title-medium, below it state in label-medium secondary with an "Open settings" text button in primary on the right. `SwitchRow`: min height 60px, the whole row toggles. Switch: checked uses primary thumb on primary-container track, unchecked uses secondary thumb. Use `role="switch"`.

**AppDialog.** Native `<dialog>` with `showModal()`. 28px radius, surface-container-high background. Optional centered primary icon, title in headline-small, content column with 8px gap, right-aligned text buttons (Cancel, Confirm). Confirm can be disabled. Variants: `OptionDialog` (radio rows 48px high, 16px gap, selecting applies at once, Cancel only), `TextFieldDialog` (confirm disabled while the trimmed value is empty), `TimeInputDialog` (one or two time fields, error in label-large error color, confirm disabled while there is an error).

**TextField.** Outlined, 16px radius, surface background, floating label. Border outline, focused primary, error error. Label on-surface-variant, focused primary. Supporting error text below.

**TimeInput.** Material 3 style: separate hour and minute boxes (~96×72px, 8px radius, large digits ~45px) with `:` between them. Focused box: primary-container with primary text. Unfocused: surface with on-surface text. Takes an `is24Hour` input, and when false shows an AM/PM toggle. Must be fully keyboard usable, and don't autofocus it.

**Buttons.** Filled: pill, primary, on-primary, height ~40px, label-large. Text: primary or error color, no background. Onboarding CTA: filled tonal with on-primary-container background and on-primary text.

**DayPicker.** Full-width filled button "Select days of the week" expands a list (fade + height) of seven full-width filter chips (8px radius, ~32px high). Selected: secondary-container with a leading `check`. Unselected: outline-variant border. Below, selected days joined by commas (label-medium, secondary). From `md`, show the chips as a single row of seven always visible, without the toggle button.

**Snackbar.** inverse-surface background, inverse-on-surface text, inverse-primary action, ~4px radius. Above the nav bar on mobile, bottom left on desktop. `role="status"`.

**Task sheet.** Create and edit use the same form. Under `md`: bottom sheet with 28px top corners, surface-container-low background, and a 32×4 drag handle. From `md`: centered dialog, 28px radius, max width ~560px.

## Screens

Mock data lives in `src/app/mocks/`. Use a user named Ana and tasks such as "Meditate 07:00 - 07:15" and "Read 22:00 - 22:30".

**Onboarding `/welcome`** (no nav). Header "DayTine - {date}" in title-small primary. Hero: 300px tall, 16px radius, surface-variant, logo centered with "Welcome to DayTine" in secondary. Then, with 16px gaps: tagline "Your day, at a good pace." (title-large, primary), "Organize simple reminders, celebrate your progress, and leave room for what matters" (body-medium, on-surface-variant), TimeInput "What time does your day start?", name field with "Enter your name", a notification explanation card (secondary-container, 16px radius and padding, `notifications_active`, title "Get reminded on time", body "The app sends a notification when each task starts, so you don't have to keep checking. You can change this anytime in Settings."), and the "Create my routine" CTA. From `md`: two columns, hero on the left and form on the right.

**Home `/`**. Top bar "Welcome, Ana" and the date. In order, 16px apart: HintBox, TaskCompletionStat, WeeklyStatView, streak SuggestionBox ("You're on a 3 day streak! Keep it up", or "Complete at least one task today to start your streak" at zero), weather (loading, success, and error states), then the "Upcoming tasks" header with a "See more" text button and the TaskItem list. From `lg`: two columns, stats and weather on the left, tasks on the right.

**Tasks `/tasks`**. Top bar with the Add task action. HintBox, then TaskItems 8px apart, or "No tasks created" when empty. DaySelector fixed at the bottom on mobile, above the nav. From `lg`, it sits above the list and the list is centered with a max width. Checkboxes are disabled for days other than today.

**Settings `/settings`**. Sections, in order: Notifications (Notification permission), Location (Location permission), Appearance (Theme: System / Light / Dark, and this one really works), Rests (Get up interval: Every hour to Every 4 hours, time window), Weather (Show weather on home switch, Units), User settings (Change user name, Change starting time), Hints (Reset hints, with a snackbar), About (Version, Privacy policy, Send feedback). Single column with a max width on all sizes.

Android-only items are removed on purpose: the "Exact alarms" setting and its hint. Change the swipe hint text so it doesn't mention swiping on desktop.

## Responsive

Mobile first, usable from 320px. Breakpoints: `md` 768px, `lg` 1024px. Mobile should match the Android app closely. Desktop must be a real layout using the rules above, not a stretched phone screen. Content needs a max width. Leave bottom padding so the floating nav never covers content.

## Accessibility

- WCAG 2.2 AA. Semantic HTML: `nav`, `main`, `button`, real labels.
- Visible `:focus-visible` ring in primary on every interactive element.
- Touch targets at least 44px. Keyboard access for everything, including delete.
- Verify contrast in both themes for all token pairs in use, including alpha variants such as the hint background. If a pair fails, don't change the palette silently: list it in your final report and propose a fix.
- The strings must allow for longer text, since the app also ships in Spanish. Keep all strings in the mocks file, not in templates.

## Acceptance

Before finishing, run and report results for:
1. Production build with no errors, plus lint.
2. Every screen and the `/gallery` route, in light and dark, at 375px, 768px, and 1280px. Use a browser and take screenshots if you have one available. If you don't, say that this visual check wasn't done.
3. A search confirming no raw hex values or default Tailwind palette classes in components.
4. Keyboard pass through the dialogs, nav, and task rows.

Finish with a short report: what was built, what was verified, and any contrast problems or spec gaps you found.

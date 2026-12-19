# Frontend UX/UI Engineering Skill: Jetpack Compose & Material 3

> [!NOTE]
> This skill guide provides comprehensive principles, design tokens, architecture patterns, and best practices for crafting exceptional User Interfaces and User Experiences in modern Android applications using Jetpack Compose and Material 3.

---

## 1. Core Principles of Material 3 & Jetpack Compose UX/UI

- **Visual Hierarchy & Clarity**: Use scale, weight, contrast, and color to guide the user's eye naturally through the information architecture.
- **Surface Elevation & Layering**: Leverage tonal elevations (`surface`, `surfaceContainer`, etc.) and borders rather than harsh shadows to define cards and containers in dark and light themes.
- **Spacing & Layout Proportions**: Follow consistent spacing scales (multiples of 4dp/8dp, e.g., 8dp, 12dp, 16dp, 24dp, 32dp). Avoid dead empty spaces by introducing informative summary cards, contextual banners, or grouped sections.
- **Feedback & Responsiveness**: Provide instant visual feedback for interactive elements (ripple effects, stateful button colors, loading skeletons, and smooth transitions).

---

## 2. Anatomy of a Polished Menu / "More" Screen

When organizing secondary options or profile sections:
1. **Header / Context Card**: Display current session status, connected server/profile info, and active indicator badges.
2. **Section Grouping**: Group related options under clear uppercase category labels (e.g., `MONITORIZACIÓN Y SALUD`, `AJUSTES`, `SESIÓN`).
3. **Interactive Cards (`MoreOptionCard`)**:
   - Icon inside a softly tinted circular container (`Primary.copy(alpha = 0.1f)`).
   - Clear bold title (`fontSize = 15.sp`, `FontWeight.Bold`) paired with a concise subtitle.
   - Trailing chevron (`Icons.Filled.ChevronRight`) to indicate navigation affordance.
4. **Destructive Actions**: Distinct styling for logout or dangerous operations using error color tones (`Error.copy(alpha = 0.05f)` background with subtle borders).

---

## 3. Navigation & Adaptive Design Patterns

- **Top-Level Destinations (3 to 5 items)**: Keep primary navigation items in `NavigationBar` (phones) or `NavigationRail` (tablets/wide screens).
- **Sub-Screens & Back Navigation**: When navigating into detail or secondary screens, hide the bottom bar (`NavigationBar`) and display a Back arrow (`<-`) in the `TopAppBar`.
- **Single Source of Truth**: Use type-safe or string route sealed classes (`Screen`) coupled with `NavHost`, ensuring state preservation via `saveState = true`, `launchSingleTop = true`, and `restoreState = true`.

---

## 4. Accessibility & Touch Targets
- **Minimum Touch Target**: Ensure all interactive cards and buttons have a minimum height/width of 48dp.
- **Content Descriptions**: Provide clear descriptions for icons and images.
- **Typography Scalability**: Use Material 3 typography tokens (`titleMedium`, `bodyMedium`, `labelSmall`) that adapt to system font scaling.

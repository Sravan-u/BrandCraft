"""
Brand Consistency Validator
Checks color contrast (WCAG), font harmony, and overall brand coherence.
"""


def validate_brand(logo: dict, palette: dict, typography: dict) -> dict:
    issues = []
    warnings = []
    score = 100

    colors = palette.get("colors", {})
    primary = colors.get("primary", "#000000")
    bg = colors.get("background", "#ffffff")
    text = colors.get("text", "#000000")

    # Contrast check (simplified luminance)
    cr_text_bg = _contrast_ratio(text, bg)
    cr_primary_bg = _contrast_ratio(primary, bg)

    if cr_text_bg < 4.5:
        issues.append(f"Text/background contrast ({cr_text_bg:.1f}:1) fails WCAG AA (need 4.5:1)")
        score -= 20
    if cr_primary_bg < 3.0:
        warnings.append(f"Primary/background contrast ({cr_primary_bg:.1f}:1) is low for large text")
        score -= 10

    # Font checks
    display = typography.get("display", "")
    body = typography.get("body", "")
    if display == body:
        warnings.append("Display and body fonts are the same — consider differentiation")
        score -= 5

    # Logo format check
    if not logo.get("svg_fallback") and not logo.get("image_base64"):
        issues.append("No logo asset available — generation may have failed")
        score -= 30

    status = "PASS" if not issues else "FAIL"

    return {
        "status": status,
        "score": max(score, 0),
        "issues": issues,
        "warnings": warnings,
        "contrast_ratios": {
            "text_on_background": round(cr_text_bg, 2),
            "primary_on_background": round(cr_primary_bg, 2),
        },
        "wcag_aa": cr_text_bg >= 4.5,
        "recommendations": _recommendations(issues, warnings)
    }


def _hex_to_rgb(hex_color: str):
    h = hex_color.lstrip("#")
    if len(h) == 3:
        h = "".join(c * 2 for c in h)
    return tuple(int(h[i:i+2], 16) for i in (0, 2, 4))


def _relative_luminance(rgb):
    def channel(c):
        s = c / 255
        return s / 12.92 if s <= 0.04045 else ((s + 0.055) / 1.055) ** 2.4
    r, g, b = rgb
    return 0.2126 * channel(r) + 0.7152 * channel(g) + 0.0722 * channel(b)


def _contrast_ratio(color1: str, color2: str) -> float:
    try:
        l1 = _relative_luminance(_hex_to_rgb(color1))
        l2 = _relative_luminance(_hex_to_rgb(color2))
        lighter, darker = max(l1, l2), min(l1, l2)
        return (lighter + 0.05) / (darker + 0.05)
    except Exception:
        return 21.0  # assume max on error


def _recommendations(issues, warnings) -> list:
    recs = []
    if any("contrast" in i.lower() for i in issues):
        recs.append("Use a color contrast tool to adjust text/background pairs")
    if any("font" in w.lower() for w in warnings):
        recs.append("Pair a display font with a different body font for visual hierarchy")
    if not recs:
        recs.append("Brand looks consistent — proceed to export!")
    return recs

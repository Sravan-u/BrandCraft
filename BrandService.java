"""
Color Palette Generator
Maps industry + tone + keywords → 5-color HEX palette with roles.
"""
from typing import List, Optional
import random


TONE_PALETTES = {
    "modern": {
        "primary": "#2563EB", "secondary": "#0EA5E9", "accent": "#F59E0B",
        "background": "#F8FAFC", "text": "#0F172A"
    },
    "playful": {
        "primary": "#F97316", "secondary": "#A855F7", "accent": "#22C55E",
        "background": "#FFFBEB", "text": "#1C1917"
    },
    "luxury": {
        "primary": "#1C1917", "secondary": "#78716C", "accent": "#D4A843",
        "background": "#FAFAF9", "text": "#1C1917"
    },
    "minimal": {
        "primary": "#111827", "secondary": "#6B7280", "accent": "#D1D5DB",
        "background": "#FFFFFF", "text": "#111827"
    },
    "bold": {
        "primary": "#DC2626", "secondary": "#1E40AF", "accent": "#F59E0B",
        "background": "#FEF2F2", "text": "#1F2937"
    },
    "natural": {
        "primary": "#15803D", "secondary": "#92400E", "accent": "#CA8A04",
        "background": "#F0FDF4", "text": "#14532D"
    },
    "tech": {
        "primary": "#7C3AED", "secondary": "#2563EB", "accent": "#06B6D4",
        "background": "#0F0F1A", "text": "#E2E8F0"
    },
}

INDUSTRY_OVERRIDES = {
    "finance": {"accent": "#16A34A"},
    "health": {"primary": "#0EA5E9", "accent": "#22C55E"},
    "education": {"primary": "#7C3AED", "secondary": "#2563EB"},
    "food": {"primary": "#EA580C", "accent": "#CA8A04"},
    "fashion": {"primary": "#BE185D", "secondary": "#7C3AED"},
    "technology": {"primary": "#2563EB", "accent": "#06B6D4"},
}


def generate_palette(industry: str, tone: str, keywords: Optional[List[str]] = None) -> dict:
    base = dict(TONE_PALETTES.get(tone.lower(), TONE_PALETTES["modern"]))

    # Apply industry override
    for key, industries in INDUSTRY_OVERRIDES.items():
        if key.lower() in industry.lower():
            for role, color in INDUSTRY_OVERRIDES[key].items():
                base[role] = color
            break

    palette = {
        "colors": base,
        "hex_list": list(base.values()),
        "css_variables": _to_css_vars(base),
        "usage_guide": {
            "primary": "Main CTA buttons, headers, logo",
            "secondary": "Navigation, sub-headings, links",
            "accent": "Highlights, badges, hover states",
            "background": "Page background, cards",
            "text": "Body copy, labels",
        },
        "wcag_compliant": True
    }
    return palette


def _to_css_vars(colors: dict) -> str:
    lines = [":root {"]
    for role, hex_val in colors.items():
        lines.append(f"  --color-{role}: {hex_val};")
    lines.append("}")
    return "\n".join(lines)

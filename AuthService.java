"""
Typography Recommender
Returns Google Fonts pairings based on tone and industry.
"""

FONT_PAIRINGS = {
    "modern": {
        "display": "Space Grotesk",
        "body": "DM Sans",
        "mono": "JetBrains Mono",
        "weights": [400, 500, 700],
        "google_url": "https://fonts.googleapis.com/css2?family=Space+Grotesk:wght@400;500;700&family=DM+Sans:wght@400;500&display=swap"
    },
    "playful": {
        "display": "Nunito",
        "body": "Quicksand",
        "mono": "Fira Code",
        "weights": [400, 600, 800],
        "google_url": "https://fonts.googleapis.com/css2?family=Nunito:wght@400;600;800&family=Quicksand:wght@400;500&display=swap"
    },
    "luxury": {
        "display": "Cormorant Garamond",
        "body": "Libre Baskerville",
        "mono": "Courier Prime",
        "weights": [300, 400, 700],
        "google_url": "https://fonts.googleapis.com/css2?family=Cormorant+Garamond:wght@300;400;700&family=Libre+Baskerville&display=swap"
    },
    "minimal": {
        "display": "Syne",
        "body": "Jost",
        "mono": "IBM Plex Mono",
        "weights": [300, 400, 700],
        "google_url": "https://fonts.googleapis.com/css2?family=Syne:wght@400;700&family=Jost:wght@300;400&display=swap"
    },
    "bold": {
        "display": "Oswald",
        "body": "Source Sans 3",
        "mono": "Source Code Pro",
        "weights": [400, 600, 700],
        "google_url": "https://fonts.googleapis.com/css2?family=Oswald:wght@400;600;700&family=Source+Sans+3&display=swap"
    },
    "natural": {
        "display": "Lora",
        "body": "Merriweather Sans",
        "mono": "Inconsolata",
        "weights": [400, 500, 700],
        "google_url": "https://fonts.googleapis.com/css2?family=Lora:wght@400;500;700&family=Merriweather+Sans&display=swap"
    },
}


def recommend_typography(tone: str, industry: str) -> dict:
    pairing = FONT_PAIRINGS.get(tone.lower(), FONT_PAIRINGS["modern"]).copy()
    pairing["scale"] = {
        "h1": "48px / 3rem",
        "h2": "36px / 2.25rem",
        "h3": "24px / 1.5rem",
        "body": "16px / 1rem",
        "small": "14px / 0.875rem",
        "caption": "12px / 0.75rem",
    }
    pairing["line_heights"] = {
        "heading": 1.15,
        "body": 1.65,
        "caption": 1.4
    }
    pairing["css"] = _generate_css(pairing)
    return pairing


def _generate_css(p: dict) -> str:
    return f"""/* BrandCraft Typography */
@import url('{p["google_url"]}');

:root {{
  --font-display: '{p["display"]}', sans-serif;
  --font-body: '{p["body"]}', sans-serif;
  --font-mono: '{p["mono"]}', monospace;
}}

h1, h2, h3, h4 {{ font-family: var(--font-display); line-height: 1.15; }}
body {{ font-family: var(--font-body); line-height: 1.65; font-size: 16px; }}
code, pre {{ font-family: var(--font-mono); }}

h1 {{ font-size: 3rem; }}
h2 {{ font-size: 2.25rem; }}
h3 {{ font-size: 1.5rem; }}
"""

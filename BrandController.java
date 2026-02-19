"""
Logo Generator Module
Uses OpenAI DALL-E or a local Stable Diffusion endpoint to generate logos.
Falls back to an SVG placeholder if no API key is set.
"""
import os
import base64
import requests
from dotenv import load_dotenv

load_dotenv()

OPENAI_API_KEY = os.getenv("OPENAI_API_KEY", "")
SD_ENDPOINT = os.getenv("SD_ENDPOINT", "")  # Optional local Stable Diffusion


def generate_logo(business_name: str, industry: str, tone: str) -> dict:
    """
    Returns a dict with:
      - prompt: the prompt used
      - image_base64: base64-encoded PNG (if API available)
      - svg_fallback: inline SVG placeholder
      - style_notes: string description
    """
    prompt = _build_prompt(business_name, industry, tone)

    if OPENAI_API_KEY:
        image_b64 = _generate_dalle(prompt)
    elif SD_ENDPOINT:
        image_b64 = _generate_sd(prompt)
    else:
        image_b64 = None

    svg = _svg_placeholder(business_name, tone)

    return {
        "prompt": prompt,
        "image_base64": image_b64,
        "svg_fallback": svg,
        "style_notes": f"{tone.capitalize()} logo for {business_name} in the {industry} sector.",
        "formats": ["svg", "png", "webp"]
    }


def _build_prompt(business_name: str, industry: str, tone: str) -> str:
    tone_map = {
        "modern": "clean, geometric, sans-serif, flat design",
        "playful": "rounded, colorful, fun, hand-drawn feel",
        "luxury": "elegant, gold accents, serif, refined",
        "minimal": "ultra-minimal, monochrome, lots of whitespace",
        "bold": "high contrast, strong typography, impactful",
    }
    style = tone_map.get(tone.lower(), "professional, clean")
    return (
        f"Professional logo for '{business_name}', a {industry} company. "
        f"Style: {style}. Vector art, transparent background, no text unless it's the brand name. "
        f"Suitable for business use."
    )


def _generate_dalle(prompt: str) -> str | None:
    try:
        import openai
        client = openai.OpenAI(api_key=OPENAI_API_KEY)
        response = client.images.generate(
            model="dall-e-3",
            prompt=prompt,
            size="1024x1024",
            response_format="b64_json",
            n=1
        )
        return response.data[0].b64_json
    except Exception as e:
        print(f"DALL-E error: {e}")
        return None


def _generate_sd(prompt: str) -> str | None:
    try:
        payload = {"prompt": prompt, "steps": 30, "width": 512, "height": 512}
        resp = requests.post(f"{SD_ENDPOINT}/sdapi/v1/txt2img", json=payload, timeout=60)
        data = resp.json()
        return data["images"][0]
    except Exception as e:
        print(f"SD error: {e}")
        return None


def _svg_placeholder(name: str, tone: str) -> str:
    colors = {
        "modern": ("#2563EB", "#fff"),
        "playful": ("#F97316", "#fff"),
        "luxury": ("#1C1917", "#D4A843"),
        "minimal": ("#111", "#fff"),
        "bold": ("#DC2626", "#fff"),
    }
    bg, fg = colors.get(tone.lower(), ("#6366F1", "#fff"))
    initials = "".join(w[0].upper() for w in name.split()[:2])
    return f'''<svg xmlns="http://www.w3.org/2000/svg" width="200" height="200" viewBox="0 0 200 200">
  <rect width="200" height="200" rx="24" fill="{bg}"/>
  <text x="100" y="120" font-family="Georgia,serif" font-size="72" font-weight="bold"
    fill="{fg}" text-anchor="middle">{initials}</text>
</svg>'''

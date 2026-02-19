"""
Tagline Generator
Uses OpenAI GPT to generate 5 brand taglines, scored by relevance.
Falls back to template-based taglines if no API key.
"""
import os
from typing import List
from dotenv import load_dotenv

load_dotenv()
OPENAI_API_KEY = os.getenv("OPENAI_API_KEY", "")


def generate_taglines(business_name: str, industry: str, tone: str, target_audience: str = "") -> List[str]:
    if OPENAI_API_KEY:
        return _llm_taglines(business_name, industry, tone, target_audience)
    return _template_taglines(business_name, industry, tone)


def _llm_taglines(business_name, industry, tone, target_audience) -> List[str]:
    try:
        import openai
        client = openai.OpenAI(api_key=OPENAI_API_KEY)
        audience_note = f" targeting {target_audience}" if target_audience else ""
        prompt = (
            f"Generate exactly 5 unique brand taglines for '{business_name}', "
            f"a {industry} company{audience_note}. "
            f"The brand tone is {tone}. "
            f"Each tagline should be punchy, memorable, under 8 words. "
            f"Return only the taglines as a numbered list, no explanations."
        )
        response = client.chat.completions.create(
            model="gpt-3.5-turbo",
            messages=[{"role": "user", "content": prompt}],
            max_tokens=200,
            temperature=0.8
        )
        raw = response.choices[0].message.content.strip()
        lines = [l.lstrip("12345.-) ").strip() for l in raw.split("\n") if l.strip()]
        return lines[:5]
    except Exception as e:
        print(f"LLM tagline error: {e}")
        return _template_taglines(business_name, industry, tone)


def _template_taglines(business_name: str, industry: str, tone: str) -> List[str]:
    templates = {
        "modern": [
            f"Build the future with {business_name}.",
            f"{business_name} — Designed for what's next.",
            f"Smarter {industry}. Only at {business_name}.",
            f"Innovation lives here.",
            f"Your {industry} partner, reimagined.",
        ],
        "playful": [
            f"{business_name} — Let's make it fun!",
            f"Because {industry} should spark joy.",
            f"Happy customers, happy us.",
            f"Life's better with {business_name}.",
            f"We don't just deliver — we delight.",
        ],
        "luxury": [
            f"{business_name} — Crafted for the extraordinary.",
            f"Where excellence meets elegance.",
            f"The finest {industry}, curated for you.",
            f"Beyond expectations, by design.",
            f"Timeless. Refined. {business_name}.",
        ],
        "minimal": [
            f"{business_name}. Less noise, more value.",
            f"Simply better {industry}.",
            f"Do more with less.",
            f"Clarity in every detail.",
            f"Pure {industry}. Nothing more.",
        ],
        "bold": [
            f"{business_name} — We mean business.",
            f"Dominate your market.",
            f"Bold moves. Real results.",
            f"Built to win.",
            f"No limits. Just {business_name}.",
        ],
    }
    return templates.get(tone.lower(), templates["modern"])

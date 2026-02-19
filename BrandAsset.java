"""
BrandCraft AI Service — FastAPI
Handles: logo generation, color palette, tagline, typography, consistency check
"""
from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel
from typing import List, Optional
import time

from modules.logo_generator import generate_logo
from modules.color_palette import generate_palette
from modules.tagline_generator import generate_taglines
from modules.typography import recommend_typography
from modules.consistency_checker import validate_brand

app = FastAPI(title="BrandCraft AI Service", version="1.0.0")

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_methods=["*"],
    allow_headers=["*"],
)


class BrandInput(BaseModel):
    project_id: int
    business_name: str
    industry: str
    tone: str  # e.g. "modern", "playful", "luxury", "minimal"
    keywords: Optional[List[str]] = []
    target_audience: Optional[str] = ""


class BrandOutput(BaseModel):
    project_id: int
    logo: dict
    color_palette: dict
    taglines: List[str]
    typography: dict
    consistency_report: dict
    generation_time_ms: int


@app.get("/health")
def health():
    return {"status": "ok", "service": "BrandCraft AI"}


@app.post("/generate/full", response_model=BrandOutput)
def generate_full_brand(data: BrandInput):
    """Generate complete brand identity from business inputs."""
    start = time.time()
    try:
        logo = generate_logo(data.business_name, data.industry, data.tone)
        palette = generate_palette(data.industry, data.tone, data.keywords)
        taglines = generate_taglines(data.business_name, data.industry, data.tone, data.target_audience)
        typography = recommend_typography(data.tone, data.industry)
        consistency = validate_brand(logo, palette, typography)

        elapsed = int((time.time() - start) * 1000)
        return BrandOutput(
            project_id=data.project_id,
            logo=logo,
            color_palette=palette,
            taglines=taglines,
            typography=typography,
            consistency_report=consistency,
            generation_time_ms=elapsed
        )
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


@app.post("/generate/logo")
def logo_only(data: BrandInput):
    return generate_logo(data.business_name, data.industry, data.tone)


@app.post("/generate/palette")
def palette_only(data: BrandInput):
    return generate_palette(data.industry, data.tone, data.keywords)


@app.post("/generate/taglines")
def taglines_only(data: BrandInput):
    return {"taglines": generate_taglines(data.business_name, data.industry, data.tone, data.target_audience)}


@app.post("/generate/typography")
def typography_only(data: BrandInput):
    return recommend_typography(data.tone, data.industry)


@app.post("/validate")
def validate(logo: dict, palette: dict, typography: dict):
    return validate_brand(logo, palette, typography)

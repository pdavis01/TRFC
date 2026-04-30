from datetime import datetime, timezone
from typing import Optional

from fastapi import FastAPI
from pydantic import BaseModel, Field

app = FastAPI(title="TRFC API", version="0.1.0")


class LocationPing(BaseModel):
    user_id: str = Field(..., min_length=1)
    latitude: float
    longitude: float
    speed_mps: Optional[float] = None
    heading_deg: Optional[float] = None


@app.get("/health")
def health() -> dict:
    return {
        "status": "ok",
        "service": "trfc-backend",
        "time_utc": datetime.now(timezone.utc).isoformat(),
    }


@app.post("/v1/location/ping")
def location_ping(payload: LocationPing) -> dict:
    # Placeholder endpoint for Android app GPS updates.
    return {
        "accepted": True,
        "user_id": payload.user_id,
        "received_at": datetime.now(timezone.utc).isoformat(),
    }

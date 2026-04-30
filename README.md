# TRFC

Lightweight scaffold for an Android Auto app plus a Python backend.

## Structure

- `android/` - Android app (Kotlin, Android Auto UI and car APIs)
- `backend/` - Python API service (FastAPI)
- `docs/` - Notes and product/planning docs

## Why this setup

Android Auto production apps should use native Android tooling.
Python stays in the backend where it is simple and scalable.

## Development workflow

See `docs/DEV_WORKFLOW.md` for a lightweight two-tool workflow using VS Code and Android Studio.

## Quick start

### 1) Backend

Quickest option from repo root:

```powershell
.\scripts\start-backend.ps1
```

Manual option:

```powershell
cd backend
python -m venv .venv
.\.venv\Scripts\Activate.ps1
pip install -r requirements.txt
uvicorn app.main:app --reload --port 8000
```

Open http://127.0.0.1:8000/health

### 2) Android app

Open `android/` in Android Studio and create/import the app module there.
Use the Android for Cars App Library for Android Auto support.

## GitHub sync (when ready)

```powershell
git init -b main
git add .
git commit -m "chore: initial scaffold"
git remote add origin https://github.com/<your-user>/<your-repo>.git
git push -u origin main
```

## Next implementation milestones

1. Create Android app shell with Android Auto support.
2. Add location + map display in Android app.
3. Add authenticated API calls from Android app to backend.
4. Add optional vehicle data path (OBD-II or approved integrations).

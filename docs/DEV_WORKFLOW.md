# TRFC Developer Workflow

A simple two-tool workflow:

- VS Code for backend, docs, and Git
- Android Studio for Android app build, emulator, and device testing

## One-time setup

### 1) Install required tools

- Python 3.11+
- VS Code
- Android Studio (includes Android SDK and Emulator)

### 2) Android Studio setup

- Open Android Studio and install SDK components for current stable Android API
- Create one Android Virtual Device (Pixel class device is fine)

### 3) Backend setup (in VS Code terminal)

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
```

## Daily development loop

### Step A: Start backend in VS Code

From repo root:

```powershell
.\scripts\start-backend.ps1
```

Or manually:

```powershell
cd backend
.\.venv\Scripts\Activate.ps1
uvicorn app.main:app --reload --port 8000
```

- Keep this terminal running
- API auto-reloads on Python file save

### Step B: Run Android app in Android Studio

- Open the `android/` folder as the project
- Start emulator
- Click Run in Android Studio

### Step C: Make changes and validate quickly

- Backend change: save file and test endpoint immediately
- Android UI or logic change: use Apply Changes when available, otherwise Run

## Testing options

### Emulator testing

- Fastest for day-to-day development
- Validate UI, flow, and backend connectivity

### Real device testing

- Enable Developer Options and USB debugging on phone
- Connect by USB
- Select device in Android Studio and Run
- Use this for GPS behavior, permissions, and real performance checks

## Recommended split of work

- Use VS Code for all backend and repository tasks
- Use Android Studio only when building/running/debugging Android app features

## Common commands

From repo root:

```powershell
# backend run
cd backend
.\.venv\Scripts\Activate.ps1
uvicorn app.main:app --reload --port 8000
```

```powershell
# git quick check
git status -sb
```

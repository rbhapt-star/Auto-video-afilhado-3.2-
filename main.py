import os, uuid, subprocess, shutil
from pathlib import Path
from fastapi import FastAPI, UploadFile, File, Form, HTTPException
from fastapi.responses import FileResponse
from fastapi.middleware.cors import CORSMiddleware

ROOT = Path(os.getenv("DATA_DIR", "/tmp/autovideo"))
UPLOADS = ROOT / "uploads"
OUTPUTS = ROOT / "outputs"
UPLOADS.mkdir(parents=True, exist_ok=True)
OUTPUTS.mkdir(parents=True, exist_ok=True)

app = FastAPI(title="AutoVídeo 7.7 Backend", version="1.0.0")
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"], allow_credentials=False,
    allow_methods=["*"], allow_headers=["*"]
)

@app.get("/")
def home():
    return {"app": "AutoVídeo 7.7 Backend", "status": "online",
            "note": "Montagem automatizada de vídeo a partir de foto. Não é geração generativa de vídeo por IA."}

@app.get("/health")
def health():
    return {"ok": True, "service": "autovideo-77-backend"}

@app.post("/generate")
async def generate(
    photo: UploadFile = File(...),
    product_name: str = Form(""),
    price: str = Form(""),
    duration: int = Form(5)
):
    if not shutil.which("ffmpeg"):
        raise HTTPException(status_code=500, detail="FFmpeg não está instalado no servidor.")
    if duration not in range(5, 31):
        raise HTTPException(status_code=400, detail="A duração deve ser de 5 a 30 segundos.")
    ext = Path(photo.filename or "photo.jpg").suffix.lower()
    if ext not in {".jpg", ".jpeg", ".png", ".webp"}:
        raise HTTPException(status_code=400, detail="Envie uma imagem JPG, PNG ou WEBP.")
    job = uuid.uuid4().hex
    src = UPLOADS / f"{job}{ext}"
    out = OUTPUTS / f"{job}.mp4"
    data = await photo.read()
    if not data or len(data) > 15 * 1024 * 1024:
        raise HTTPException(status_code=400, detail="Imagem vazia ou maior que 15 MB.")
    src.write_bytes(data)

    # Vertical 1080x1920 video with gentle Ken Burns zoom and optional product text.
    safe_name = product_name.replace("\\", " ").replace(":", " ").strip()[:70]
    safe_price = price.replace("\\", " ").replace(":", " ").strip()[:30]
    draw = []
    if safe_name:
        escaped = safe_name.replace("'", r"\\'").replace("%", r"\\%")
        draw.append(f"drawtext=text='{escaped}':fontcolor=white:fontsize=54:borderw=3:bordercolor=black:x=(w-text_w)/2:y=h*0.72")
    if safe_price:
        escaped = safe_price.replace("'", r"\\'").replace("%", r"\\%")
        draw.append(f"drawtext=text='{escaped}':fontcolor=yellow:fontsize=58:borderw=3:bordercolor=black:x=(w-text_w)/2:y=h*0.82")
    vf = "scale=1200:2134:force_original_aspect_ratio=increase,crop=1080:1920,zoompan=z='min(zoom+0.0008,1.12)':d=1:s=1080x1920:fps=30,setsar=1"
    if draw:
        vf += "," + ",".join(draw)
    cmd = [
        "ffmpeg", "-y", "-loop", "1", "-i", str(src),
        "-vf", vf, "-t", str(duration), "-r", "30",
        "-c:v", "libx264", "-preset", "ultrafast", "-pix_fmt", "yuv420p",
        "-movflags", "+faststart", str(out)
    ]
    proc = subprocess.run(cmd, capture_output=True, text=True)
    if proc.returncode != 0 or not out.exists():
        raise HTTPException(status_code=500, detail="Falha ao montar vídeo: " + proc.stderr[-1200:])
    return FileResponse(out, media_type="video/mp4", filename="autovideo-77.mp4")

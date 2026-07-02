import os
import random
import requests
import psycopg2
# from datetime import datetime, timedelta
from datetime import datetime, timedelta
from zoneinfo import ZoneInfo
from flask import Flask, request, jsonify, render_template
from openai import OpenAI
from dotenv import load_dotenv

# ── LOAD ENV ───────────────────────────────────────────────────────
load_dotenv()

app = Flask(__name__)

# ── CONFIG ─────────────────────────────────────────────────────────
OPENAI_API_KEY = os.getenv("OPENAI_API_KEY")
TEXTMEBOT_API_KEY = os.getenv("TEXTMEBOT_API_KEY")
OFFICER_PHONE = os.getenv("OFFICER_PHONE")

DB_HOST = os.getenv("DB_HOST")
DB_NAME = os.getenv("DB_NAME")
DB_USER = os.getenv("DB_USER")
DB_PASSWORD = os.getenv("DB_PASSWORD")
DB_PORT = os.getenv("DB_PORT")

client = OpenAI(api_key=OPENAI_API_KEY)

# ── DB CONNECTION ──────────────────────────────────────────────────
def get_db_connection():
    return psycopg2.connect(
        host=DB_HOST,
        database=DB_NAME,
        user=DB_USER,
        password=DB_PASSWORD,
        port=DB_PORT
    )

# ✅ CREATE TABLE
def create_table_if_not_exists():
    conn = get_db_connection()
    cur = conn.cursor()

    cur.execute("""
        CREATE TABLE IF NOT EXISTS complaints (
            id SERIAL PRIMARY KEY,
            name VARCHAR(100),
            phone VARCHAR(15),
            street TEXT,
            complaint_text TEXT,
            created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        );
    """)

    conn.commit()
    cur.close()
    conn.close()
    print("✅ Table ready")

# ── OTP STORE ──────────────────────────────────────────────────────
otp_store = {}

def generate_otp():
    return str(random.randint(100000, 999999))

def send_otp_whatsapp(phone, otp):
    message = f"Your OTP is {otp}. Do not share it."

    url = "https://api.textmebot.com/send.php"
    params = {
        "recipient": phone,
        "apikey": TEXTMEBOT_API_KEY,
        "text": message
    }

    try:
        res = requests.get(url, params=params, timeout=10)
        print("OTP SENT:", res.text)
    except Exception as e:
        print("OTP ERROR:", str(e))

# ── TRANSCRIPTION ──────────────────────────────────────────────────
def transcribe_audio(audio_file):
    audio_bytes = audio_file.read()

    print("🎤 File name:", audio_file.filename)
    print("📦 File size:", len(audio_bytes))

    if len(audio_bytes) == 0:
        return ""

    try:
        transcript = client.audio.transcriptions.create(
            model="whisper-1",
            file=(audio_file.filename, audio_bytes)
        )
        text = transcript.text.strip()
        print("📝 TRANSCRIPTION:", text)
        return text
    except Exception as e:
        print("❌ TRANSCRIPTION ERROR:", str(e))
        return ""

# ── WHATSAPP SEND ──────────────────────────────────────────────────
def send_whatsapp(message: str):
    url = "https://api.textmebot.com/send.php"

    params = {
        "recipient": OFFICER_PHONE,
        "apikey": TEXTMEBOT_API_KEY,
        "text": message
    }

    try:
        res = requests.get(url, params=params, timeout=10)
        print("Complaint sent:", res.text)
        return res.status_code == 200
    except Exception as e:
        print("WHATSAPP ERROR:", str(e))
        return False

# ── FORMAT MESSAGE ─────────────────────────────────────────────────
def format_complaint(name, phone, street, text):
    # now = datetime.now().strftime("%d/%m/%Y %H:%M")
    now = datetime.now(ZoneInfo("Asia/Kolkata")).strftime("%d/%m/%Y %H:%M")
    return (
        f"📢 *Ward Complaint*\n"
        f"━━━━━━━━━━━━━━━━━━━\n"
        f"👤 Name: {name}\n"
        f"📱 Phone: {phone}\n"
        f"🏘️ Street: {street}\n"
        f"🕐 Time: {now}\n"
        f"━━━━━━━━━━━━━━━━━━━\n"
        f"📝 Complaint:\n{text}"
    )

# ── ROUTES ─────────────────────────────────────────────────────────

@app.route("/")
def index():
    return render_template("index.html")

# 🔐 SEND OTP
@app.route("/send-otp", methods=["POST"])
def send_otp():
    data = request.json
    phone = data.get("phone")

    if not phone:
        return jsonify({"ok": False, "error": "Phone required"}), 400

    otp = generate_otp()

    otp_store[phone] = {
        "otp": otp,
        "expires": datetime.now() + timedelta(minutes=5)
    }

    send_otp_whatsapp(phone, otp)
    print(f"OTP for {phone}: {otp}")

    return jsonify({"ok": True})

# 🔐 VERIFY OTP
@app.route("/verify-otp", methods=["POST"])
def verify_otp():
    data = request.json
    phone = data.get("phone")
    user_otp = data.get("otp")

    record = otp_store.get(phone)

    if not record:
        return jsonify({"ok": False, "error": "No OTP"}), 400

    if datetime.now() > record["expires"]:
        return jsonify({"ok": False, "error": "Expired"}), 400

    if record["otp"] == user_otp:
        return jsonify({"ok": True})
    else:
        return jsonify({"ok": False, "error": "Invalid"}), 400

# 📝 SUBMIT COMPLAINT
@app.route("/submit", methods=["POST"])
def submit():
    try:
        name = request.form.get("name", "").strip()
        phone = request.form.get("phone", "").strip()
        street = request.form.get("street", "").strip()

        if not name or not phone or not street:
            return jsonify({"ok": False, "error": "Missing fields"}), 400

        if "audio" not in request.files:
            return jsonify({"ok": False, "error": "No audio"}), 400

        audio = request.files["audio"]

        text = transcribe_audio(audio)

        if not text:
            text = "⚠️ Could not understand audio"

        # 🖥️ Terminal log
        print("\n" + "="*50)
        print("📢 NEW COMPLAINT RECEIVED")
        print(f"👤 Name   : {name}")
        print(f"📱 Phone  : {phone}")
        print(f"🏘️ Street : {street}")
        print(f"📝 Complaint: {text}")
        print("="*50 + "\n")

        # 💾 Save to DB
        conn = get_db_connection()
        cur = conn.cursor()

        cur.execute("""
            INSERT INTO complaints (name, phone, street, complaint_text)
            VALUES (%s, %s, %s, %s)
        """, (name, phone, street, text))

        conn.commit()
        cur.close()
        conn.close()

        print("✅ Saved to DB")

        # 📲 WhatsApp
        message = format_complaint(name, phone, street, text)
        send_whatsapp(message)

        # ✅ IMPORTANT FIX (for APK)
        return jsonify({
            "ok": True,
            "transcription": text,
            "message": "Complaint submitted successfully!"
        })

    except Exception as e:
        print("ERROR:", str(e))
        return jsonify({"ok": False, "error": str(e)}), 500

# 📜 HISTORY API (🔥 VERY IMPORTANT)
@app.route("/history", methods=["GET"])
def history():
    try:
        phone = request.args.get("phone")

        conn = get_db_connection()
        cur = conn.cursor()

        cur.execute("""
            SELECT name, street, complaint_text, created_at
            FROM complaints
            WHERE phone = %s
            ORDER BY created_at DESC
        """, (phone,))

        rows = cur.fetchall()

        cur.close()
        conn.close()

        data = []
        for row in rows:
            data.append({
                "name": row[0],
                "street": row[1],
                "complaint_text": row[2],
                "created_at": row[3].strftime("%d/%m/%Y %H:%M")
            })

        return jsonify({"ok": True, "data": data})

    except Exception as e:
        print("HISTORY ERROR:", str(e))
        return jsonify({"ok": False, "error": str(e)}), 500

# # ── RUN ────────────────────────────────────────────────────────────
# if __name__ == "__main__":
#     create_table_if_not_exists()
#     app.run(host="0.0.0.0", port=5050, debug=True)


# ── INITIALIZE DATABASE ────────────────────────────────────────────
# This runs when Gunicorn imports the application on Render.
create_table_if_not_exists()

# ── RUN (Local Development Only) ───────────────────────────────────
if __name__ == "__main__":
    app.run(host="0.0.0.0", port=5050, debug=True)

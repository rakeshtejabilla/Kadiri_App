import { useState } from "react";

const complaints = [
  {
    id: 1,
    name: "రవి కుమార్",
    phone: "+91 98765 43210",
    street: "గాంధీ నగర్",
    time: "Today, 9:14 AM",
    text: "మా వీధిలో నీళ్ళు నిలబడి దోమలు పెరుగుతున్నాయి. గత మూడు వారాలుగా ఇది జరుగుతోంది. పిల్లలకి జ్వరం వస్తోంది. దయచేసి డ్రెయినేజ్ సరిచేయండి.",
    read: true,
  },
  {
    id: 2,
    name: "Lakshmi Devi",
    phone: "+91 87654 32109",
    street: "అంబేద్కర్ నగర్",
    time: "Today, 10:41 AM",
    text: "The streetlight near my house has not been working for two weeks. It is very dark at night and women feel unsafe walking. Please fix it urgently.",
    read: true,
  },
  {
    id: 3,
    name: "మహేష్ రెడ్డి",
    phone: "+91 76543 21098",
    street: "నెహ్రూ కాలనీ",
    time: "Today, 11:58 AM",
    text: "మా కాలనీలో తాగునీరు రెండు రోజులనుండి రావట్లేదు. పైపులైన్ లీక్ అవుతోందని అనిపిస్తోంది. పిల్లలకి, వృద్ధులకి చాలా కష్టంగా ఉంది.",
    read: false,
  },
  {
    id: 4,
    name: "Sunitha B.",
    phone: "+91 65432 10987",
    street: "నరసింహ స్వామి వీధి",
    time: "Today, 2:03 PM",
    text: "Garbage has not been collected for 5 days on our street. The pile is near the temple entrance and smells very bad. Tourists are also complaining.",
    read: false,
  },
  {
    id: 5,
    name: "అర్జున్ నాయక్",
    phone: "+91 54321 09876",
    street: "బస్ స్టాండ్ వీధి",
    time: "2:47 PM",
    text: "బస్ స్టాండ్ దగ్గర రోడ్డు పెద్ద గుంత పడింది. ఆటో కి యాక్సిడెంట్ అయింది ఈ రోజు. వెంటనే మరమ్మత్తు చేయించాలి.",
    read: false,
  },
];

function formatMsg(c) {
  return `📢 *వార్డ్ 20 ఫిర్యాదు / Ward 20 Complaint*
━━━━━━━━━━━━━━━━━━━
👤 పేరు: ${c.name}
📱 ఫోన్: ${c.phone}
🏘️ వీధి: ${c.street}
🕐 సమయం: ${c.time}
━━━━━━━━━━━━━━━━━━━
📝 ఫిర్యాదు:
${c.text}`;
}

function PhoneFrame({ children }) {
  return (
    <div style={{
      width: 340,
      background: "#111",
      borderRadius: 40,
      padding: "10px 8px",
      boxShadow: "0 30px 80px rgba(0,0,0,0.7), inset 0 0 0 1px #333",
      flexShrink: 0,
    }}>
      {/* notch */}
      <div style={{ display:"flex", justifyContent:"center", marginBottom: 6 }}>
        <div style={{ width: 100, height: 28, background: "#000", borderRadius: 20, display:"flex", alignItems:"center", justifyContent:"center", gap: 6 }}>
          <div style={{ width: 10, height: 10, borderRadius:"50%", background:"#222" }}/>
          <div style={{ width: 60, height: 8, borderRadius: 4, background:"#1a1a1a" }}/>
        </div>
      </div>
      <div style={{ borderRadius: 28, overflow: "hidden", background: "#fff" }}>
        {children}
      </div>
      {/* home bar */}
      <div style={{ display:"flex", justifyContent:"center", marginTop: 10 }}>
        <div style={{ width: 100, height: 4, background:"#333", borderRadius: 2 }}/>
      </div>
    </div>
  );
}

function WaHeader() {
  return (
    <div style={{ background: "#075E54", color: "#fff", padding: "10px 14px", display:"flex", alignItems:"center", gap: 10 }}>
      <div style={{ fontSize: 18 }}>←</div>
      <div style={{ width: 36, height: 36, borderRadius:"50%", background:"#128C7E", display:"flex", alignItems:"center", justifyContent:"center", fontSize: 16, fontWeight: 700 }}>W</div>
      <div style={{ flex: 1 }}>
        <div style={{ fontWeight: 700, fontSize: 14 }}>వార్డ్ 20 ఫిర్యాదులు</div>
        <div style={{ fontSize: 11, opacity: 0.8 }}>Ward 20 Bot · 5 messages</div>
      </div>
      <div style={{ fontSize: 18, opacity: 0.7 }}>⋮</div>
    </div>
  );
}

function WaBubble({ complaint, isSelected, onClick }) {
  return (
    <div
      onClick={onClick}
      style={{
        display: "flex",
        justifyContent: "flex-start",
        padding: "4px 10px",
        cursor: "pointer",
      }}
    >
      <div style={{
        background: isSelected ? "#dcf8c6" : "#fff",
        borderRadius: "0 12px 12px 12px",
        padding: "8px 10px",
        maxWidth: 260,
        boxShadow: isSelected
          ? "0 2px 8px rgba(37,211,102,0.25)"
          : "0 1px 3px rgba(0,0,0,0.12)",
        border: isSelected ? "1.5px solid #25d366" : "1px solid #ececec",
        transition: "all 0.2s",
        position: "relative",
      }}>
        {/* unread dot */}
        {!complaint.read && (
          <div style={{
            position:"absolute", top: -4, right: -4,
            width: 10, height: 10, borderRadius:"50%",
            background:"#25d366", border:"2px solid #ece5dd",
          }}/>
        )}
        <div style={{ fontWeight: 700, fontSize: 12, color: "#128C7E", marginBottom: 3 }}>
          📢 Ward 20 Complaint
        </div>
        <div style={{ fontSize: 11.5, color: "#333", lineHeight: 1.5, fontFamily: "monospace", whiteSpace:"pre-line", wordBreak:"break-word" }}>
          {`👤 ${complaint.name}\n📱 ${complaint.phone}\n🏘️ ${complaint.street}`}
        </div>
        <div style={{ fontSize: 10, color: "#999", textAlign:"right", marginTop: 4, display:"flex", justifyContent:"space-between", alignItems:"center" }}>
          <span style={{ color: "#b0b0b0", fontStyle:"italic", fontSize: 10 }}>tap to expand</span>
          <span>{complaint.time} ✓✓</span>
        </div>
      </div>
    </div>
  );
}

function DetailPanel({ complaint, onClose }) {
  const [replied, setReplied] = useState(false);
  const [replyText, setReplyText] = useState("");

  if (!complaint) return (
    <div style={{ flex: 1, display:"flex", flexDirection:"column", alignItems:"center", justifyContent:"center", color:"#aaa", gap: 12, padding: 40 }}>
      <div style={{ fontSize: 40 }}>👆</div>
      <div style={{ textAlign:"center", fontSize: 14, lineHeight: 1.6 }}>
        Select a complaint from the phone<br/>to see the full message
      </div>
    </div>
  );

  return (
    <div style={{ flex: 1, display:"flex", flexDirection:"column", background:"#fff", borderRadius: 16, border:"1px solid #eee", overflow:"hidden", maxWidth: 420 }}>
      {/* header */}
      <div style={{ background:"#075E54", color:"#fff", padding:"14px 18px", display:"flex", alignItems:"center", gap: 10 }}>
        <button onClick={onClose} style={{ background:"none", border:"none", color:"#fff", fontSize: 18, cursor:"pointer", padding: 0 }}>←</button>
        <div>
          <div style={{ fontWeight: 700, fontSize: 15 }}>{complaint.name}</div>
          <div style={{ fontSize: 11, opacity: 0.8 }}>{complaint.phone}</div>
        </div>
      </div>

      {/* message body */}
      <div style={{ flex: 1, padding: 18, background:"#ece5dd", overflowY:"auto" }}>
        <div style={{ background:"#fff", borderRadius:"0 14px 14px 14px", padding:"12px 14px", boxShadow:"0 1px 3px rgba(0,0,0,0.1)", maxWidth: 340 }}>
          <div style={{ fontFamily:"monospace", fontSize: 13, color:"#111", lineHeight: 1.8, whiteSpace:"pre-line", wordBreak:"break-word" }}>
            {formatMsg(complaint)}
          </div>
          <div style={{ fontSize: 10, color:"#999", textAlign:"right", marginTop: 8 }}>
            {complaint.time} ✓✓
          </div>
        </div>

        {replied && (
          <div style={{ display:"flex", justifyContent:"flex-end", marginTop: 12 }}>
            <div style={{ background:"#dcf8c6", borderRadius:"14px 0 14px 14px", padding:"10px 14px", maxWidth: 280, boxShadow:"0 1px 3px rgba(0,0,0,0.1)" }}>
              <div style={{ fontSize: 13, color:"#111" }}>{replyText}</div>
              <div style={{ fontSize: 10, color:"#999", textAlign:"right", marginTop: 4 }}>now ✓</div>
            </div>
          </div>
        )}
      </div>

      {/* action bar */}
      <div style={{ padding:"12px 14px", borderTop:"1px solid #eee", background:"#f9f9f9" }}>
        {!replied ? (
          <div>
            <div style={{ fontSize: 11, color:"#888", marginBottom: 8 }}>Quick replies:</div>
            <div style={{ display:"flex", flexWrap:"wrap", gap: 6, marginBottom: 10 }}>
              {[
                "Noted. Will take action within 48 hrs.",
                "Team dispatched. Thank you.",
                "Under review. Will update soon.",
                "తప్పకుండా పరిష్కరిస్తాం."
              ].map(r => (
                <button key={r} onClick={() => { setReplyText(r); setReplied(true); }}
                  style={{ background:"#e8f5e9", border:"1px solid #a5d6a7", borderRadius: 20, padding:"5px 12px", fontSize: 11.5, color:"#2e7d32", cursor:"pointer" }}>
                  {r}
                </button>
              ))}
            </div>
            <div style={{ display:"flex", gap: 8 }}>
              <input
                placeholder="Type a reply..."
                style={{ flex: 1, border:"1px solid #ddd", borderRadius: 20, padding:"8px 14px", fontSize: 13, outline:"none" }}
                onKeyDown={e => { if(e.key==="Enter" && e.target.value.trim()) { setReplyText(e.target.value); setReplied(true); }}}
              />
              <button style={{ background:"#075E54", color:"#fff", border:"none", borderRadius:"50%", width: 36, height: 36, fontSize: 16, cursor:"pointer" }}>➤</button>
            </div>
          </div>
        ) : (
          <div style={{ display:"flex", alignItems:"center", gap: 10 }}>
            <div style={{ flex: 1, fontSize: 13, color:"#128C7E" }}>✓ Reply sent</div>
            <button onClick={() => setReplied(false)} style={{ background:"none", border:"1px solid #ddd", borderRadius: 8, padding:"6px 12px", fontSize: 12, cursor:"pointer", color:"#666" }}>Reset</button>
          </div>
        )}
      </div>
    </div>
  );
}

export default function App() {
  const [selected, setSelected] = useState(null);

  return (
    <div style={{
      minHeight: "100vh",
      background: "linear-gradient(135deg, #0f2027, #203a43, #2c5364)",
      display: "flex",
      flexDirection: "column",
      alignItems: "center",
      padding: "32px 16px 40px",
      fontFamily: "'Segoe UI', sans-serif",
      gap: 20,
    }}>
      <div style={{ textAlign:"center", marginBottom: 8 }}>
        <div style={{ color:"#a0c4c0", fontSize: 12, letterSpacing:"0.1em", textTransform:"uppercase", marginBottom: 6 }}>Admin / Receiver View</div>
        <div style={{ color:"#fff", fontSize: 22, fontWeight: 700 }}>What the Ward Representative Sees</div>
        <div style={{ color:"#7da8a4", fontSize: 13, marginTop: 4 }}>WhatsApp messages from the grievance system</div>
      </div>

      <div style={{ display:"flex", gap: 32, alignItems:"flex-start", flexWrap:"wrap", justifyContent:"center", width:"100%", maxWidth: 820 }}>

        {/* Phone */}
        <PhoneFrame>
          {/* WA UI */}
          <div style={{ background:"#ece5dd", minHeight: 540 }}>
            <WaHeader />
            {/* date stamp */}
            <div style={{ textAlign:"center", margin:"10px 0 6px" }}>
              <span style={{ background:"rgba(0,0,0,0.12)", color:"#555", fontSize: 11, borderRadius: 8, padding:"3px 10px" }}>Today</span>
            </div>
            <div style={{ paddingBottom: 8 }}>
              {complaints.map(c => (
                <WaBubble
                  key={c.id}
                  complaint={c}
                  isSelected={selected?.id === c.id}
                  onClick={() => setSelected(c)}
                />
              ))}
            </div>
          </div>
          {/* WA input bar */}
          <div style={{ background:"#f0f0f0", padding:"8px 10px", display:"flex", alignItems:"center", gap: 8 }}>
            <div style={{ flex: 1, background:"#fff", borderRadius: 24, padding:"8px 14px", fontSize: 12, color:"#999" }}>Message</div>
            <div style={{ width: 36, height: 36, borderRadius:"50%", background:"#075E54", display:"flex", alignItems:"center", justifyContent:"center", color:"#fff", fontSize: 16 }}>🎤</div>
          </div>
        </PhoneFrame>

        {/* Detail panel */}
        <DetailPanel complaint={selected} onClose={() => setSelected(null)} />
      </div>

      {/* legend */}
      <div style={{ color:"#5a8a87", fontSize: 12, textAlign:"center", marginTop: 4, maxWidth: 500, lineHeight: 1.6 }}>
        Tap any complaint bubble on the phone to see the full message.<br/>
        Use quick replies or type a custom response.
      </div>
    </div>
  );
}

"""Draw the TutorMind use case diagram as a standard UML SVG."""
import math

W, H = 980, 640
out = [f'<svg xmlns="http://www.w3.org/2000/svg" width="{W}" height="{H}" viewBox="0 0 {W} {H}" '
       'font-family="Helvetica, Arial, sans-serif">',
       '<defs><marker id="open" viewBox="0 0 12 12" refX="11" refY="6" markerWidth="11" markerHeight="11" '
       'orient="auto"><path d="M1,1 L11,6 L1,11" fill="none" stroke="#222" stroke-width="1.4"/></marker></defs>',
       f'<rect width="{W}" height="{H}" fill="white"/>',
       '<text x="490" y="26" text-anchor="middle" font-size="15">UC-0  TutorMind use case diagram</text>']

# system boundary
bx, by, bw, bh = 210, 48, 740, 572
out.append(f'<rect x="{bx}" y="{by}" width="{bw}" height="{bh}" fill="none" stroke="#222" stroke-width="1.4"/>')
out.append(f'<text x="{bx + bw/2}" y="{by + 22}" text-anchor="middle" font-size="14" font-weight="bold">TutorMind</text>')

# actor (stick figure)
ax, ay = 95, 300
out.append(f'<circle cx="{ax}" cy="{ay-46}" r="13" fill="white" stroke="#222" stroke-width="1.6"/>'
           f'<line x1="{ax}" y1="{ay-33}" x2="{ax}" y2="{ay+8}" stroke="#222" stroke-width="1.6"/>'
           f'<line x1="{ax-24}" y1="{ay-18}" x2="{ax+24}" y2="{ay-18}" stroke="#222" stroke-width="1.6"/>'
           f'<line x1="{ax}" y1="{ay+8}" x2="{ax-18}" y2="{ay+38}" stroke="#222" stroke-width="1.6"/>'
           f'<line x1="{ax}" y1="{ay+8}" x2="{ax+18}" y2="{ay+38}" stroke="#222" stroke-width="1.6"/>'
           f'<text x="{ax}" y="{ay+58}" text-anchor="middle" font-size="14">Student</text>')

RX, RY = 118, 30
ucs = {
    "UC01": (420, 105, "UC-01", "Complete initial diagnostic"),
    "UC02": (420, 185, "UC-02", "Practice questions by topic"),
    "UC03": (420, 265, "UC-03", "Follow recommended practice"),
    "UC04": (420, 345, "UC-04", "Review mistakes"),
    "UC05": (500, 445, "UC-05", "View progress summary"),
    "UC08": (370, 555, "UC-08", "Clear learning records"),
    "UC06": (790, 225, "UC-06", "Answer question and"),
    "UC07": (790, 420, "UC-07", "Request hint"),
}
second = {"UC06": "rate confidence"}

def edge_point(cx, cy, tx, ty, rx=RX, ry=RY):
    """Point on the ellipse border in the direction of (tx, ty)."""
    ang = math.atan2(ty - cy, tx - cx)
    t = math.atan2(math.sin(ang) * rx, math.cos(ang) * ry)
    return cx + rx * math.cos(t), cy + ry * math.sin(t)

# actor associations (solid lines, no arrowheads)
for k in ["UC01", "UC02", "UC03", "UC04", "UC05", "UC08"]:
    cx, cy = ucs[k][0], ucs[k][1]
    ex, ey = edge_point(cx, cy, ax + 30, ay - 15)
    out.append(f'<line x1="{ax+30}" y1="{ay-15}" x2="{ex:.1f}" y2="{ey:.1f}" stroke="#222" stroke-width="1.3"/>')

def dashed(a, b, label, lx_off=0, ly_off=-6, frac=0.5):
    x1, y1 = edge_point(ucs[a][0], ucs[a][1], ucs[b][0], ucs[b][1])
    x2, y2 = edge_point(ucs[b][0], ucs[b][1], ucs[a][0], ucs[a][1])
    out.append(f'<line x1="{x1:.1f}" y1="{y1:.1f}" x2="{x2:.1f}" y2="{y2:.1f}" stroke="#222" stroke-width="1.3" '
               'stroke-dasharray="7,5" marker-end="url(#open)"/>')
    lx, ly = x1 + (x2 - x1) * frac + lx_off, y1 + (y2 - y1) * frac + ly_off
    out.append(f'<text x="{lx:.1f}" y="{ly:.1f}" text-anchor="middle" font-size="12" fill="#222">{label}</text>')

# include: base use case -> included use case
dashed("UC01", "UC06", "«include»", frac=0.42, ly_off=-8)
dashed("UC02", "UC06", "«include»", frac=0.42, ly_off=-6)
dashed("UC03", "UC06", "«include»", frac=0.42, ly_off=-6)
dashed("UC04", "UC06", "«include»", frac=0.40, ly_off=16)
# extend: extending use case -> base use case
dashed("UC07", "UC06", "«extend»", lx_off=-38, ly_off=4, frac=0.5)
out.append('<text x="802" y="330" font-size="11.5" fill="#222">[condition: not in the</text>'
           '<text x="802" y="345" font-size="11.5" fill="#222">initial diagnostic]</text>')

for k, (cx, cy, num, name) in ucs.items():
    out.append(f'<ellipse cx="{cx}" cy="{cy}" rx="{RX}" ry="{RY}" fill="white" stroke="#222" stroke-width="1.4"/>')
    if k in second:
        out.append(f'<text x="{cx}" y="{cy-9}" text-anchor="middle" font-size="12" font-weight="bold">{num}</text>'
                   f'<text x="{cx}" y="{cy+6}" text-anchor="middle" font-size="12.5">{name}</text>'
                   f'<text x="{cx}" y="{cy+21}" text-anchor="middle" font-size="12.5">{second[k]}</text>')
    else:
        out.append(f'<text x="{cx}" y="{cy-4}" text-anchor="middle" font-size="12" font-weight="bold">{num}</text>'
                   f'<text x="{cx}" y="{cy+13}" text-anchor="middle" font-size="12.5">{name}</text>')
out.append('</svg>')
open("use-cases.svg", "w").write("\n".join(out))
print("ok")

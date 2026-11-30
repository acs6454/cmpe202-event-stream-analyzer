"""Generates docs/class-diagram.svg (hand-laid-out UML class diagram, no external tools).

Run:  python3 docs/build/gen_diagram.py
"""
from html import escape
from pathlib import Path

CW = 5.6          # approx char width at 10px mono-ish font, for sizing only
LINE = 12.5
OUT = Path(__file__).resolve().parent.parent / "class-diagram.svg"

COLORS = {
    "strategy": ("#e8f0fb", "#3d6fb6"),
    "cor": ("#fdf0e3", "#c06a14"),
    "factory": ("#e7f5ea", "#2e8540"),
    "model": ("#f4f4f4", "#777777"),
    "tm": ("#f1e9fb", "#7a4bb5"),
    "plain": ("#fafafa", "#999999"),
}

parts = []
boxes = {}


def text(x, y, s, size=10, anchor="start", weight="normal", style="normal", fill="#111", underline=False):
    deco = ' text-decoration="underline"' if underline else ""
    parts.append(
        f'<text x="{x:.1f}" y="{y:.1f}" font-size="{size}" text-anchor="{anchor}" '
        f'font-weight="{weight}" font-style="{style}" fill="{fill}"{deco}>{escape(s)}</text>')


def package(x, y, w, h, name, kind="plain", badge=None, badge2=None):
    fill, stroke = COLORS[kind]
    tab_w = max(60, len(name) * 6.5 + 16)
    parts.append(f'<rect x="{x}" y="{y-16}" width="{tab_w}" height="16" fill="{fill}" stroke="{stroke}" stroke-width="1.2"/>')
    parts.append(f'<rect x="{x}" y="{y}" width="{w}" height="{h}" fill="{fill}" stroke="{stroke}" stroke-width="1.2"/>')
    text(x + 8, y - 4, name, size=10.5, weight="bold", fill=stroke)
    if badge:
        bw = len(badge) * 5.9 + 14
        parts.append(f'<rect x="{x+w-bw-6}" y="{y+5}" width="{bw}" height="15" rx="7.5" fill="{stroke}"/>')
        text(x + w - bw / 2 - 6, y + 15.5, badge, size=9, anchor="middle", weight="bold", fill="#fff")
    if badge2:
        tfill, tstroke = COLORS["tm"]
        bw = len(badge2) * 5.9 + 14
        parts.append(f'<rect x="{x+w-bw-6}" y="{y+23}" width="{bw}" height="15" rx="7.5" fill="{tstroke}"/>')
        text(x + w - bw / 2 - 6, y + 33.5, badge2, size=9, anchor="middle", weight="bold", fill="#fff")


def cls(key, x, y, w, name, stereo=None, attrs=(), ops=(), abstract=False, italic_ops=(), static_ops=False):
    head = 18 + (12 if stereo else 0)
    ah = (len(attrs) * LINE + 6) if attrs else 6
    oh = (len(ops) * LINE + 6) if ops else (0 if not attrs else 6)
    if not attrs and not ops:
        ah, oh = 0, 0
    h = head + ah + oh
    parts.append(f'<rect x="{x}" y="{y}" width="{w}" height="{h}" fill="#fff" stroke="#333" stroke-width="1"/>')
    cy = y + 12
    if stereo:
        text(x + w / 2, cy, f"«{stereo}»", size=9, anchor="middle", fill="#444")
        cy += 12
    text(x + w / 2, cy + (1 if stereo else 1), name, size=10.5, anchor="middle", weight="bold",
         style="italic" if abstract else "normal")
    yy = y + head
    if attrs or ops:
        parts.append(f'<line x1="{x}" y1="{yy}" x2="{x+w}" y2="{yy}" stroke="#333" stroke-width="0.8"/>')
        for i, a in enumerate(attrs):
            text(x + 5, yy + 11 + i * LINE, a, size=9.5)
        yy += ah
        parts.append(f'<line x1="{x}" y1="{yy}" x2="{x+w}" y2="{yy}" stroke="#333" stroke-width="0.8"/>')
        for i, o in enumerate(ops):
            text(x + 5, yy + 11 + i * LINE, o, size=9.5,
                 style="italic" if o in italic_ops else "normal", underline=static_ops)
    b = dict(x=x, y=y, w=w, h=h, cx=x + w / 2, cy=y + h / 2, r=x + w, b=y + h)
    boxes[key] = b
    return b


def path(d, dashed=False, end=None, start=None):
    dash = ' stroke-dasharray="5,3"' if dashed else ""
    me = f' marker-end="url(#{end})"' if end else ""
    ms = f' marker-start="url(#{start})"' if start else ""
    parts.append(f'<path d="{d}" fill="none" stroke="#333" stroke-width="1"{dash}{me}{ms}/>')


def label(x, y, s, anchor="start", italic=False):
    text(x, y, s, size=9, anchor=anchor, style="italic" if italic else "normal", fill="#333")


def tree(parent, children, trunk_x, realize=False):
    """Generalisation drawn as a trunk with one hollow triangle under the parent."""
    py = parent["b"]
    path(f"M{trunk_x},{py+11} V{children[-1]['cy']}", dashed=realize)
    parts.append(f'<polygon points="{trunk_x},{py} {trunk_x-6},{py+11} {trunk_x+6},{py+11}" fill="#fff" stroke="#333"/>')
    for c in children:
        path(f"M{trunk_x},{c['cy']} H{c['x']}", dashed=realize)


# ---------------------------------------------------------------- layout
W, H = 1050, 800
T = 34  # top offset for title / legend

# Title + legend
text(10, 16, "Event Stream Analyzer — UML Class Diagram", size=14, weight="bold")
lx = 430
for kind, lab in (("strategy", "Strategy"), ("cor", "Chain of Responsibility"),
                  ("tm", "Template Method"), ("factory", "Factory"), ("model", "Domain model")):
    fill, stroke = COLORS[kind]
    parts.append(f'<rect x="{lx}" y="5" width="14" height="12" fill="{fill}" stroke="{stroke}"/>')
    text(lx + 19, 15, lab, size=9.5)
    lx += 30 + len(lab) * 5.6

# Row 1 ---------------------------------------------------------------
package(10, T + 16, 355, 132, "cli")
cli_opts = cls("CliOptions", 22, T + 28, 135, "CliOptions", stereo="record",
               attrs=["+inputFile : Path", "+outDir : Path"], ops=["+parse(args) : CliOptions"])
cli_exc = cls("CliException", 22, cli_opts["b"] + 12, 135, "CliException")
main = cls("Main", 212, T + 40, 145, "Main", ops=["+main(args : String[])", "+run(args, out, err) : int"],
           static_ops=True)

factory = cls("AnalyzerFactory", 400, T + 46, 190, "AnalyzerFactory", stereo="Factory",
              ops=["+createDefault() : EventStreamAnalyzer"], static_ops=True)
esa = cls("EventStreamAnalyzer", 650, T + 22, 265, "EventStreamAnalyzer",
          attrs=["-linesRead : long", "-linesClassified : long"],
          ops=["+main(args : String[])  «JAR entry»", "+process(line : String)", "+processFile(input : Path)",
               "+results() : Map<String, Map<String,Object>>", "+writeResults(outDir : Path) : List<Path>"])

path(f"M{main['x']},{main['cy']} H{cli_opts['r']}", dashed=True, end="open")
label((main["x"] + cli_opts["r"]) / 2, main["cy"] - 4, "«parses»", anchor="middle")
path(f"M{cli_opts['cx']},{cli_opts['b']} V{cli_exc['y']}", dashed=True, end="open")
label(cli_opts["cx"] + 5, cli_opts["b"] + 9, "«throws»")
path(f"M{main['r']},{main['cy']} H{factory['x']}", dashed=True, end="open")
label((main["r"] + factory["x"]) / 2, main["cy"] - 4, "«uses»", anchor="middle")
path(f"M{factory['r']},{factory['cy']} H{esa['x']}", dashed=True, end="open")
label((factory["r"] + esa["x"]) / 2, factory["cy"] - 4, "«creates»", anchor="middle")

# Row 2 ---------------------------------------------------------------
R2 = T + 205
package(10, R2, 200, 150, "parser", "strategy", "Strategy")
lp = cls("LineParser", 22, R2 + 30, 178, "LineParser", stereo="interface",
         ops=["+parse(line) : Optional<Map>"])
kvp = cls("KeyValueLineParser", 22, R2 + 110, 178, "KeyValueLineParser")
path(f"M{kvp['cx']},{kvp['y']} V{lp['b']+11}", dashed=True)
parts.append(f'<polygon points="{lp["cx"]},{lp["b"]} {lp["cx"]-6},{lp["b"]+11} {lp["cx"]+6},{lp["b"]+11}" fill="#fff" stroke="#333"/>')

package(225, R2, 300, 276, "classifier", "cor", "Chain of Responsibility", "Template Method")
rc = cls("RecordClassifier", 237, R2 + 48, 258, "RecordClassifier", stereo="abstract", abstract=True,
         attrs=["-next : RecordClassifier"],
         ops=["+linkWith(next) : RecordClassifier", "+classify(fields) : Optional<EventRecord> {final}",
              "#tryClassify(fields) : Optional<EventRecord>"],
         italic_ops=("#tryClassify(fields) : Optional<EventRecord>",))
sub_y = rc["b"] + 26
c1 = cls("SRC", 285, sub_y, 200, "SensorReadingClassifier")
c2 = cls("DEC", 285, sub_y + 34, 200, "DeviceEventClassifier")
c3 = cls("ARC", 285, sub_y + 68, 200, "AccessRecordClassifier")
tree(rc, [c1, c2, c3], 262)
# self-association "next"
path(f"M{rc['r']},{rc['y']+22} H{rc['r']+16} V{rc['y']+58} H{rc['r']}", end="open")
label(rc["r"] - 2, rc["y"] + 18, "next 0..1", anchor="end")

package(540, R2, 285, 345, "aggregator", "strategy", "Strategy", "Template Method")
agg = cls("Aggregator", 552, R2 + 48, 260, "Aggregator", stereo="interface",
          ops=["+name() : String", "+accepts(r : EventRecord) : boolean", "+add(r : EventRecord)",
               "+result() : Map<String,Object>"])
ta = cls("TypedAggregator", 552, agg["b"] + 22, 260, "TypedAggregator<T extends EventRecord>",
         stereo="abstract", abstract=True,
         ops=["+add(r : EventRecord) {final}", "#accept(record : T)"], italic_ops=("#accept(record : T)",))
path(f"M{ta['cx']},{ta['y']} V{agg['b']+11}", dashed=True)
parts.append(f'<polygon points="{agg["cx"]},{agg["b"]} {agg["cx"]-6},{agg["b"]+11} {agg["cx"]+6},{agg["b"]+11}" fill="#fff" stroke="#333"/>')
a_y = ta["b"] + 22
a1 = cls("SA", 600, a_y, 200, "SensorAggregator")
a2 = cls("DEA", 600, a_y + 32, 200, "DeviceEventAggregator")
a3 = cls("AA", 600, a_y + 64, 200, "AccessAggregator")
tree(ta, [a1, a2, a3], 577)

package(840, R2, 200, 150, "output", "strategy", "Strategy")
rw = cls("ResultWriter", 850, R2 + 30, 182, "ResultWriter", stereo="interface",
         ops=["+write(outDir, name, result) : Path"])
jw = cls("JsonResultWriter", 850, R2 + 110, 182, "JsonResultWriter")
path(f"M{jw['cx']},{jw['y']} V{rw['b']+11}", dashed=True)
parts.append(f'<polygon points="{rw["cx"]},{rw["b"]} {rw["cx"]-6},{rw["b"]+11} {rw["cx"]+6},{rw["b"]+11}" fill="#fff" stroke="#333"/>')


# aggregation edges from EventStreamAnalyzer (hollow diamond at the analyzer)
def esa_edge(sx, mid_y, target, tx, mult, lab=None):
    path(f"M{sx},{esa['b']} V{mid_y} H{tx} V{target['y']}", start="diamond", end="open")
    label(tx - 4, target["y"] - 5, mult, anchor="end")
    if lab:
        label(tx - 14, target["y"] - 5, lab, anchor="end", italic=True)


esa_edge(670, esa["b"] + 30, lp, lp["cx"], "1")
esa_edge(715, esa["b"] + 42, rc, rc["cx"], "1", "head of chain")
path(f"M{760},{esa['b']} V{R2-28} H{640} V{agg['y']}", start="diamond", end="open")
label(636, agg["y"] - 5, "*", anchor="end")
esa_edge(880, esa["b"] + 30, rw, rw["cx"], "*")

# Row 3: model + Statistics --------------------------------------------
R3 = R2 + 372
package(10, R3, 815, 182, "model", "model")
er = cls("EventRecord", 330, R3 + 14, 170, "EventRecord", stereo="sealed interface")
rec_y = R3 + 80
sev = cls("Severity", 20, rec_y, 100, "Severity", stereo="enumeration",
          attrs=["CRITICAL", "ERROR", "WARN", "INFO"])
de = cls("DeviceEvent", 145, rec_y, 160, "DeviceEvent", stereo="record",
         attrs=["device : String", "severity : Severity"])
sr = cls("SensorReading", 330, rec_y, 160, "SensorReading", stereo="record",
         attrs=["sensor : String", "reading : double"])
ar = cls("AccessRecord", 515, rec_y, 175, "AccessRecord", stereo="record",
         attrs=["user : String", "door : String", "result : AccessResult", "durationMs : long"])
ares = cls("AccessResult", 712, rec_y, 100, "AccessResult", stereo="enumeration", attrs=["GRANTED", "DENIED"])
# realization tree
bus_y = er["b"] + 22
path(f"M{er['cx']},{er['b']+11} V{bus_y}", dashed=True)
parts.append(f'<polygon points="{er["cx"]},{er["b"]} {er["cx"]-6},{er["b"]+11} {er["cx"]+6},{er["b"]+11}" fill="#fff" stroke="#333"/>')
path(f"M{de['cx']},{bus_y} H{ar['cx']}", dashed=True)
for r in (de, sr, ar):
    path(f"M{r['cx']},{bus_y} V{r['y']}", dashed=True)
path(f"M{de['x']},{de['y']+40} H{sev['r']}", end="open")
path(f"M{ar['r']},{ar['y']+40} H{ares['x']}", end="open")

# classifiers create records
path(f"M{c3['x']+40},{c3['b']} V{er['y']}", dashed=True, end="open")
label(c3["x"] + 44, er["y"] - 6, "«creates»")

stats = cls("Statistics", 838, R3 + 20, 202, "Statistics", stereo="utility",
            ops=["+min/max/mean(double[]) : double", "+median(double[]) : double",
                 "+populationStdDev(double[]) : double", "+nearestRankPercentile(sorted, p)",
                 "+roundToOneDecimal(double) : Number"], static_ops=True)
path(f"M{a1['r']},{a1['cy']} H{900} V{stats['y']}", dashed=True, end="open")
path(f"M{a3['r']},{a3['cy']} H{960} V{stats['y']}", dashed=True, end="open")
label(964, stats["y"] - 6, "«uses»")

defs = """<defs>
<marker id="open" viewBox="0 0 10 10" refX="10" refY="5" markerWidth="9" markerHeight="9" orient="auto-start-reverse">
  <path d="M0,0 L10,5 L0,10" fill="none" stroke="#333" stroke-width="1.3"/></marker>
<marker id="diamond" viewBox="0 0 16 10" refX="0" refY="5" markerWidth="14" markerHeight="9" orient="auto">
  <path d="M0,5 L8,0 L16,5 L8,10 Z" fill="#fff" stroke="#333" stroke-width="1.1"/></marker>
</defs>"""

svg = (f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {W} {H}" width="{W}" height="{H}" '
       f'font-family="Helvetica, Arial, sans-serif">\n<rect width="100%" height="100%" fill="#fff"/>\n'
       + defs + "\n" + "\n".join(parts) + "\n</svg>\n")
OUT.write_text(svg, encoding="utf-8")
print(f"wrote {OUT}")

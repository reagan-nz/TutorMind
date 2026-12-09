"""Generate UML class diagrams (Graphviz) for TutorMind with full members."""
import html, re, subprocess, sys

def esc(s):
    return html.escape(s, quote=False)

def node(name, stereo=None, attrs=(), ops=(), abstract=False, ref=False, statics=(), abstract_ops=()):
    """HTML-like label for a UML class box. ref=True draws a name-only box from another diagram."""
    title = esc(name)
    if abstract:
        title = f"<I>{title}</I>"
    head = ""
    if stereo:
        head += f'<TR><TD ALIGN="CENTER" BORDER="0"><FONT POINT-SIZE="10">&laquo;{esc(stereo)}&raquo;</FONT></TD></TR>'
    head += f'<TR><TD ALIGN="CENTER" BORDER="0"><B>{title}</B></TD></TR>'
    color = "#f4f4f4" if ref else "#ffffff"
    if ref:
        return (f'<<TABLE BORDER="1" CELLBORDER="0" CELLSPACING="0" CELLPADDING="4" BGCOLOR="{color}" COLOR="#777777">'
                f'{head}</TABLE>>')
    def wrap(items, limit=48):
        out = []
        for it in items:
            if len(it) <= limit:
                out.append(it); continue
            lead = it[:len(it) - len(it.lstrip())]
            parts = it.strip().split(", ")
            line = lead + parts[0]
            for p in parts[1:]:
                if len(line) + 2 + len(p) > limit:
                    out.append(line + ","); line = "      " + p
                else:
                    line += ", " + p
            out.append(line)
        return out
    def rows(items):
        items = wrap(items)
        if not items:
            return '<TR><TD ALIGN="LEFT" BORDER="0"> </TD></TR>'
        out = ""
        style = (False, False)
        for it in items:
            cont = it.startswith("      ")
            if not cont:
                style = (any(it.strip(",") == x or x.startswith(it.rstrip(",")) for x in statics),
                         any(x.startswith(it.rstrip(",")) for x in abstract_ops))
            txt = esc(it.strip())
            if cont:
                txt = "&#160;" * 6 + txt
            if style[0]:
                txt = f"<U>{txt}</U>"
            if style[1]:
                txt = f"<I>{txt}</I>"
            out += f'<TR><TD ALIGN="LEFT" BALIGN="LEFT" BORDER="0">{txt}</TD></TR>'
        return out
    a = rows(attrs)
    o = rows(ops)
    return (f'<<TABLE BORDER="1" CELLBORDER="0" CELLSPACING="0" CELLPADDING="3" BGCOLOR="{color}">'
            f'<TR><TD><TABLE BORDER="0" CELLSPACING="0" CELLPADDING="1">{head}</TABLE></TD></TR>'
            f'<TR><TD SIDES="T" BORDER="1"><TABLE BORDER="0" CELLSPACING="0" CELLPADDING="1">{a}</TABLE></TD></TR>'
            f'<TR><TD SIDES="T" BORDER="1"><TABLE BORDER="0" CELLSPACING="0" CELLPADDING="1">{o}</TABLE></TD></TR>'
            f'</TABLE>>')

EDGE = {
    # kind: graphviz attributes (edge drawn from source to target)
    "inherit": 'arrowhead=empty, style=solid',
    "realize": 'arrowhead=empty, style=dashed',
    "assoc": 'arrowhead=vee, style=solid',
    "dep": 'arrowhead=vee, style=dashed',
    "compose": 'arrowhead=vee, arrowtail=diamond, dir=both, style=solid',
    "aggregate": 'arrowhead=vee, arrowtail=odiamond, dir=both, style=solid',
}

def render(name, title, nodes, edges, rankdir="TB", extra=""):
    lines = [f'digraph "{name}" {{',
             f'  graph [rankdir={rankdir}, fontname="Helvetica", fontsize=13, '
             f'nodesep=0.45, ranksep=0.6, splines=spline, pad=0.2];',
             '  node [shape=plain, fontname="Helvetica", fontsize=10.5];',
             '  edge [fontname="Helvetica", fontsize=9.5, color="#333333"];', extra]
    for key, label in nodes:
        lines.append(f'  "{key}" [label={label}];')
    for e in edges:
        src, dst, kind = e[0], e[1], e[2]
        opts = dict(e[3]) if len(e) > 3 else {}
        attr = EDGE[kind]
        extra_attr = ", ".join(f'{k}="{v}"' for k, v in opts.items())
        lines.append(f'  "{src}" -> "{dst}" [{attr}{", " + extra_attr if extra_attr else ""}];')
    lines.append("}")
    dot = "\n".join(lines)
    subprocess.run(["dot", "-Tsvg", "-o", f"{name}.svg"], input=dot.encode(), check=True)
    svg = open(f"{name}.svg", encoding="utf-8").read()
    # keep the indent of wrapped signature lines (SVG collapses ordinary leading spaces)
    def indent(m):
        x = float(m.group(2)) + 16
        return f'{m.group(1)}x="{x:.1f}"{m.group(3)}>'
    svg = re.sub(r'(<text [^>]*?)x="([\d.]+)"([^>]*)>[\s\u00a0]+(?=\S)', indent, svg)
    open(f"{name}.svg", "w", encoding="utf-8").write(svg)

# ---------------- CD-1 model ----------------
Q_OPS_ABS = ["+checkAnswer(answer: String): boolean", "+isValidAnswer(answer: String): boolean",
             "+getCorrectAnswer(): String", "+normalizeAnswer(answer: String): String",
             "+getAnswerKeys(): List<String>", "+getChoiceLabel(key: String): String"]
SUB_OPS = Q_OPS_ABS
model_nodes = [
    ("Question", node("Question", abstract=True,
        attrs=["-id: String", "-topic: Topic", "-prompt: String", "-hint: String", "-explanation: String"],
        ops=["#Question(id: String, topic: Topic, prompt: String, hint: String, explanation: String)",
             "#requireText(value: String, field: String): String",
             "+getId(): String", "+getTopic(): Topic", "+getPrompt(): String", "+getHint(): String",
             "+getExplanation(): String"] + Q_OPS_ABS,
        statics=["#requireText(value: String, field: String): String"], abstract_ops=Q_OPS_ABS)),
    ("MultipleChoiceQuestion", node("MultipleChoiceQuestion",
        attrs=["-options: List<String>", "-correctOptionIndex: int"],
        ops=["+MultipleChoiceQuestion(id: String, topic: Topic, prompt: String, hint: String,",
             "      explanation: String, options: List<String>, correctOptionIndex: int)",
             "+getOptions(): List<String>"] + SUB_OPS)),
    ("TrueFalseQuestion", node("TrueFalseQuestion",
        attrs=["-correctAnswer: boolean"],
        ops=["+TrueFalseQuestion(id: String, topic: Topic, prompt: String, hint: String,",
             "      explanation: String, correctAnswer: boolean)"] + SUB_OPS)),
    ("Topic", node("Topic", stereo="enumeration",
        attrs=["ENCAPSULATION", "INHERITANCE", "POLYMORPHISM", "STATIC_INSTANCE", "OBJECT_REFERENCES"], ops=[])),
    ("Confidence", node("Confidence", stereo="enumeration",
        attrs=["NOT_SURE", "SOMEWHAT_SURE", "VERY_SURE"], ops=[])),
    ("Attempt", node("Attempt", stereo="record",
        attrs=["-questionId: String", "-topic: Topic", "-answer: String", "-correct: boolean",
               "-confidence: Confidence", "-usedHint: boolean", "-reviewMode: boolean", "-diagnostic: boolean"],
        ops=["+Attempt(questionId: String, topic: Topic, answer: String, correct: boolean,",
             "      confidence: Confidence, usedHint: boolean, reviewMode: boolean, diagnostic: boolean)",
             "+Attempt(questionId: String, topic: Topic, answer: String, correct: boolean,",
             "      confidence: Confidence, usedHint: boolean, reviewMode: boolean)",
             "+Attempt(questionId: String, topic: Topic, answer: String, correct: boolean,",
             "      confidence: Confidence)",
             "+questionId(): String", "+topic(): Topic", "+answer(): String", "+correct(): boolean",
             "+confidence(): Confidence", "+usedHint(): boolean", "+reviewMode(): boolean", "+diagnostic(): boolean"])),
    ("TopicProgress", node("TopicProgress", stereo="record",
        attrs=["-attempts: int", "-correct: int", "-confidentMistakes: int"],
        ops=["+TopicProgress(attempts: int, correct: int, confidentMistakes: int)",
             "+attempts(): int", "+correct(): int", "+confidentMistakes(): int", "+accuracy(): double"])),
    ("StudentProfile", node("StudentProfile",
        attrs=["-attempts: List<Attempt>"],
        ops=["+StudentProfile()", "+recordAttempt(attempt: Attempt): void", "+replaceAttempts(history: List<Attempt>): void",
             "+getAttemptHistory(): List<Attempt>", "+getTopicProgress(topic: Topic): TopicProgress",
             "+getOverallProgress(): TopicProgress", "+getReviewQuestionIds(): List<String>",
             "-summarize(history: List<Attempt>): TopicProgress"])),
]
model_edges = [
    ("MultipleChoiceQuestion", "Question", "inherit"),
    ("TrueFalseQuestion", "Question", "inherit"),
    ("Question", "Topic", "assoc", {"taillabel": "", "headlabel": "1"}),
    ("StudentProfile", "Attempt", "compose", {"headlabel": "0..*", "taillabel": "1", "label": " attempts"}),
    ("Attempt", "Topic", "assoc", {"headlabel": "1"}),
    ("Attempt", "Confidence", "assoc", {"headlabel": "1"}),
    ("StudentProfile", "TopicProgress", "dep", {"label": " «create»"}),
]

# ---------------- CD-2 core + storage ----------------
core_nodes = [
    ("QuestionBank", node("QuestionBank",
        attrs=["-questions: List<Question>", "-byId: Map<String, Question>"],
        ops=["+QuestionBank(questions: List<Question>)", "+getAll(): List<Question>",
             "+getById(id: String): Optional<Question>", "+getByTopic(topic: Topic): List<Question>",
             "+getDiagnosticSet(): List<Question>", "+createDefault(): QuestionBank"],
        statics=["+createDefault(): QuestionBank"])),
    ("ExtraQuestions", node("ExtraQuestions", attrs=[],
        ops=["-ExtraQuestions()", "~create(): List<Question>",
             "-mc(id: String, topic: Topic, prompt: String, options: List<String>,",
             "      correct: int, hint: String, explanation: String): Question",
             "-tf(id: String, topic: Topic, prompt: String, correct: boolean,",
             "      hint: String, explanation: String): Question"],
        statics=["~create(): List<Question>"])),
    ("TutorEngine", node("TutorEngine",
        attrs=["-bank: QuestionBank", "-profile: StudentProfile", "-plan: LearningPlan", "-round: List<Question>", "-index: int",
               "-submitted: boolean", "-usedHint: boolean", "-reviewMode: boolean", "-diagnosticMode: boolean",
               "-reasons: Map<String, String>"],
        ops=["+TutorEngine(bank: QuestionBank, profile: StudentProfile)",
             "+startDiagnostic(): void", "+startRecommended(): void", "+startAll(): void",
             "+startTopic(topic: Topic): void", "+startWeakTopics(): void", "+startReview(): void",
             "+startReview(topic: Topic): void", "-startReviewQuestions(candidates: List<Question>): void",
             "-start(questions: List<Question>, reviewMode: boolean): void",
             "+showHint(): String", "+submitAnswer(answer: String, confidence: Confidence): Attempt",
             "+nextQuestion(): void", "+getCurrentQuestion(): Optional<Question>",
             "+getRecommendationReason(): String", "+getRoundSize(): int", "+getPosition(): int",
             "+isSubmitted(): boolean", "+isReviewMode(): boolean", "+isDiagnosticMode(): boolean"])),
    ("LearningPlan", node("LearningPlan",
        attrs=["-bank: QuestionBank", "-profile: StudentProfile"],
        ops=["+LearningPlan(bank: QuestionBank, profile: StudentProfile)",
             "+diagnosticQuestions(): List<Question>", "+remainingDiagnostic(): List<Question>",
             "+diagnosticComplete(): boolean", "+diagnosticSummary(): String",
             "+weakTopicOrder(): List<Topic>", "+reviewPriority(id: String): int",
             "+recommendations(): List<LearningPlan.Recommendation>"])),
    ("Recommendation", node("LearningPlan.Recommendation", stereo="record",
        attrs=["-question: Question", "-priority: int", "-reason: String"],
        ops=["+Recommendation(question: Question, priority: int, reason: String)",
             "+question(): Question", "+priority(): int", "+reason(): String"])),
    ("ProgressRepository", node("ProgressRepository", stereo="interface", attrs=[],
        ops=["+save(target: Path, history: List<Attempt>): void", "+load(source: Path): List<Attempt>"],
        abstract_ops=["+save(target: Path, history: List<Attempt>): void", "+load(source: Path): List<Attempt>"])),
    ("ProgressManager", node("ProgressManager",
        attrs=["+MAX_ATTEMPTS: int = 10000", "+MAX_BYTES: int = 1048576", "-HEADER: String = \"TUTORMIND\\t2\"",
               "-bank: QuestionBank"],
        ops=["+ProgressManager(bank: QuestionBank)", "+save(target: Path, history: List<Attempt>): void",
             "+load(source: Path): List<Attempt>", "-validateDiagnostics(history: List<Attempt>): void",
             "-parseBoolean(value: String): boolean", "-validate(attempt: Attempt): void"],
        statics=["+MAX_ATTEMPTS: int = 10000", "+MAX_BYTES: int = 1048576", "-HEADER: String = \"TUTORMIND\\t2\"",
                 "-parseBoolean(value: String): boolean"])),
    ("ProgressSession", node("ProgressSession",
        attrs=["-profile: StudentProfile", "-repository: ProgressRepository", "-saved: List<Attempt>",
               "-currentFile: Path"],
        ops=["+ProgressSession(profile: StudentProfile, repository: ProgressRepository)",
             "+isDirty(): boolean", "+getCurrentFile(): Optional<Path>", "+save(target: Path): void",
             "+clear(target: Path): void", "+load(source: Path): void"])),
    ("AutoSaveStore", node("AutoSaveStore", stereo=None,
        attrs=["-file: Path", "-session: ProgressSession", "-channel: FileChannel", "-lock: FileLock",
               "-recoveryRequired: boolean"],
        ops=["+AutoSaveStore(file: Path, profile: StudentProfile, repository: ProgressRepository)",
             "+defaultPath(): Path", "+open(): void", "+canReset(): boolean", "+isDirty(): boolean",
             "+getFile(): Path", "+save(): void", "+clear(): void", "+close(): void"],
        statics=["+defaultPath(): Path"])),
    ("AutoCloseable", node("AutoCloseable", stereo="interface", ref=True)),
    ("Question", node("Question", ref=True, abstract=True)),
    ("StudentProfile", node("StudentProfile", ref=True)),
    ("Attempt", node("Attempt", ref=True)),
]
core_edges = [
    ("QuestionBank", "Question", "aggregate", {"headlabel": "0..*", "taillabel": "1"}),
    ("QuestionBank", "ExtraQuestions", "dep", {"label": " uses"}),
    ("QuestionBank", "MultipleChoiceQuestion", "dep", {"label": " «create»"}),
    ("QuestionBank", "TrueFalseQuestion", "dep", {"label": " «create»"}),
    ("ExtraQuestions", "MultipleChoiceQuestion", "dep", {"label": " «create»"}),
    ("ExtraQuestions", "TrueFalseQuestion", "dep", {"label": " «create»"}),
    ("TutorEngine", "QuestionBank", "assoc", {"headlabel": "1"}),
    ("TutorEngine", "StudentProfile", "assoc", {"headlabel": "1"}),
    ("TutorEngine", "LearningPlan", "compose", {"headlabel": "1"}),
    ("TutorEngine", "Question", "assoc", {"headlabel": "0..*", "label": " round"}),
    ("TutorEngine", "Attempt", "dep", {"label": " «create»"}),
    ("LearningPlan", "QuestionBank", "assoc", {"headlabel": "1"}),
    ("LearningPlan", "StudentProfile", "assoc", {"headlabel": "1"}),
    ("LearningPlan", "Recommendation", "dep", {"label": " «create»"}),
    ("Recommendation", "Question", "assoc", {"headlabel": "1"}),
    ("ProgressManager", "ProgressRepository", "realize"),
    ("ProgressManager", "QuestionBank", "assoc", {"headlabel": "1", "label": " validates IDs"}),
    ("ProgressSession", "ProgressRepository", "assoc", {"headlabel": "1"}),
    ("ProgressSession", "StudentProfile", "assoc", {"headlabel": "1"}),
    ("ProgressSession", "Attempt", "assoc", {"headlabel": "0..*", "label": " saved"}),
    ("AutoSaveStore", "ProgressSession", "compose", {"headlabel": "1", "taillabel": "1"}),
    ("AutoSaveStore", "AutoCloseable", "realize"),
]
# ---------------- CD-3 UI ----------------
ui_nodes = [
    ("Main", node("Main", attrs=[], ops=["-Main()", "+main(args: String[]): void"],
        statics=["+main(args: String[]): void"])),
    ("MainFrame", node("MainFrame",
        attrs=["-fileStatus: JLabel", "-retry: JButton", "-store: AutoSaveStore", "-home: HomePanel",
               "-practice: PracticePanel", "-progress: ProgressPanel", "-tabs: JTabbedPane"],
        ops=["+MainFrame()", "+MainFrame(file: Path)", "-openPractice(): void", "-openReview(): void",
             "-openProgress(): void", "-saveNow(): boolean", "-showFailure(exception: IOException): void",
             "-refreshStatus(): void", "+dispose(): void"])),
    ("HomePanel", node("HomePanel",
        attrs=["-profile: StudentProfile", "-status: JLabel", "-practice: JButton", "-review: JButton",
               "-progress: JButton"],
        ops=["+HomePanel(profile: StudentProfile, onPractice: Runnable,", "      onReview: Runnable, onProgress: Runnable)",
             "+refresh(): void"])),
    ("PracticePanel", node("PracticePanel",
        attrs=["-engine: TutorEngine", "-plan: LearningPlan", "-profile: StudentProfile", "-onAttempt: Runnable",
               "-mode: JComboBox<String>", "-topic: JComboBox<Object>", "-confidence: JComboBox<Confidence>",
               "-recommended: JButton", "-restart: JButton", "-hint: JButton", "-submit: JButton", "-next: JButton",
               "-guidance: JTextArea", "-hintText: JTextArea", "-prompt: JTextArea", "-feedback: JTextArea",
               "-progress: JTextArea", "-position: JLabel", "-answers: JPanel", "-group: ButtonGroup",
               "-choices: List<JRadioButton>"],
        ops=["+PracticePanel(bank: QuestionBank, profile: StudentProfile)",
             "+PracticePanel(bank: QuestionBank, profile: StudentProfile, onAttempt: Runnable)",
             "+startRecommendedPractice(): void", "+startMistakeReview(): void", "+resetAfterLoad(): void",
             "-startRound(): void", "-selectedTopic(): Topic", "-showQuestion(): void", "-submit(): void", "-updateProgress(): void",
             "-format(stats: TopicProgress): String", "-textArea(rows: int): JTextArea"],
        statics=["-textArea(rows: int): JTextArea"])),
    ("ProgressPanel", node("ProgressPanel",
        attrs=["-profile: StudentProfile", "-plan: LearningPlan", "-recommendations: JTextArea",
               "-summary: JTextArea", "-topics: DefaultTableModel", "-history: DefaultTableModel"],
        ops=["+ProgressPanel(profile: StudentProfile)", "+ProgressPanel(profile: StudentProfile, bank: QuestionBank)",
             "+refresh(): void", "-readOnlyModel(columns: String[]): DefaultTableModel"],
        statics=["-readOnlyModel(columns: String[]): DefaultTableModel"])),
    ("JFrame", node("javax.swing.JFrame", ref=True)),
    ("JPanel", node("javax.swing.JPanel", ref=True)),
    ("AutoSaveStore", node("AutoSaveStore", ref=True)),
    ("ProgressManager", node("ProgressManager", ref=True)),
    ("TutorEngine", node("TutorEngine", ref=True)),
    ("LearningPlan", node("LearningPlan", ref=True)),
    ("StudentProfile", node("StudentProfile", ref=True)),
    ("QuestionBank", node("QuestionBank", ref=True)),
]
ui_edges = [
    ("Main", "MainFrame", "dep", {"label": " «create»"}),
    ("MainFrame", "JFrame", "inherit"),
    ("HomePanel", "JPanel", "inherit"),
    ("PracticePanel", "JPanel", "inherit"),
    ("ProgressPanel", "JPanel", "inherit"),
    ("MainFrame", "HomePanel", "compose", {"headlabel": "1"}),
    ("MainFrame", "PracticePanel", "compose", {"headlabel": "1"}),
    ("MainFrame", "ProgressPanel", "compose", {"headlabel": "1"}),
    ("MainFrame", "AutoSaveStore", "compose", {"headlabel": "1"}),
    ("MainFrame", "ProgressManager", "dep", {"label": " «create»"}),
    ("MainFrame", "QuestionBank", "dep", {"label": " «create»"}),
    ("MainFrame", "StudentProfile", "dep", {"label": " «create»"}),
    ("PracticePanel", "TutorEngine", "compose", {"headlabel": "1"}),
    ("PracticePanel", "LearningPlan", "assoc", {"headlabel": "1"}),
    ("PracticePanel", "StudentProfile", "assoc", {"headlabel": "1"}),
    ("PracticePanel", "Confidence", "dep", {"label": " uses"}),
    ("ProgressPanel", "LearningPlan", "assoc", {"headlabel": "1"}),
    ("ProgressPanel", "StudentProfile", "assoc", {"headlabel": "1"}),
    ("HomePanel", "StudentProfile", "assoc", {"headlabel": "1"}),
]

# ---------------- CD-0 package overview ----------------
def pkg(name, classes):
    rows = "".join(f'<TR><TD ALIGN="LEFT" BORDER="0">{esc(c)}</TD></TR>' for c in classes)
    return (f'<<TABLE BORDER="0" CELLBORDER="1" CELLSPACING="0" CELLPADDING="4">'
            f'<TR><TD ALIGN="LEFT" BGCOLOR="#eeeeee" WIDTH="90"><B>{esc(name)}</B></TD><TD BORDER="0"></TD></TR>'
            f'<TR><TD COLSPAN="2" ALIGN="LEFT"><TABLE BORDER="0" CELLSPACING="0">{rows}</TABLE></TD></TR></TABLE>>')
pk_nodes = [
    ("ui", pkg("tutormind.ui", ["MainFrame", "HomePanel", "PracticePanel", "ProgressPanel"])),
    ("core", pkg("tutormind.core", ["QuestionBank", "ExtraQuestions", "TutorEngine", "LearningPlan"])),
    ("storage", pkg("tutormind.storage", ["«interface» ProgressRepository", "ProgressManager", "ProgressSession", "AutoSaveStore"])),
    ("model", pkg("tutormind.model", ["Question (abstract)", "MultipleChoiceQuestion", "TrueFalseQuestion", "Topic, Confidence",
                                       "Attempt, TopicProgress", "StudentProfile"])),
    ("main", pkg("tutormind", ["Main"])),
]
pk_edges = [("main", "ui", "dep"), ("ui", "core", "dep"), ("ui", "storage", "dep"), ("ui", "model", "dep"),
            ("storage", "core", "dep", {"label": " QuestionBank"}), ("storage", "model", "dep"), ("core", "model", "dep")]
render("CD0-packages", "CD-0  Package overview (dependencies point one way; no cycles)", pk_nodes, pk_edges)

FULL = {}
for k, l in model_nodes + core_nodes + ui_nodes:
    if "BGCOLOR=\"#f4f4f4\"" not in l:
        FULL[k] = l
REF_NAMES = {"JFrame": "javax.swing.JFrame", "JPanel": "javax.swing.JPanel",
             "Recommendation": "LearningPlan.Recommendation"}
ALL_EDGES = model_edges + core_edges + ui_edges + [("ProgressManager", "Attempt", "dep", {"label": " reads/writes"})]
seen = set(); EDGES = []
for e in ALL_EDGES:
    key = (e[0], e[1], e[2])
    if key not in seen:
        seen.add(key); EDGES.append(e)

def diagram(name, title, full, refs, rankdir="TB", extra=""):
    nodes = [(k, FULL[k]) for k in full]
    for r in refs:
        stereo = "interface" if r in ("ProgressRepository", "AutoCloseable") else None
        nodes.append((r, node(REF_NAMES.get(r, r), stereo=stereo, ref=True, abstract=(r == "Question"))))
    keys = set(full) | set(refs)
    edges = [e for e in EDGES if e[0] in keys and e[1] in keys and (e[0] in full or e[1] in full)]
    render(name, title, nodes, edges, rankdir=rankdir, extra=extra)

diagram("CD1-questions", "CD-1  Question hierarchy (tutormind.model)",
        ["Question", "MultipleChoiceQuestion", "TrueFalseQuestion", "Topic"], [])
diagram("CD2-learner", "CD-2  Learner records (tutormind.model)",
        ["StudentProfile", "Attempt", "TopicProgress", "Confidence"], ["Topic"])
diagram("CD3-engine", "CD-3  Tutoring engine (tutormind.core)",
        ["TutorEngine", "LearningPlan", "Recommendation"], ["QuestionBank", "StudentProfile", "Attempt", "Question"],
        rankdir="LR")
diagram("CD4-bank", "CD-4  Question bank (tutormind.core)",
        ["QuestionBank", "ExtraQuestions"], ["Question", "MultipleChoiceQuestion", "TrueFalseQuestion"])
diagram("CD5-storage", "CD-5  Local storage (tutormind.storage)",
        ["ProgressRepository", "ProgressManager", "ProgressSession", "AutoSaveStore"],
        ["AutoCloseable", "StudentProfile", "Attempt", "QuestionBank"])
diagram("CD6-frame", "CD-6  Application window and main menu (tutormind.ui)",
        ["Main", "MainFrame", "HomePanel"],
        ["JFrame", "JPanel", "PracticePanel", "ProgressPanel", "AutoSaveStore", "ProgressManager", "QuestionBank",
         "StudentProfile"], rankdir="LR")
diagram("CD7-panels", "CD-7  Practice and progress views (tutormind.ui)",
        ["PracticePanel", "ProgressPanel"], ["JPanel", "TutorEngine", "LearningPlan", "StudentProfile", "Confidence"], rankdir="LR")
print("ok")

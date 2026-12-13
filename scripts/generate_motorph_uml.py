from __future__ import annotations

import html
import json
import re
from collections import defaultdict
from pathlib import Path


SRC_ROOT = Path(
    r"E:\Backup Storage\Desktop\MMDC\AOOP\[Terminal Assessment] MotorPH Payroll System\src\main\java\com\compprog1282025"
)
OUTPUT_PATH = Path(
    r"E:\Backup Storage\Desktop\MMDC\AOOP\[Terminal Assessment] MotorPH Payroll System\motorph_uml_class_diagram_corrected.html"
)

LAYER_KEYS = ("Model Layer", "DAO Layer", "Service Layer", "UI/Controller Layer")

PALETTES = {
    "model": {"header": "#C0DD97", "stroke": "#3B6D11", "kind": "entity"},
    "embeddable": {"header": "#F5C4B3", "stroke": "#885533", "kind": "embeddable"},
    "dto": {"header": "#D3D1C7", "stroke": "#5F5E5A", "kind": "dto"},
    "interface": {"header": "#B5D4F4", "stroke": "#0C447C", "kind": "interface"},
    "enum": {"header": "#F4D4A8", "stroke": "#B05535", "kind": "enum"},
    "abstract": {"header": "#D9D2F3", "stroke": "#534AB7", "kind": "abstract"},
    "dao": {"header": "#B5D4F4", "stroke": "#0C447C", "kind": "repository"},
    "service": {"header": "#D9D2F3", "stroke": "#534AB7", "kind": "service"},
    "utility": {"header": "#D3D1C7", "stroke": "#5F5E5A", "kind": "utility"},
    "ui": {"header": "#F4D4A8", "stroke": "#B05535", "kind": "ui"},
    "gui": {"header": "#CFE3F6", "stroke": "#185FA5", "kind": "controller"},
    "exception": {"header": "#F4C3C3", "stroke": "#A32D2D", "kind": "exception"},
}

PROJECT_TYPE_RE = re.compile(r"\b[A-Z][A-Za-z0-9_]*\b")
UI_CONTROL_TYPES = {
    "ActionEvent",
    "AnchorPane",
    "BorderPane",
    "Button",
    "CheckBox",
    "ChoiceBox",
    "ComboBox",
    "DatePicker",
    "GridPane",
    "HBox",
    "ImageView",
    "Initializable",
    "Label",
    "ListView",
    "MenuButton",
    "Node",
    "Pane",
    "PasswordField",
    "ProgressIndicator",
    "RadioButton",
    "ScrollPane",
    "Spinner",
    "StackPane",
    "TableColumn",
    "TableView",
    "Tab",
    "TabPane",
    "Text",
    "TextArea",
    "TextField",
    "TextInputControl",
    "TitledPane",
    "ToggleButton",
    "VBox",
}
NOISY_METHOD_PREFIXES = (
    "apply",
    "bind",
    "build",
    "clear",
    "configure",
    "create",
    "ensure",
    "extract",
    "filter",
    "findOpen",
    "format",
    "handle",
    "initialize",
    "isOpen",
    "loadCurrent",
    "map",
    "matches",
    "normalize",
    "open",
    "parse",
    "populate",
    "read",
    "refreshUi",
    "resolve",
    "setup",
    "show",
    "updateTable",
    "validate",
)
MODEL_CORE_METHODS = {
    "authenticate",
    "calculateGrossSemiRate",
    "calculateHourlyRate",
    "getBasicSalary",
    "getFullName",
    "getHoursWorked",
    "getTimeInFormatted",
    "getTimeOutFormatted",
    "hasPermission",
    "invalidateSession",
    "toReportRow",
}
SERVICE_CORE_PREFIXES = (
    "add",
    "approve",
    "archive",
    "authenticate",
    "calculate",
    "can",
    "create",
    "generate",
    "get",
    "load",
    "login",
    "logout",
    "reject",
    "remove",
    "require",
    "restore",
    "submit",
    "timeIn",
    "timeOut",
    "update",
    "view",
)
DAO_CORE_METHODS = {
    "archive",
    "delete",
    "deleteByEmployeeNumber",
    "findArchivedById",
    "findById",
    "findByName",
    "findByUsername",
    "getAll",
    "insert",
    "restoreArchivedEmployee",
    "update",
}
UI_CORE_PREFIXES = (
    "approve",
    "archive",
    "generate",
    "get",
    "load",
    "login",
    "refresh",
    "reject",
    "request",
    "restore",
    "submit",
    "timeIn",
    "timeOut",
    "update",
    "view",
)


def visibility_symbol(visibility: str) -> str:
    return {"public": "+", "private": "-", "protected": "#", "package": "~"}.get(visibility, "~")


def parameter_count(params: str) -> int:
    if not params or params == "None":
        return 0
    return len([part for part in params.split(",") if part.strip()])


def base_type_name(type_name: str) -> str:
    return re.sub(r"<.*?>", "", type_name).replace("[]", "").replace("...", "").strip()


def is_ui_control_type(type_name: str) -> bool:
    core = base_type_name(type_name)
    return core in UI_CONTROL_TYPES


def is_uiish_field(field: dict[str, str]) -> bool:
    field_name = field["name"]
    field_type = field["type"]
    if is_ui_control_type(field_type):
        return True
    if field_name.isupper():
        return True
    return False


def parameter_types(params: str) -> list[str]:
    if not params or params == "None":
        return []
    extracted = []
    for part in [segment.strip() for segment in params.split(",") if segment.strip()]:
        pieces = part.rsplit(" ", 1)
        extracted.append(pieces[0] if len(pieces) == 2 else part)
    return extracted


def has_ui_control_params(params: str) -> bool:
    return any(is_ui_control_type(param_type) for param_type in parameter_types(params))


def method_prefix(name: str) -> str:
    return name[:1].lower() + name[1:] if name else name


def is_getter_like(method_name: str, params: str) -> bool:
    return method_name.startswith(("get", "is")) and parameter_count(params) == 0


def is_setter_like(method_name: str, params: str) -> bool:
    return method_name.startswith("set") and parameter_count(params) == 1


def simplify_attributes(entry: dict[str, object], known_names: set[str]) -> list[str]:
    layer = str(entry["layer"])
    kind = str(entry["kind"])
    fields = list(entry["fields"])

    if kind == "enum" and entry["enum_constants"]:
        lines = [f"~ {name}" for name in entry["enum_constants"]]
        if str(entry["name"]) == "Role":
            lines.append(f"{visibility_symbol('private')} permissions: Set<Permission>")
        return lines

    if layer == "UI/Controller Layer":
        kept = [field for field in fields if not is_uiish_field(field)]
        lines = [f"{visibility_symbol(field['visibility'])} {field['name']}: {field['type']}" for field in kept]
        return lines[:6]

    if layer == "Service Layer":
        kept = []
        for field in fields:
            field_type = field["type"]
            if field["name"].isupper():
                continue
            if field_type in known_names or field_type.endswith("DAO") or field_type.endswith("Service"):
                kept.append(field)
        lines = [f"{visibility_symbol(field['visibility'])} {field['name']}: {field['type']}" for field in kept]
        return lines[:6]

    if layer == "DAO Layer":
        kept = []
        for field in fields:
            if field["name"].isupper():
                continue
            if field["type"] in known_names or "List<" in field["type"] or "Path" in field["type"] or "File" in field["type"]:
                kept.append(field)
        lines = [f"{visibility_symbol(field['visibility'])} {field['name']}: {field['type']}" for field in kept]
        return lines[:5]

    lines = [f"{visibility_symbol(field['visibility'])} {field['name']}: {field['type']}" for field in fields]
    return lines


def keep_constructor(entry: dict[str, object], method: dict[str, str]) -> bool:
    layer = str(entry["layer"])
    params = method["params"]
    param_total = parameter_count(params)
    if param_total == 0:
        return False
    if layer == "Model Layer":
        return param_total >= 1
    if layer == "UI/Controller Layer":
        return not has_ui_control_params(params)
    return True


def keep_method(entry: dict[str, object], method: dict[str, str]) -> bool:
    layer = str(entry["layer"])
    kind = str(entry["kind"])
    class_name = str(entry["name"])
    method_name = method["name"]
    prefix = method_prefix(method_name)
    params = method["params"]

    if method["visibility"] != "public":
        return False
    if method_name == class_name:
        return keep_constructor(entry, method)
    if kind == "interface":
        return True
    if kind == "enum":
        return method_name in {"hasPermission"}

    if layer == "Model Layer":
        if method_name in MODEL_CORE_METHODS or method_name.startswith("calculate"):
            return True
        return False

    if layer == "DAO Layer":
        if method_name in DAO_CORE_METHODS:
            return True
        return False

    if layer == "Service Layer":
        if prefix.startswith(NOISY_METHOD_PREFIXES):
            return False
        if method_name in {"toString"}:
            return False
        return prefix.startswith(SERVICE_CORE_PREFIXES)

    if layer == "UI/Controller Layer":
        if is_getter_like(method_name, params) or is_setter_like(method_name, params):
            return False
        if has_ui_control_params(params):
            return False
        if prefix.startswith(NOISY_METHOD_PREFIXES):
            return False
        return prefix.startswith(UI_CORE_PREFIXES)

    return not (is_getter_like(method_name, params) or is_setter_like(method_name, params))


def method_priority(entry: dict[str, object], method: dict[str, str]) -> tuple[int, int, str]:
    class_name = str(entry["name"])
    method_name = method["name"]
    if method_name == class_name:
        return (0, -parameter_count(method["params"]), method_name)
    if method_name in MODEL_CORE_METHODS or method_name in DAO_CORE_METHODS:
        return (1, -parameter_count(method["params"]), method_name)
    if method_name.startswith(("approve", "archive", "authenticate", "calculate", "generate", "load", "reject", "restore", "submit", "update", "view")):
        return (2, -parameter_count(method["params"]), method_name)
    if method_name.startswith(("get", "can", "require", "timeIn", "timeOut")):
        return (3, -parameter_count(method["params"]), method_name)
    return (4, -parameter_count(method["params"]), method_name)


def simplify_methods(entry: dict[str, object]) -> list[str]:
    layer = str(entry["layer"])
    kind = str(entry["kind"])
    methods = [method for method in entry["methods"] if keep_method(entry, method)]
    methods.sort(key=lambda method: method_priority(entry, method))

    if kind == "interface":
        limit = 4
    elif kind == "enum":
        limit = 2
    elif layer == "Model Layer":
        limit = 6
    elif layer == "DAO Layer":
        limit = 7
    elif layer == "Service Layer":
        limit = 8
    else:
        limit = 6

    selected = methods[:limit]
    lines = []
    for method in selected:
        params = method["params"]
        suffix = f": {method['return']}" if method["return"] else ""
        symbol = visibility_symbol(method["visibility"])
        lines.append(f"{symbol} {method['name']}({params if params != 'None' else ''}){suffix}")
    return lines


def sanitize_identifier(value: str) -> str:
    return re.sub(r"[^a-z0-9]+", "-", value.lower()).strip("-")


def strip_comments(text: str) -> str:
    text = re.sub(r"/\*.*?\*/", "", text, flags=re.S)
    text = re.sub(r"//.*", "", text)
    return text


def short_type_name(type_name: str) -> str:
    value = type_name.strip()
    value = re.sub(r"@\w+\s*", "", value)
    value = value.replace("...", "...")
    value = re.sub(r"\b(final|static|abstract|synchronized|native|default|strictfp)\b", "", value)
    value = re.sub(r"\s+", " ", value).strip()
    return re.sub(r".*\.", "", value)


def layer_from_path(path: Path) -> str:
    raw = str(path).replace("\\", "/")
    if "/model/" in raw:
        return "Model Layer"
    if "/dao/" in raw:
        return "DAO Layer"
    if "/service/" in raw:
        return "Service Layer"
    return "UI/Controller Layer"


def classify(meta: dict[str, object]) -> str:
    class_name = str(meta["name"])
    layer = str(meta["layer"])
    kind = str(meta["kind"])
    is_abstract = bool(meta["abstract"])

    if kind == "interface":
        return "interface"
    if kind == "enum":
        return "enum"
    if is_abstract:
        return "abstract"
    if class_name in {"ContactInfo", "GovernmentID", "Position", "Compensation"}:
        return "embeddable"
    if class_name in {"AttendanceSummary", "PayslipComputation", "EmployeeCreateRequest", "EmployeeUpdateRequest"}:
        return "dto"
    if class_name == "InvalidAccessException":
        return "exception"
    if layer == "DAO Layer":
        return "dao"
    if layer == "Service Layer":
        if class_name in {"DateTimeUtil", "MonetaryInputParser", "ValidationConfig"}:
            return "utility"
        return "service"
    if layer == "UI/Controller Layer":
        if class_name in {"MainGUI", "Main", "SessionContext", "SceneSwitcher", "AlertHelper", "DashboardAccessHelper"}:
            return "utility"
        if class_name.endswith("Menu") or class_name == "BaseMenu":
            return "ui"
        return "gui"
    return "model"


def parse_method(statement: str, class_name: str) -> dict[str, str] | None:
    statement = re.sub(r"\s+", " ", statement).strip()
    statement = re.sub(r"\bthrows\b.*$", "", statement).strip()
    if not statement or "(" not in statement:
        return None

    prefix, _, tail = statement.partition("(")
    params = tail.rsplit(")", 1)[0].strip() or "None"
    prefix = prefix.strip()
    name_match = re.search(r"([A-Za-z_][A-Za-z0-9_]*)$", prefix)
    if not name_match:
        return None

    method_name = name_match.group(1)
    before_name = prefix[: name_match.start()].strip()
    visibility = "package"
    for modifier in ("public", "protected", "private"):
        if re.search(rf"\b{modifier}\b", before_name):
            visibility = modifier
            before_name = re.sub(rf"\b{modifier}\b", "", before_name).strip()
            break

    before_name = re.sub(r"\b(static|final|abstract|synchronized|native|default|strictfp)\b", "", before_name)
    before_name = re.sub(r"\s+", " ", before_name).strip()
    return_type = "" if method_name == class_name else short_type_name(before_name)
    return {
        "name": method_name,
        "params": params,
        "return": return_type,
        "visibility": visibility,
    }


def parse_field(statement: str) -> dict[str, str] | None:
    statement = re.sub(r"\s+", " ", statement).strip().rstrip(";")
    if not statement:
        return None
    statement = statement.split("=", 1)[0].strip()
    if not statement or re.search(r"\b(class|interface|enum)\b", statement):
        return None
    if "(" in statement:
        return None
    visibility = "package"
    for modifier in ("public", "protected", "private"):
        if statement.startswith(modifier + " "):
            visibility = modifier
            statement = statement[len(modifier) :].strip()
            break
    statement = re.sub(r"\b(static|final|transient|volatile)\b", "", statement)
    statement = re.sub(r"\s+", " ", statement).strip()
    match = re.match(r"(.+?)\s+([A-Za-z_][A-Za-z0-9_]*)$", statement)
    if not match:
        return None
    return {
        "name": match.group(2),
        "type": short_type_name(match.group(1)),
        "visibility": visibility,
    }


def parse_java_file(path: Path) -> dict[str, object] | None:
    text = strip_comments(path.read_text(encoding="utf-8"))
    decl = re.search(
        r"\b(public\s+)?(abstract\s+)?(class|interface|enum)\s+([A-Za-z_][A-Za-z0-9_]*)(?:\s+extends\s+([A-Za-z0-9_$.<>]+))?(?:\s+implements\s+([A-Za-z0-9_$.<>,\s]+))?\s*\{",
        text,
    )
    if not decl:
        return None

    class_name = decl.group(4)
    kind = decl.group(3)
    extends_name = short_type_name(decl.group(5) or "")
    implements = [short_type_name(part.strip()) for part in (decl.group(6) or "").split(",") if part.strip()]

    fields: list[dict[str, str]] = []
    methods: list[dict[str, str]] = []
    enum_constants: list[str] = []

    depth = 1
    enum_phase = kind == "enum"
    buffer = ""
    for raw_line in text[decl.end() :].splitlines():
        line = raw_line.strip()
        if depth == 1 and enum_phase:
            fragment = line
            if ";" in fragment:
                fragment = fragment.split(";", 1)[0]
                enum_phase = False
            enum_constants.extend(
                token for token in re.findall(r"\b([A-Z][A-Z0-9_]*)\b(?=\s*(?:\(|,|$))", fragment) if token not in enum_constants
            )
            depth += raw_line.count("{") - raw_line.count("}")
            if depth <= 0:
                break
            continue

        if depth == 1:
            if not line or line.startswith("@"):
                depth += raw_line.count("{") - raw_line.count("}")
                if depth <= 0:
                    break
                continue

            buffer = f"{buffer} {line}".strip() if buffer else line
            if "{" in line or line.endswith(";"):
                statement = buffer.split("{", 1)[0].strip()
                field = parse_field(statement)
                if field:
                    fields.append(field)
                else:
                    method = parse_method(statement, class_name)
                    if method:
                        methods.append(method)
                buffer = ""

        depth += raw_line.count("{") - raw_line.count("}")
        if depth <= 0:
            break

    return {
        "name": class_name,
        "file_name": path.name,
        "layer": layer_from_path(path),
        "kind": kind,
        "abstract": decl.group(2) is not None,
        "extends": extends_name,
        "implements": implements,
        "fields": fields,
        "methods": methods,
        "enum_constants": enum_constants,
        "path": str(path),
    }


def read_source_classes() -> list[dict[str, object]]:
    classes = []
    for path in sorted(SRC_ROOT.rglob("*.java")):
        parsed = parse_java_file(path)
        if parsed:
            classes.append(parsed)
    return classes


def build_relationships(classes: list[dict[str, object]]) -> dict[str, list[dict[str, str]]]:
    relationships: dict[str, list[dict[str, str]]] = defaultdict(list)
    known_names = {str(entry["name"]) for entry in classes}

    def add(layer: str, rel_type: str, src: str, dst: str) -> None:
        if src != dst and dst in known_names:
            relationships[layer].append({"type": rel_type, "from": src, "to": dst, "label": ""})

    for entry in classes:
        layer = str(entry["layer"])
        name = str(entry["name"])
        if entry["extends"]:
            add(layer, "extends", name, str(entry["extends"]))
        for target in entry["implements"]:
            add(layer, "implements", name, str(target))
        for field in entry["fields"]:
            field_type = str(field["type"])
            if field_type in known_names:
                rel_type = "composition" if layer == "Model Layer" else "association"
                add(layer, rel_type, name, field_type)

    for layer in relationships:
        deduped = []
        seen = set()
        for rel in relationships[layer]:
            key = (rel["type"], rel["from"], rel["to"])
            if key not in seen:
                seen.add(key)
                deduped.append(rel)
        relationships[layer] = deduped
    return relationships


def model_columns(names: list[str]) -> list[list[str]]:
    return [
        [name for name in names if classify_lookup[name] == "interface"],
        ["Employee", "Attendance", "Leave", "Request", "Payslip", "Payroll", "AttendanceSummary"],
        ["ContactInfo", "GovernmentID", "Position", "Compensation"],
        ["User", "AdminUser", "HRUser", "FinanceUser", "ITUser", "OperationsUser", "MKTUser", "Session", "Role", "Permission", "EffectiveRole", "RoleResolver"],
    ]


classify_lookup: dict[str, str] = {}


def ordered_existing(items: list[dict[str, object]], preferred: list[str]) -> list[str]:
    present = {str(item["name"]) for item in items}
    chosen = [name for name in preferred if name in present]
    remaining = sorted(present - set(chosen))
    return chosen + remaining


def ui_columns(items: list[dict[str, object]]) -> list[list[str]]:
    lookup = {str(item["name"]): item for item in items}
    names = set(lookup)
    menus = ordered_existing(items, ["Main", "MainGUI", "BaseMenu", "MainMenu", "EmployeeMenu", "HRMenu", "FinanceMenu", "ITMenu"])
    shell = ordered_existing(items, ["BaseController", "LoginController", "DashboardController", "HRDashboardController", "ITDashboardController"])
    dashboard = ordered_existing(items, ["AttendanceSectionController", "PayslipSectionController", "ProfileSectionController", "RequestSectionController"])
    hr = ordered_existing(items, ["HRAddEmployeeController", "HREmployeeDetailsController", "HRTeamAttendanceController", "HRTeamRequestsController", "HrEmployeeFormHelper"])
    finance = ordered_existing(items, ["FinanceBulkPayslipHelper", "FinanceHistoryHelper"])
    utility = ordered_existing(items, ["SessionContext", "SceneSwitcher", "AlertHelper", "DashboardAccessHelper"])

    used = set(menus + shell + dashboard + hr + finance + utility)
    leftovers = sorted(names - used)
    if leftovers:
        utility.extend(leftovers)
    return [menus, shell, dashboard, hr, finance, utility]


def service_columns(items: list[dict[str, object]]) -> list[list[str]]:
    primary = ordered_existing(items, ["AuthService", "EmployeeService", "AttendanceService", "RequestService", "LeaveService", "FinanceService", "ITService", "PayslipPdfService"])
    support = ordered_existing(items, ["AccessControlService", "InputValidationService", "DateTimeUtil", "MonetaryInputParser", "ValidationConfig", "InvalidAccessException"])
    dto = ordered_existing(items, ["AttendanceSummary", "PayslipComputation", "EmployeeCreateRequest", "EmployeeUpdateRequest"])
    return [primary, support, dto]


def dao_columns(items: list[dict[str, object]]) -> list[list[str]]:
    return [
        ordered_existing(items, ["DAO"]),
        ordered_existing(items, ["EmployeeDAO", "AttendanceDAO", "LeaveDAO", "RequestDAO", "UserDAO"]),
    ]


def layout_panel(items: list[dict[str, object]], layer: str) -> tuple[dict[str, dict[str, float]], int]:
    positions: dict[str, dict[str, float]] = {}
    names = [str(item["name"]) for item in items]

    if layer == "Model Layer":
        columns = model_columns(names)
        x_gap, y_gap, box_width = 380, 56, 300
    elif layer == "DAO Layer":
        columns = dao_columns(items)
        x_gap, y_gap, box_width = 350, 52, 290
    elif layer == "Service Layer":
        columns = service_columns(items)
        x_gap, y_gap, box_width = 360, 54, 290
    else:
        columns = ui_columns(items)
        x_gap, y_gap, box_width = 330, 64, 290

    current_max_y = 0
    for col_index, col in enumerate(columns):
        x = 30 + (x_gap * col_index)
        y = 40
        for name in col:
            item = next((entry for entry in items if entry["name"] == name), None)
            if not item:
                continue
            attr_count = len(item["attribute_lines"])
            method_count = len(item["method_lines"])
            height = 56 + (attr_count * 16) + (method_count * 16)
            if attr_count:
                height += 10
            positions[name] = {"x": x, "y": y, "w": box_width, "h": height}
            y += height + y_gap
            current_max_y = max(current_max_y, y)
    return positions, int(current_max_y + 40)


def edge_path(src: dict[str, float], dst: dict[str, float], rel: dict[str, str], layer_id: str, out_index: int, in_index: int) -> str:
    if rel["type"] == "extends":
        x1 = src["x"] + (src["w"] / 2)
        y1 = src["y"]
        x2 = dst["x"] + (dst["w"] / 2)
        y2 = dst["y"] + dst["h"]
        lane_y = min(y1, y2) - 18 - (out_index * 8)
        return f"M{x1:.1f},{y1:.1f} L{x1:.1f},{lane_y:.1f} L{x2:.1f},{lane_y:.1f} L{x2:.1f},{y2:.1f}"

    src_mid_x = src["x"] + (src["w"] / 2)
    dst_mid_x = dst["x"] + (dst["w"] / 2)
    src_mid_y = src["y"] + (src["h"] / 2)
    dst_mid_y = dst["y"] + (dst["h"] / 2)
    same_column = abs(src_mid_x - dst_mid_x) < 70
    vertically_ordered = src["y"] + src["h"] <= dst["y"] or dst["y"] + dst["h"] <= src["y"]

    if same_column and vertically_ordered:
        upper = src if src_mid_y < dst_mid_y else dst
        lower = dst if upper is src else src
        start_y = upper["y"] + upper["h"]
        end_y = lower["y"]
        lane_x = src_mid_x + 24 + (out_index * 16)
        return f"M{src_mid_x:.1f},{start_y if upper is src else src['y']:.1f} L{lane_x:.1f},{start_y if upper is src else src['y']:.1f} L{lane_x:.1f},{end_y if lower is dst else dst['y'] + dst['h']:.1f} L{dst_mid_x:.1f},{end_y if lower is dst else dst['y'] + dst['h']:.1f}"

    going_right = (src["x"] + src["w"]) <= dst["x"]
    horizontal_gap = abs((src["x"] + src["w"]) - dst["x"]) if going_right else abs(src["x"] - (dst["x"] + dst["w"]))

    if going_right:
        x1 = src["x"] + src["w"]
        x2 = dst["x"]
    else:
        x1 = src["x"]
        x2 = dst["x"] + dst["w"]

    y1 = src["y"] + 24 + (out_index * 20)
    y1 = max(src["y"] + 20, min(y1, src["y"] + src["h"] - 20))
    y2 = dst["y"] + 24 + (in_index * 18)
    y2 = max(dst["y"] + 20, min(y2, dst["y"] + dst["h"] - 20))

    if horizontal_gap > 110:
        lane_x = x1 + 36 + (out_index * 14) if going_right else x1 - 36 - (out_index * 14)
        midpoint_x = (lane_x + x2) / 2
        return f"M{x1:.1f},{y1:.1f} L{lane_x:.1f},{y1:.1f} L{midpoint_x:.1f},{y1:.1f} L{midpoint_x:.1f},{y2:.1f} L{x2:.1f},{y2:.1f}"

    vertical_gutter = min(src["x"], dst["x"]) - 26 - (out_index * 14)
    if not going_right:
        vertical_gutter = max(src["x"] + src["w"], dst["x"] + dst["w"]) + 26 + (out_index * 14)
    return f"M{x1:.1f},{y1:.1f} L{vertical_gutter:.1f},{y1:.1f} L{vertical_gutter:.1f},{y2:.1f} L{x2:.1f},{y2:.1f}"


def render_box(item: dict[str, object], pos: dict[str, float]) -> str:
    palette = PALETTES[str(item["visual"])]
    x, y, w, h = pos["x"], pos["y"], pos["w"], pos["h"]
    lines = [
        f'<g class="class-node" id="{sanitize_identifier(str(item["name"]))}">',
        f'<rect x="{x}" y="{y}" width="{w}" height="{h}" rx="6" fill="var(--color-background-secondary)" stroke="{palette["stroke"]}" stroke-width="1.2"/>',
        f'<rect x="{x}" y="{y}" width="{w}" height="24" rx="6" fill="{palette["header"]}"/>',
        f'<text x="{x + w / 2}" y="{y + 15}" text-anchor="middle" font-size="10" fill="{palette["stroke"]}" font-style="italic">«{html.escape(palette["kind"])}»</text>',
        f'<text x="{x + w / 2}" y="{y + 38}" text-anchor="middle" font-size="13" font-weight="600" fill="var(--color-text-primary)">{html.escape(str(item["name"]))}</text>',
    ]
    divider_y = y + 48
    lines.append(f'<line x1="{x}" y1="{divider_y}" x2="{x + w}" y2="{divider_y}" stroke="{palette["stroke"]}" stroke-width="0.7"/>')
    text_y = divider_y + 16
    if item["attribute_lines"]:
        for attr in item["attribute_lines"]:
            lines.append(f'<text x="{x + 8}" y="{text_y}" font-size="10" fill="var(--color-text-secondary)">{html.escape(attr)}</text>')
            text_y += 16
        lines.append(f'<line x1="{x}" y1="{text_y - 6}" x2="{x + w}" y2="{text_y - 6}" stroke="{palette["stroke"]}" stroke-width="0.7"/>')
        text_y += 10
    for method in item["method_lines"]:
        lines.append(f'<text x="{x + 8}" y="{text_y}" font-size="10" fill="var(--color-text-secondary)">{html.escape(method)}</text>')
        text_y += 16
    lines.append("</g>")
    return "\n".join(lines)


def render_edges(relationships: list[dict[str, str]], positions: dict[str, dict[str, float]], layer_id: str) -> str:
    pieces = []
    outgoing: dict[str, int] = defaultdict(int)
    incoming: dict[str, int] = defaultdict(int)
    for rel in relationships:
        src = positions.get(rel["from"])
        dst = positions.get(rel["to"])
        if not src or not dst:
            continue
        out_idx = outgoing[rel["from"]]
        in_idx = incoming[rel["to"]]
        outgoing[rel["from"]] += 1
        incoming[rel["to"]] += 1
        path = edge_path(src, dst, rel, layer_id, out_idx, in_idx)
        pieces.append(f'<path class="rel rel-{rel["type"]}" d="{path}"/>')
    return "\n".join(pieces)


def build_panel(layer: str, items: list[dict[str, object]], relationships: list[dict[str, str]]) -> str:
    positions, height = layout_panel(items, layer)
    width = max((int(pos["x"] + pos["w"] + 40) for pos in positions.values()), default=1230)
    layer_id = sanitize_identifier(layer)
    boxes = "\n".join(render_box(item, positions[item["name"]]) for item in items if item["name"] in positions)
    edges = render_edges(relationships, positions, layer_id)
    rel_list = "\n".join(
        f"<li><strong>{html.escape(rel['from'])}</strong> {html.escape(rel['type'])} <strong>{html.escape(rel['to'])}</strong></li>"
        for rel in relationships
    ) or "<li>No explicit code-backed relationships rendered in this layer.</li>"
    return f"""
    <section id="panel-{layer_id}" class="panel{' active' if layer == 'Model Layer' else ''}">
      <div class="diagram-wrap">
        <svg width="100%" viewBox="0 0 {width} {height}" role="img" aria-labelledby="{layer_id}-title">
          <title id="{layer_id}-title">{html.escape(layer)} UML class diagram</title>
          <defs>
            <marker id="{layer_id}-arrow" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto">
              <path d="M1 1L9 5L1 9" fill="none" stroke="var(--color-text-secondary)" stroke-width="1.4" stroke-linecap="round" stroke-linejoin="round"/>
            </marker>
            <marker id="{layer_id}-inherit" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="8" markerHeight="8" orient="auto">
              <path d="M1 1L9 5L1 9" fill="none" stroke="#3B6D11" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"/>
            </marker>
            <marker id="{layer_id}-compose" viewBox="0 0 14 10" refX="13" refY="5" markerWidth="9" markerHeight="7" orient="auto">
              <polygon points="7,1 13,5 7,9 1,5" fill="#185FA5" stroke="#185FA5" stroke-width="1"/>
            </marker>
          </defs>
          <g class="relationship-layer">{edges}</g>
          <g class="box-layer">{boxes}</g>
        </svg>
      </div>
      <div class="relationship-note">
        <h3>Traceable Relationships</h3>
        <ul>{rel_list}</ul>
      </div>
    </section>
    """


def relationship_css() -> str:
    return """
    .rel { fill:none; stroke-width:1.1; marker-end:url(#model-layer-arrow); }
    #panel-model-layer .rel-association { stroke:var(--color-text-secondary); marker-end:url(#model-layer-arrow); }
    #panel-model-layer .rel-composition { stroke:#185FA5; marker-start:url(#model-layer-compose); marker-end:url(#model-layer-arrow); }
    #panel-model-layer .rel-implements { stroke:#3B6D11; stroke-dasharray:6 4; marker-end:url(#model-layer-inherit); }
    #panel-model-layer .rel-extends { stroke:#3B6D11; marker-end:url(#model-layer-inherit); }
    #panel-dao-layer .rel-implements { stroke:#3B6D11; stroke-dasharray:6 4; marker-end:url(#dao-layer-inherit); }
    #panel-service-layer .rel-association { stroke:var(--color-text-secondary); stroke-dasharray:5 4; marker-end:url(#service-layer-arrow); }
    #panel-service-layer .rel-implements { stroke:#3B6D11; stroke-dasharray:6 4; marker-end:url(#service-layer-inherit); }
    #panel-ui-controller-layer .rel-association,
    #panel-ui-controller-layer .rel-dependency { stroke:var(--color-text-secondary); stroke-dasharray:5 4; marker-end:url(#ui-controller-layer-arrow); }
    #panel-ui-controller-layer .rel-extends { stroke:#3B6D11; marker-end:url(#ui-controller-layer-inherit); }
    """


def render_html(classes: list[dict[str, object]], relationships: dict[str, list[dict[str, str]]]) -> str:
    grouped: dict[str, list[dict[str, object]]] = defaultdict(list)
    known_names = {str(entry["name"]) for entry in classes}
    for entry in classes:
        entry["visual"] = classify(entry)
        entry["attribute_lines"] = simplify_attributes(entry, known_names)
        entry["method_lines"] = simplify_methods(entry)
        grouped[str(entry["layer"])].append(entry)
        classify_lookup[str(entry["name"])] = str(entry["visual"])

    panels = "\n".join(build_panel(layer, grouped[layer], relationships[layer]) for layer in LAYER_KEYS if grouped[layer])
    summary = {
        layer: [entry["name"] for entry in grouped[layer]]
        for layer in LAYER_KEYS
        if grouped[layer]
    }

    return f"""<!doctype html>
<html lang="en">
<head>
  <meta charset="utf-8"/>
  <meta name="viewport" content="width=device-width, initial-scale=1"/>
  <title>MotorPH Design-Level UML Class Diagram</title>
  <style>
    :root {{
      --color-background-primary:#f6f7f4;
      --color-background-secondary:#ffffff;
      --color-border-tertiary:#d7d7d1;
      --color-text-primary:#1d1d1a;
      --color-text-secondary:#51514a;
      --color-text-tertiary:#7c7a72;
      --font-sans:"Segoe UI",Tahoma,sans-serif;
    }}
    * {{ box-sizing:border-box; }}
    body {{
      margin:0;
      background:linear-gradient(180deg,#eef2eb 0%,#f7f6f2 100%);
      color:var(--color-text-primary);
      font-family:var(--font-sans);
    }}
    .page {{ max-width:1600px; margin:0 auto; padding:24px; }}
    h1 {{ margin:0 0 8px; font-size:30px; letter-spacing:.02em; }}
    .subtitle {{ margin:0 0 18px; color:var(--color-text-secondary); max-width:980px; line-height:1.5; }}
    .legend {{ display:flex; flex-wrap:wrap; gap:12px; padding:12px 0 20px; font-size:12px; color:var(--color-text-secondary); }}
    .leg-item {{ display:flex; align-items:center; gap:6px; padding:6px 10px; border:1px solid var(--color-border-tertiary); border-radius:999px; background:#fff; }}
    .leg-line {{ width:28px; height:2px; background:var(--color-text-secondary); }}
    .leg-dash {{ background:none; border-top:2px dashed var(--color-text-secondary); }}
    .leg-green {{ background:none; border-top:2px solid #3B6D11; }}
    .leg-green-dash {{ background:none; border-top:2px dashed #3B6D11; }}
    .leg-blue {{ background:none; border-top:2px solid #185FA5; }}
    .tab-bar {{ display:flex; gap:0; border-bottom:1px solid var(--color-border-tertiary); margin-bottom:12px; overflow:auto; position:sticky; top:0; background:rgba(247,246,242,.96); backdrop-filter:blur(10px); z-index:10; }}
    .tab {{ border:none; background:none; padding:10px 16px; font-size:13px; color:var(--color-text-secondary); cursor:pointer; border-bottom:2px solid transparent; white-space:nowrap; }}
    .tab.active {{ color:var(--color-text-primary); border-bottom-color:var(--color-text-primary); font-weight:600; }}
    .panel {{ display:none; background:rgba(255,255,255,.86); border:1px solid #dbddd6; border-radius:18px; padding:16px; box-shadow:0 14px 30px rgba(47,57,43,.08); }}
    .panel.active {{ display:block; }}
    .diagram-wrap {{ overflow:auto; border:1px solid #e0e4dc; border-radius:14px; background:#fbfbf9; padding:10px; }}
    svg text {{ font-family:var(--font-sans); }}
    .relationship-note {{ margin-top:16px; padding:14px 16px; border-radius:14px; background:#fbfbf8; border:1px solid #e1e1da; }}
    .relationship-note h3 {{ margin:0 0 10px; font-size:15px; }}
    .relationship-note ul {{ margin:0; padding-left:18px; columns:2; column-gap:24px; font-size:12px; line-height:1.5; color:var(--color-text-secondary); }}
    .meta {{ margin-top:18px; padding:14px 16px; border-radius:14px; background:#ffffff; border:1px solid #dcded8; font-size:12px; color:var(--color-text-secondary); white-space:pre-wrap; }}
    @media (max-width: 900px) {{
      .page {{ padding:16px; }}
      .relationship-note ul {{ columns:1; }}
    }}
    {relationship_css()}
  </style>
</head>
<body>
  <div class="page">
    <h1>MotorPH Design-Level UML Class Diagram</h1>
    <p class="subtitle">Simplified from the source-backed UML into a design-focused view. This version preserves classes, layers, stereotypes, inheritance, interfaces, and traceable relationships while keeping only the major attributes and public operations that communicate class responsibility.</p>
    <div class="legend">
      <div class="leg-item"><div class="leg-line"></div><span>Association</span></div>
      <div class="leg-item"><div class="leg-line leg-dash"></div><span>Dependency-style route</span></div>
      <div class="leg-item"><div class="leg-line leg-green"></div><span>Inheritance</span></div>
      <div class="leg-item"><div class="leg-line leg-green-dash"></div><span>Implements</span></div>
      <div class="leg-item"><div class="leg-line leg-blue"></div><span>Field composition</span></div>
    </div>
    <div class="tab-bar">
      <button class="tab active" data-panel="model-layer">Model Layer</button>
      <button class="tab" data-panel="dao-layer">DAO Layer</button>
      <button class="tab" data-panel="service-layer">Service Layer</button>
      <button class="tab" data-panel="ui-controller-layer">UI / Controller Layer</button>
    </div>
    {panels}
    <div class="meta">Design-level class inventory summary:
{html.escape(json.dumps(summary, indent=2))}</div>
  </div>
  <script>
    for (const tab of document.querySelectorAll('.tab')) {{
      tab.addEventListener('click', () => {{
        document.querySelectorAll('.tab').forEach(node => node.classList.toggle('active', node === tab));
        document.querySelectorAll('.panel').forEach(node => node.classList.toggle('active', node.id === `panel-${{tab.dataset.panel}}`));
      }});
    }}
  </script>
</body>
</html>
"""


def main() -> None:
    classes = read_source_classes()
    relationships = build_relationships(classes)
    html_output = render_html(classes, relationships)
    OUTPUT_PATH.write_text(html_output, encoding="utf-8")
    print(OUTPUT_PATH)


if __name__ == "__main__":
    main()

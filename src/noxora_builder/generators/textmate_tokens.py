"""TextMate token rules for the Crimson Ice syntax palette."""

from __future__ import annotations

from typing import Any

from noxora_builder.config import Palette

Rule = dict[str, Any]


def _rule(name: str, scope: list[str], foreground: str | None = None, style: str | None = None) -> Rule:
    settings: dict[str, str] = {}
    if foreground:
        settings["foreground"] = foreground
    if style is not None:
        settings["fontStyle"] = style
    return {"name": name, "scope": scope, "settings": settings}


def textmate_tokens(p: Palette) -> list[Rule]:
    s, sem = p["syntax"], p["semantic"]
    kw, fn, st, num, ty = s["keywords"], s["functions"], s["strings"], s["numbers"], s["types"]
    com, var, punct = s["comments"], s["variables"], s["punctuation"]
    return [
        _rule("Comments", ["comment", "punctuation.definition.comment", "string.comment"], com, "italic"),
        _rule(
            "Keywords",
            [
                "keyword",
                "keyword.control",
                "keyword.other",
                "storage.type",
                "storage.modifier",
                "keyword.operator.new",
                "keyword.operator.expression",
                "keyword.operator.logical.python",
                "keyword.operator.wordlike",
                "keyword.control.import",
                "keyword.control.from",
                "keyword.other.DML.sql",
                "keyword.other.DDL.sql",
                "keyword.other.sql",
            ],
            kw,
        ),
        _rule(
            "Preprocessor directives",
            ["keyword.control.directive", "punctuation.definition.directive", "meta.preprocessor"],
            kw,
        ),
        _rule(
            "Language variables",
            [
                "variable.language",
                "variable.language.this",
                "variable.language.self",
                "variable.parameter.function.language.special.self.python",
            ],
            kw,
            "italic",
        ),
        _rule(
            "Operators",
            [
                "keyword.operator",
                "keyword.operator.assignment",
                "keyword.operator.arithmetic",
                "keyword.operator.comparison",
                "keyword.operator.relational",
                "storage.type.function.arrow",
                "punctuation.accessor",
                "punctuation.separator.key-value",
            ],
            ty,
        ),
        _rule(
            "Punctuation",
            [
                "punctuation",
                "meta.brace",
                "punctuation.terminator",
                "punctuation.separator",
                "punctuation.definition.parameters",
                "punctuation.definition.block",
            ],
            punct,
        ),
        _rule(
            "Functions and methods",
            [
                "entity.name.function",
                "support.function",
                "meta.function-call entity.name.function",
                "variable.function",
                "entity.name.method",
                "support.function.builtin",
                "meta.function-call.generic",
                "entity.name.function.macro",
                "entity.name.function.preprocessor",
            ],
            fn,
        ),
        _rule(
            "Strings",
            [
                "string",
                "string.quoted",
                "string.template",
                "string.unquoted",
                "constant.character",
                "punctuation.definition.string",
                "string.quoted.single",
                "string.quoted.double",
            ],
            st,
        ),
        _rule(
            "Escapes and regular expressions",
            [
                "constant.character.escape",
                "string.regexp",
                "constant.other.character-class.regexp",
                "keyword.operator.quantifier.regexp",
            ],
            ty,
        ),
        _rule(
            "String interpolation",
            [
                "punctuation.definition.template-expression",
                "punctuation.section.embedded",
                "punctuation.definition.interpolation",
            ],
            kw,
        ),
        _rule(
            "Numbers",
            [
                "constant.numeric",
                "constant.numeric.integer",
                "constant.numeric.float",
                "constant.numeric.hex",
                "constant.numeric.binary",
                "keyword.other.unit",
            ],
            num,
        ),
        _rule(
            "Constants, booleans, null, enum members",
            [
                "constant.language",
                "constant.language.boolean",
                "constant.language.null",
                "constant.language.undefined",
                "constant.other",
                "variable.other.constant",
                "variable.other.enummember",
                "entity.name.constant",
                "support.constant",
                "constant.other.caps",
            ],
            num,
        ),
        _rule(
            "Classes and types",
            [
                "entity.name.type",
                "entity.name.class",
                "support.class",
                "support.type",
                "entity.other.inherited-class",
                "entity.name.type.interface",
                "entity.name.type.struct",
                "entity.name.type.enum",
                "entity.name.type.alias",
                "entity.name.type.parameter",
                "storage.type.primitive",
                "storage.type.built-in",
                "support.type.primitive",
                "support.type.builtin",
                "meta.type.annotation entity.name.type",
                "entity.name.type.class",
                "storage.type.java",
                "storage.type.cs",
            ],
            ty,
        ),
        _rule(
            "Namespaces and modules",
            [
                "entity.name.namespace",
                "entity.name.type.module",
                "entity.name.package",
                "support.module",
                "entity.name.scope-resolution",
            ],
            ty,
        ),
        _rule(
            "Decorators, annotations, labels",
            [
                "meta.decorator",
                "entity.name.function.decorator",
                "punctuation.decorator",
                "storage.type.annotation",
                "punctuation.definition.annotation",
                "entity.name.label",
            ],
            num,
            "italic",
        ),
        _rule(
            "Variables",
            ["variable", "variable.other", "variable.other.readwrite", "meta.definition.variable", "support.variable"],
            var,
        ),
        _rule("Parameters", ["variable.parameter", "meta.parameter variable"], var, "italic"),
        _rule(
            "Properties",
            [
                "variable.other.property",
                "variable.other.object.property",
                "support.variable.property",
                "meta.object-literal.key",
                "entity.name.variable.field",
                "variable.other.member",
            ],
            var,
        ),
        _rule("HTML tags", ["entity.name.tag", "meta.tag.sgml", "punctuation.definition.tag"], kw),
        _rule("HTML attributes", ["entity.other.attribute-name"], num),
        _rule("CSS tag selectors", ["entity.name.tag.css", "entity.name.tag.scss", "entity.name.tag.less"], kw),
        _rule(
            "CSS class and id selectors",
            [
                "entity.other.attribute-name.class.css",
                "entity.other.attribute-name.id.css",
                "entity.other.attribute-name.pseudo-class.css",
                "entity.other.attribute-name.pseudo-element.css",
            ],
            num,
        ),
        _rule(
            "CSS properties",
            [
                "support.type.property-name.css",
                "support.type.vendored.property-name",
                "support.type.property-name.scss",
                "support.type.property-name.less",
            ],
            fn,
        ),
        _rule("CSS values", ["support.constant.property-value.css", "support.constant.font-name"], st),
        _rule(
            "JSON, YAML and INI keys",
            [
                "support.type.property-name.json",
                "support.type.property-name",
                "entity.name.tag.yaml",
                "keyword.other.definition.ini",
            ],
            fn,
        ),
        _rule("Invalid", ["invalid", "invalid.illegal"], sem["error"], "underline"),
        _rule("Deprecated", ["invalid.deprecated"], sem["warning"], "strikethrough"),
        _rule(
            "Markup headings",
            ["markup.heading", "markup.heading entity.name", "punctuation.definition.heading"],
            kw,
            "bold",
        ),
        _rule("Markup bold", ["markup.bold"], num, "bold"),
        _rule("Markup italic", ["markup.italic"], st, "italic"),
        _rule("Markup strikethrough", ["markup.strikethrough"], None, "strikethrough"),
        _rule("Markup code", ["markup.inline.raw", "markup.fenced_code", "markup.raw"], st),
        _rule("Markup links", ["markup.underline.link", "string.other.link", "markup.link"], fn),
        _rule("Markup quotes", ["markup.quote"], com, "italic"),
        _rule("Markup lists", ["punctuation.definition.list.begin.markdown", "markup.list punctuation"], kw),
        _rule("Diff inserted", ["markup.inserted"], sem["gitAdded"]),
        _rule("Diff deleted", ["markup.deleted"], sem["gitDeleted"]),
        _rule("Diff changed", ["markup.changed"], sem["gitModified"]),
        _rule("Diff headers", ["meta.diff.header", "meta.diff.range"], fn),
    ]

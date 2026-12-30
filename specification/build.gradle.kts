import org.asciidoctor.gradle.base.log.Severity
import org.asciidoctor.gradle.jvm.AsciidoctorJExtension
import org.asciidoctor.gradle.jvm.AsciidoctorTask
import org.xml.sax.InputSource
import java.nio.file.Files
import java.nio.file.StandardOpenOption
import javax.xml.transform.TransformerFactory
import javax.xml.transform.sax.SAXSource
import javax.xml.transform.stream.StreamResult

plugins {
    id("org.asciidoctor.jvm.base")
}

group = "org.eclipse.sparkplug"
description = "Sparkplug ${project.version} Specification"

repositories {
    mavenCentral()
}


/* ******************** asciidoctor ******************** */

val asciidoctorDocbook by tasks.registering(AsciidoctorTask::class) {
    group = "spec"

    baseDirFollowsSourceDir()
    sourceDirProperty.set(layout.projectDirectory.dir("src/main/asciidoc"))
    sources {
        include("sparkplug_spec.adoc")
    }
    outputDirProperty.set(layout.buildDirectory.dir("docs/docbook"))

    outputOptions {
        setBackends(listOf("docbook"))
    }

    options = mapOf(
        "doctype" to "article",
        "header_footer" to "true"
    )
    attributes = mapOf(
        "project-version" to version,
        "imagesdir" to "assets/images"
    )

    failureLevel = Severity.WARN
}

val asciidoctorPdf by tasks.registering(AsciidoctorTask::class) {
    group = "spec"

    baseDirFollowsSourceDir()
    sourceDirProperty.set(layout.dir(combineSpecSourceWithNormativeAppendix.map { it.destinationDir }))
    dependsOn(combineSpecSourceWithNormativeAppendix) // needed as sourceDirProperty does not capture dependency
    sources {
        include("sparkplug_spec.adoc")
    }
    outputDirProperty.set(layout.buildDirectory.dir("docs/pdf"))

    resources {
        from("src/main/asciidoc/assets/images")
        into("assets/images")
    }

    outputOptions {
        setBackends(listOf("pdf"))
    }

    configure<AsciidoctorJExtension> {
        modules {
            diagram.use()
            pdf.version(project.property("plugin.asciidoctor.pdf.version"))
        }
    }

    options = mapOf(
        "doctype" to "book",
        "header_footer" to "true",
        "template_engine" to "slim",
        "compact" to "false"
    )
    attributes = mapOf(
        "source-highlighter" to "highlight.js",
        "pagenums" to "true",
        "numbered" to "true",
        "docinfo2" to "true",
        "experimental" to "false",
        "linkcss" to "false",
        "toc" to "true",
        "project-version" to project.version,
        "imagesdir" to "assets/images",
        "pdf-themesdir" to "themes",
        "pdf-theme" to "sparkplug"
    )

    failureLevel = Severity.WARN
}

val asciidoctorHtml by tasks.registering(AsciidoctorTask::class) {
    group = "spec"

    baseDirFollowsSourceDir()
    sourceDirProperty.set(layout.dir(combineSpecSourceWithNormativeAppendix.map { it.destinationDir }))
    dependsOn(combineSpecSourceWithNormativeAppendix) // needed as sourceDirProperty does not capture dependency
    sources {
        include("sparkplug_spec.adoc")
    }
    outputDirProperty.set(layout.buildDirectory.dir("docs/html"))

    resources {
        from("src/main/asciidoc/assets/images")
        into("assets/images")
    }

    outputOptions {
        setBackends(listOf("html5"))
    }

    configure<AsciidoctorJExtension> {
        modules {
            diagram.use()
        }
    }

    options = mapOf(
        "header_footer" to "true"
    )
    attributes = mapOf(
        "source-highlighter" to "highlight.js",
        "toc" to "true",
        "docinfo2" to "true",
        "linkcss" to "false",
        "project-version" to project.version,
        "imagesdir" to "assets/images"
    )

    failureLevel = Severity.WARN
}

val renameHtml by tasks.registering(Copy::class) {
    group = "spec"

    dependsOn(asciidoctorHtml) // needed as outputDirProperty does not propagate dependency
    from(asciidoctorHtml.get().outputDirProperty.file("sparkplug_spec.html")) {
        rename { "index.html" }
    }
    into(asciidoctorHtml.get().outputDirProperty)
}

/* ******************** duplicated enum consistency ******************** */

// The Protocol Buffers enums appear twice in the Payloads chapter: once in the full schema listing
// and once in the section that documents them. extractProtoSchema lifts only the first listing, so
// a change made to one copy and not the other produces a specification whose normative schema and
// whose prose disagree, with a green build. This compares the name/value pairs of every enum that
// appears more than once and fails if they do not match. Comments and spacing are not compared,
// because only the names and the values reach the wire.
val checkDuplicatedEnums by tasks.registering {
    group = "verification"
    description = "Fails if an enum that appears more than once in the Payloads chapter disagrees between copies."
    val chapter = layout.projectDirectory.file(
        "src/main/asciidoc/chapters/Sparkplug_6_Payloads.adoc")
    inputs.file(chapter)
    val marker = layout.buildDirectory.file("checks/duplicated-enums.ok")
    outputs.file(marker)
    doLast {
        val text = chapter.asFile.readText()
        val block = Regex("^enum\\s+(\\w+)\\s*\\{\\R(.*?)^\\}", setOf(
            RegexOption.DOT_MATCHES_ALL, RegexOption.MULTILINE))
        val entry = Regex("^\\s*(\\w+)\\s*=\\s*(\\d+)\\s*;", RegexOption.MULTILINE)

        val copies = linkedMapOf<String, MutableList<Map<String, String>>>()
        for (m in block.findAll(text)) {
            val name = m.groupValues[1]
            val values = entry.findAll(m.groupValues[2])
                .associate { it.groupValues[1] to it.groupValues[2] }
            copies.getOrPut(name) { mutableListOf() }.add(values)
        }
        require(copies.isNotEmpty()) { "found no enum blocks in ${chapter.asFile}" }

        val problems = mutableListOf<String>()
        for ((name, all) in copies) {
            if (all.size < 2) continue
            val first = all[0]
            for ((i, other) in all.withIndex().drop(1)) {
                if (other == first) continue
                val onlyFirst = first.keys - other.keys
                val onlyOther = other.keys - first.keys
                val differing = first.keys.intersect(other.keys).filter { first[it] != other[it] }
                val detail = buildString {
                    if (onlyFirst.isNotEmpty())
                        append("\n    only in copy 1: " + onlyFirst.sorted().joinToString(", ") { "$it = ${first[it]}" })
                    if (onlyOther.isNotEmpty())
                        append("\n    only in copy ${i + 1}: " + onlyOther.sorted().joinToString(", ") { "$it = ${other[it]}" })
                    for (k in differing.sorted())
                        append("\n    $k is ${first[k]} in copy 1 and ${other[k]} in copy ${i + 1}")
                }
                problems += "enum $name: copy 1 and copy ${i + 1} disagree.$detail"
            }
        }
        if (problems.isNotEmpty()) {
            throw GradleException(
                "The duplicated enum listings in ${chapter.asFile.name} disagree. " +
                "Only the first listing reaches the extracted .proto, so the specification would " +
                "ship a normative schema that its own Data Types section contradicts.\n\n" +
                problems.joinToString("\n\n"))
        }
        val f = marker.get().asFile
        f.parentFile.mkdirs()
        f.writeText(copies.entries.joinToString("\n") { "${it.key}: ${it.value.size} copy/copies, ${it.value[0].size} values" } + "\n")
    }
}

/* ******************** anchor rendering ******************** */

// An anchor can be present in the AsciiDoc source, resolve every link that points at it, and still
// be absent from the rendered HTML: an [[anchor]] with no blank line before it is absorbed into the
// preceding paragraph, which is valid AsciiDoc and emits no warning, but produces no element id.
// These ids are the fragment identifiers of the published specification, so losing one silently
// breaks every external deep link to that section. Neither view catches this alone: the id often
// survives on the preceding paragraph, so the rendered output still carries it, while the source
// does contain the anchor. This task therefore checks both - that each anchor stands free of the
// block above it in the source, and that it renders as an element id - and resolves every
// cross-reference against those ids so a link to a section that no longer renders is caught too.
val checkAnchors by tasks.registering {
    group = "verification"
    description = "Fails if an anchor does not render as an element id, or a cross-reference resolves to none."
    val specDir = combineSpecSourceWithNormativeAppendix.map { it.destinationDir }
    val renderedHtml = asciidoctorHtml.get().outputDirProperty.file("sparkplug_spec.html")
    dependsOn(renameHtml) // renameHtml also writes the html output dir, so depending on asciidoctorHtml alone
                          // leaves the two unordered: a deprecation warning on Gradle 7.6, an error on 8,
                          // and renameHtml's execution optimizations disabled either way
    inputs.dir(specDir)
    inputs.file(renderedHtml)
    val marker = layout.buildDirectory.file("checks/anchors.ok")
    outputs.file(marker)
    doLast {
        val html = renderedHtml.get().asFile.readText()
        val ids = Regex("""\bid="([^"]+)"""").findAll(html).map { it.groupValues[1] }.toSet()
        require(ids.isNotEmpty()) { "found no element ids in ${renderedHtml.get().asFile}" }

        val root = specDir.get()
        val anchorLine = Regex("""^\s*\[\[([A-Za-z0-9_\-.:]+)]]\s*$""")
        // A delimited block's closing line ends the block, so an anchor straight after one is free-standing.
        val blockDelimiter = Regex("""^(-{2}|-{4,}|\.{4,}|={4,}|\*{4,}|_{4,}|\|={3,})$""")
        // AsciiDoc reads a line as a block attribute list only when the whole line is [...]. Accepting any
        // line that merely starts with '[' would accept a one-line assertion, which is a paragraph, and so
        // would let the folded anchor this check exists to catch pass as separated.
        val blockAttribute = Regex("""^\[.*]$""")
        val reference = Regex("""link:#([A-Za-z0-9_\-.:]+)\[|<<([A-Za-z0-9_\-.:]+)[,>]""")

        val anchors = linkedMapOf<String, String>()      // anchor -> first definition site
        val references = linkedMapOf<String, MutableList<String>>() // target -> every site referencing it
        val unseparated = linkedMapOf<String, String>()  // anchor -> site, where no blank line precedes it
        var files = 0
        root.walkTopDown().filter { it.isFile && it.extension == "adoc" }.sorted().forEach { f ->
            files++
            val where = f.relativeTo(root).path
            var inComment = false
            val lines = f.readLines()
            lines.forEachIndexed { i, line ->
                if (line.trim() == "////") { inComment = !inComment; return@forEachIndexed }
                if (inComment) return@forEachIndexed
                anchorLine.find(line)?.let {
                    val name = it.groupValues[1]
                    anchors.putIfAbsent(name, "$where:${i + 1}")
                    // An anchor whose id survives on the wrong element is invisible to the id check below:
                    // folded into a preceding paragraph it still emits <div id="..."> while the heading it
                    // was written for becomes literal text. Only the source separation shows that.
                    val previous = lines.getOrNull(i - 1)
                    val separated = i == 0 || previous == null || previous.isBlank() ||
                        blockAttribute.matches(previous.trim()) || previous.trim() == "////" ||
                        blockDelimiter.matches(previous.trim())
                    if (!separated) unseparated.putIfAbsent(name, "$where:${i + 1}")
                }
                for (m in reference.findAll(line)) {
                    val target = m.groupValues[1].ifEmpty { m.groupValues[2] }
                    // Every site, not just the first: a target broken in two places would otherwise report
                    // one, and the second would only surface on the build after it was fixed.
                    references.getOrPut(target) { mutableListOf() }.add("$where:${i + 1}")
                }
            }
        }
        // Without these the check is a no-op the moment its own extraction stops matching: an empty set
        // trivially satisfies every assertion below and the build goes green. checkDuplicatedEnums guards
        // the same way.
        require(files > 0) { "found no .adoc files under $root" }
        require(anchors.isNotEmpty()) {
            "found no [[anchor]] definitions under $root - the anchor syntax or this check has changed"
        }
        require(references.isNotEmpty()) {
            "found no cross-references under $root - the reference syntax or this check has changed"
        }

        val unrendered = anchors.filterKeys { it !in ids }
        val unresolved = references.filterKeys { it !in ids }

        if (unrendered.isNotEmpty() || unresolved.isNotEmpty() || unseparated.isNotEmpty()) {
            val detail = buildString {
                if (unrendered.isNotEmpty()) {
                    append("\n\nAnchors that do not render as an element id (")
                    append(unrendered.size).append("):")
                    unrendered.forEach { (a, w) -> append("\n    [[").append(a).append("]]  ").append(w) }
                }
                if (unseparated.isNotEmpty()) {
                    append("\n\nAnchors with no blank line before them (")
                    append(unseparated.size).append("):")
                    unseparated.forEach { (a, w) -> append("\n    [[").append(a).append("]]  ").append(w) }
                    append("\n  AsciiDoc folds such an anchor into the preceding block. Where that block is a ")
                    append("paragraph the id still renders, on the paragraph, while the section heading below ")
                    append("the anchor becomes literal text - so the id check above cannot see it.")
                }
                if (unresolved.isNotEmpty()) {
                    append("\n\nCross-references that resolve to no element id (")
                    append(unresolved.size).append("):")
                    unresolved.forEach { (t, sites) ->
                        append("\n    #").append(t).append("  <- ").append(sites.joinToString(", "))
                    }
                }
            }
            throw GradleException(
                "The rendered specification does not carry every anchor its source defines.$detail\n")
        }

        val f = marker.get().asFile
        f.parentFile.mkdirs()
        val links = references.values.sumOf { it.size }
        f.writeText("$links cross-references to ${references.size} targets, ${anchors.size} anchors, " +
            "all separated in source and present among ${ids.size} element ids\n")
    }
}

/* ******************** normative assertions ******************** */

// A normative assertion is written as
//     [tck-testable tck-id-x]#[yellow-background]*[tck-id-x] text*#
// and carries its id twice: in the role, which the tck-audit stylesheet extracts and the TCK reports
// against, and in the text, which is what a reader of the published document sees. checkAssertionIds
// and checkAssertionReferences read the chapter sources through this one function so that they agree
// on what an assertion is.
data class Assertion(val site: String, val roleId: String, val shownId: String, val text: String)

fun readAssertions(chapters: File): List<Assertion> {
    val opening = Regex("""\[tck-(?:not-)?testable (tck-id-[A-Za-z0-9_-]+)]#\[yellow-background]\*\[(tck-id-[A-Za-z0-9_-]+)]""")
    val marker = Regex("""\[tck-(?:not-)?testable\b""")
    val found = mutableListOf<Assertion>()
    val malformed = mutableListOf<String>()
    var files = 0
    chapters.walkTopDown().filter { it.isFile && it.extension == "adoc" }.sorted().forEach { f ->
        files++
        val lines = f.readLines()
        lines.forEachIndexed { i, line ->
            if (!marker.containsMatchIn(line)) return@forEachIndexed
            val site = "${f.name}:${i + 1}"
            val m = opening.find(line)
            if (m == null) { malformed += "$site  does not open in the expected form"; return@forEachIndexed }
            val body = StringBuilder(line.substring(m.range.last + 1))
            var j = i
            while (!body.contains("*#") && j + 1 < lines.size && lines[j + 1].isNotBlank()) {
                j++
                body.append(' ').append(lines[j])
            }
            val end = body.indexOf("*#")
            if (end < 0) { malformed += "$site  has no closing *#"; return@forEachIndexed }
            found += Assertion(site, m.groupValues[1], m.groupValues[2],
                body.substring(0, end).replace(Regex("\\s+"), " ").trim())
        }
    }
    // An assertion these checks cannot parse is one they silently skip, so it fails here instead. The
    // empty cases are guarded for the same reason as in checkAnchors: no input satisfies every check.
    require(files > 0) { "found no .adoc files under $chapters" }
    if (malformed.isNotEmpty()) {
        throw GradleException("Normative assertions that could not be parsed (${malformed.size}):\n    " +
            malformed.joinToString("\n    ") + "\n")
    }
    require(found.isNotEmpty()) {
        "found no normative assertions under $chapters - the assertion markup or this check has changed"
    }
    return found
}

// The TCK reports a failure against the role id. If the id shown in the text differs, a reader who
// searches the published specification for the id the TCK printed finds nothing.
val checkAssertionIds by tasks.registering {
    group = "verification"
    description = "Fails if a normative assertion shows a different tck-id from the one in its role."
    val chapters = layout.projectDirectory.dir("src/main/asciidoc/chapters")
    inputs.dir(chapters)
    val marker = layout.buildDirectory.file("checks/assertion-ids.ok")
    outputs.file(marker)
    doLast {
        val assertions = readAssertions(chapters.asFile)
        val differing = assertions.filter { it.roleId != it.shownId }
        if (differing.isNotEmpty()) {
            throw GradleException(
                "Normative assertions whose displayed tck-id differs from the id in their role " +
                "(${differing.size}). The TCK reports the role id, so the published document must show " +
                "the same one.\n" +
                differing.joinToString("") { "\n    ${it.site}\n        role:  ${it.roleId}\n        shown: ${it.shownId}" } +
                "\n")
        }
        val f = marker.get().asFile
        f.parentFile.mkdirs()
        f.writeText("${assertions.size} assertions, each showing the id in its role\n")
    }
}

// The text of each assertion is extracted on its own into tck-audit.xml, and from there into the
// TCK, which prints it in failure reports. Text that points at its surroundings - 'the table above',
// 'the following conditions', 'as defined in this section' - then points at nothing. An assertion
// has to name what it refers to: a table or section by its title, or an <<anchor,Title>>
// cross-reference, which survives extraction as the title.
//
// Only references to the document's own layout are matched. 'the following message' and 'the
// following MQTT CONNECT packet' mean the next one in a sequence and are left alone, as is 'above'
// or 'below' used of a quantity. A bare demonstrative ('this packet') cannot be told from ordinary
// usage and is not matched.
val checkAssertionReferences by tasks.registering {
    group = "verification"
    description = "Fails if a normative assertion refers to its surroundings by position."
    val chapters = layout.projectDirectory.dir("src/main/asciidoc/chapters")
    inputs.dir(chapters)
    val marker = layout.buildDirectory.file("checks/assertion-references.ok")
    outputs.file(marker)
    doLast {
        val layoutNoun = "tables?|rules?|requirements?|schemas?|sections?|lists?|figures?|examples?|" +
            "assertions?|statements?|paragraphs?|chapters?"
        val positional = listOf(
            Regex("""\b(?:$layoutNoun)\s+(?:above|below)\b""", RegexOption.IGNORE_CASE),
            Regex("""\b(?:above|below)\s+(?:$layoutNoun)\b""", RegexOption.IGNORE_CASE),
            Regex("""\b(?:as|described|defined|listed|given|shown|noted|specified|stated|mentioned)\s+(?:above|below)\b""",
                RegexOption.IGNORE_CASE),
            Regex("""\bthe following\b(?!\s+(?:message|MQTT CONNECT packet|bd_seq number)\b)""", RegexOption.IGNORE_CASE),
            Regex("""\bas follows\b""", RegexOption.IGNORE_CASE),
            Regex(""":$"""), // ends by introducing content that is not in the assertion
            Regex("""\bthis\s+(?:section|chapter|table|list|figure|paragraph|appendix)\b""", RegexOption.IGNORE_CASE),
            Regex("""\b(?:preceding|previous|next|aforementioned)\s+(?:$layoutNoun)\b""", RegexOption.IGNORE_CASE))
        // A cross-reference is replaced by its title, which is what extraction leaves, so that the
        // name of an anchor is never matched.
        val xref = Regex("""<<[^,>]+(?:,([^>]*))?>>""")

        val assertions = readAssertions(chapters.asFile)
        val breaking = linkedMapOf<String, Pair<String, String>>() // role id -> site, phrase
        for (a in assertions) {
            val text = xref.replace(a.text) { it.groupValues[1] }
            val hit = positional.mapNotNull { it.find(text) }.firstOrNull() ?: continue
            breaking[a.roleId] = a.site to hit.value
        }

        if (breaking.isNotEmpty()) {
            val detail = buildString {
                append("\n\nAssertions that refer to their surroundings by position (").append(breaking.size).append("):")
                breaking.forEach { (id, v) -> append("\n    ").append(v.first).append("  ").append(id).append("  '").append(v.second).append("'") }
                append("\n  Assertion text is extracted on its own for the TCK, where such a reference points at ")
                append("nothing. Name the target instead: a table or section by its title, or an ")
                append("<<anchor,Title>> cross-reference.")
            }
            throw GradleException("Normative assertions must stand on their own.$detail\n")
        }
        val f = marker.get().asFile
        f.parentFile.mkdirs()
        f.writeText("${assertions.size} assertions, none referring to its surroundings by position\n")
    }
}

// BCP 14 gives MUST, SHOULD, MAY and the other key words their meaning only in capitals, and only
// assertion text is extracted into tck-audit.xml, the Normative Statements appendix and the TCK. A
// key word in capitals outside an assertion therefore reads as a requirement and is tracked as
// none. This fails on one. Such a sentence either is a requirement, and becomes an assertion, or
// describes one stated elsewhere, and is written without the key word.
//
// A paragraph or list item that opens with 'Non-normative comment' is not checked: it is labelled as
// carrying no requirement, and several use a key word to discuss one ('this is a MAY rather than a
// MUST because'). A key word in double quotes is not checked either, which is how the Introduction
// lists them; a key word inside a longer quotation is checked. Delimited listing and literal blocks
// are skipped.
val checkNormativeKeywords by tasks.registering {
    group = "verification"
    description = "Fails if a BCP 14 key word in capitals appears outside a normative assertion."
    val chapters = layout.projectDirectory.dir("src/main/asciidoc/chapters")
    inputs.dir(chapters)
    val marker = layout.buildDirectory.file("checks/normative-keywords.ok")
    outputs.file(marker)
    doLast {
        val assertion = Regex("""\[tck-(?:not-)?testable [^\]]+]#.*?\*#""", RegexOption.DOT_MATCHES_ALL)
        val words = "MUST|SHALL|SHOULD|REQUIRED|RECOMMENDED|MAY|OPTIONAL"
        val keyword = Regex("""\b(?:$words)\b(?: NOT\b)?""")
        // Only a key word quoted on its own is exempt, so '"the Edge Node MUST"' is still reported.
        val quoted = Regex(""""(?:$words)(?: NOT)?"""")
        val delimiter = Regex("""^(-{4,}|\.{4,})$""")
        val blockStart = Regex("""^(\*+ |\.+ |\[|=+ |\|)""")
        val listMarker = Regex("""^(\*+|\.+)\s+""")

        val outside = mutableListOf<String>()
        var files = 0
        var inAssertions = 0
        var blanked = 0
        chapters.asFile.walkTopDown().filter { it.isFile && it.extension == "adoc" }.sorted().forEach { f ->
            files++
            val source = f.readText()
            inAssertions += assertion.findAll(source).sumOf { keyword.findAll(it.value).count() }
            blanked += assertion.findAll(source).count()
            // Assertions are blanked rather than removed so that line numbers still match the file.
            val lines = assertion.replace(source) { it.value.replace(Regex("[^\\n]"), " ") }.lines()
            // A delimited block closes only on a line identical to the one that opened it, so the opening
            // line is kept: a different delimiter inside the block is content, not the end of it.
            var open: String? = null
            var i = 0
            while (i < lines.size) {
                val line = lines[i]
                if (open != null) { if (line == open) open = null; i++; continue }
                if (delimiter.matches(line)) { open = line; i++; continue }
                if (line.isBlank()) { i++; continue }
                val start = i
                val block = StringBuilder(line)
                i++
                while (i < lines.size && lines[i].isNotBlank() && !blockStart.containsMatchIn(lines[i]) &&
                    !delimiter.matches(lines[i])) {
                    block.append(' ').append(lines[i])
                    i++
                }
                val text = block.toString().replace(Regex("\\s+"), " ").trim()
                if (listMarker.replace(text, "").startsWith("Non-normative comment")) continue
                keyword.findAll(quoted.replace(text, "")).map { it.value }.toList().takeIf { it.isNotEmpty() }?.let {
                    outside += "${f.name}:${start + 1}  ${it.joinToString(", ")}"
                }
            }
            if (open != null) {
                throw GradleException("${f.name}: a delimited block opened with '$open' is never closed")
            }
        }
        require(files > 0) { "found no .adoc files under ${chapters.asFile}" }
        // This check blanks assertions by pattern and does not go through readAssertions. The two have
        // to agree on what an assertion is, or text this check takes for an assertion goes unchecked.
        val parsed = readAssertions(chapters.asFile).size
        require(blanked == parsed) {
            "this check found $blanked assertions and readAssertions found $parsed - the two no longer agree " +
            "on the assertion markup"
        }
        require(inAssertions > 0) {
            "found no BCP 14 key word in any assertion - the assertion markup or this check has changed"
        }
        if (outside.isNotEmpty()) {
            throw GradleException(
                "BCP 14 key words in capitals outside a normative assertion (${outside.size}):\n    " +
                outside.joinToString("\n    ") +
                "\n  Only assertion text reaches the TCK and the Normative Statements appendix. Make the " +
                "sentence an assertion if it states a requirement, or write it without the key word if " +
                "it describes one stated elsewhere.\n")
        }
        val f = marker.get().asFile
        f.parentFile.mkdirs()
        f.writeText("$inAssertions key words, all inside assertions, across $files files\n")
    }
}

tasks.build {
    dependsOn(asciidoctorPdf, asciidoctorHtml, renameHtml, checkDuplicatedEnums, checkAnchors,
        checkAssertionIds, checkAssertionReferences, checkNormativeKeywords)
}


/* ******************** xsl transformation ******************** */

val xsltAudit by tasks.registering(XslTransform::class) {
    group = "tck"

    inputFile.set(asciidoctorDocbook.get().outputDirProperty.file("sparkplug_spec.xml"))
    dependsOn(asciidoctorDocbook) // needed as outputDirProperty does not propagate dependency
    xslFile.set(layout.projectDirectory.file("src/main/xsl/tck-audit.xsl"))
    parameters.put("currentDate", java.time.Instant.now().toString())
    parameters.put("revision", project.version.toString())
    outputFile.set(layout.buildDirectory.file("tck-audit.xml"))
}

val xsltNormativeStatements by tasks.registering(XslTransform::class) {
    group = "spec"

    inputFile.set(xsltAudit.get().outputFile)
    xslFile.set(layout.projectDirectory.file("src/main/xsl/normative-statements.xsl"))
    outputFile.set(layout.buildDirectory.file("normative-statements.adoc"))
}

abstract class XslTransform : DefaultTask() {

    @get:InputFile
    val inputFile = project.objects.fileProperty()

    @get:InputFile
    val xslFile = project.objects.fileProperty()

    @get:Input
    val parameters = project.objects.mapProperty<String, String>()

    @get:OutputFile
    val outputFile = project.objects.fileProperty()

    @TaskAction
    protected fun run() {
        val inputFileStream = Files.newInputStream(inputFile.get().asFile.toPath(), StandardOpenOption.READ)
        val xslFileStream = Files.newInputStream(xslFile.get().asFile.toPath(), StandardOpenOption.READ)
        val outputFileStream = Files.newOutputStream(
            outputFile.get().asFile.toPath(),
            StandardOpenOption.CREATE,
            StandardOpenOption.TRUNCATE_EXISTING
        )

        val transformerFactory = TransformerFactory.newInstance()
        val template = transformerFactory.newTemplates(SAXSource(InputSource(xslFileStream)))
        val transformer = template.newTransformer()

        parameters.get().forEach { (name, value) ->
            transformer.setParameter(name, value)
        }

        transformer.transform(SAXSource(InputSource(inputFileStream)), StreamResult(outputFileStream))
        transformer.reset()
    }
}

val createNormativeAppendix by tasks.registering {
    group = "spec"

    val normativeAppendixHeader = layout.projectDirectory.file("src/main/asciidoc/chapters/Sparkplug_Appendix_B.adoc")
    inputs.file(normativeAppendixHeader)
    val normativeStatementsAdoc = xsltNormativeStatements.get().outputFile
    inputs.file(normativeStatementsAdoc)
    val normativeAppendixFile = layout.buildDirectory.file("Sparkplug_Appendix_B.adoc")
    outputs.file(normativeAppendixFile)

    doLast {
        normativeAppendixFile.get().asFile.apply {
            writeText(normativeAppendixHeader.asFile.readText())
            appendText(normativeStatementsAdoc.get().asFile.readText())
        }
    }
}

val combineSpecSourceWithNormativeAppendix by tasks.registering(Sync::class) {
    group = "spec"

    from("src/main/asciidoc") { exclude("chapters/Sparkplug_Appendix_B.adoc") }
    from(createNormativeAppendix) { into("chapters") }
    into(layout.buildDirectory.dir("spec"))
}

/* ******************** protobuf schema extraction ******************** */

// The Protocol Buffers schema lives in the Payloads chapter so that the specification text is its
// single source of truth. This lifts it out so the TCK can generate against the same bytes the
// specification publishes, rather than a copy that drifts.
val extractProtoSchema by tasks.registering {
    group = "tck"
    val chapter = layout.projectDirectory.file(
        "src/main/asciidoc/chapters/Sparkplug_6_Payloads.adoc")
    val output = layout.buildDirectory.file("proto/sparkplug_p.proto")
    inputs.file(chapter)
    outputs.file(output)
    doLast {
        val text = chapter.asFile.readText()
        val heading = "==== Google Protocol Buffer Schema"
        val from = text.indexOf(heading)
        require(from >= 0) { "could not find the schema heading in ${chapter.asFile}" }
        val block = Regex("^----\\R(.*?)^----", setOf(
            RegexOption.DOT_MATCHES_ALL, RegexOption.MULTILINE)).find(text.substring(from))
        require(block != null) { "could not find the schema listing after $heading" }
        val schema = block.groupValues[1]
        require(schema.contains("message Payload")) { "extracted block is not the schema" }
        val file = output.get().asFile
        file.parentFile.mkdirs()
        file.writeText(schema)
    }
}

/* ******************** artifacts ******************** */

val tckAuditXml: Configuration by configurations.creating {
    isCanBeConsumed = true
    isCanBeResolved = false
    attributes {
        attribute(Category.CATEGORY_ATTRIBUTE, objects.named("tck-audit"))
    }
}

val protoSchema: Configuration by configurations.creating {
    isCanBeConsumed = true
    isCanBeResolved = false
    attributes {
        attribute(Category.CATEGORY_ATTRIBUTE, objects.named("sparkplug-proto"))
    }
}

artifacts {
    add(tckAuditXml.name, xsltAudit)
    add(protoSchema.name, extractProtoSchema.map { it.outputs.files.singleFile }) {
        builtBy(extractProtoSchema)
    }
}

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

tasks.build {
    dependsOn(asciidoctorPdf, asciidoctorHtml, renameHtml, checkDuplicatedEnums)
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

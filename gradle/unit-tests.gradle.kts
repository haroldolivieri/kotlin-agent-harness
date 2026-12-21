import org.jacoco.core.analysis.Analyzer
import org.jacoco.core.analysis.CoverageBuilder
import org.jacoco.core.analysis.IMethodCoverage
import org.jacoco.core.tools.ExecFileLoader
import org.objectweb.asm.ClassReader
import org.objectweb.asm.Opcodes
import org.objectweb.asm.tree.ClassNode
import org.objectweb.asm.tree.FieldInsnNode
import org.objectweb.asm.tree.MethodInsnNode
import org.objectweb.asm.tree.MethodNode
import javax.xml.parsers.DocumentBuilderFactory

buildscript {
    repositories {
        clear()
        mavenCentral()
    }
    dependencies {
        val jacoco = project.extensions.getByType<JacocoPluginExtension>()
        classpath("org.jacoco:org.jacoco.core:${jacoco.toolVersion}")
    }
}

// Kotlin metadata kind 1 denotes a class, excluding file facades and compiler helpers.
fun ClassNode.isSubject(): Boolean {
    val metadata = visibleAnnotations?.find { it.desc == "Lkotlin/Metadata;" } ?: return false
    val kind = metadata.values.chunked(2).find { it.first() == "k" }?.last() ?: 1
    return kind == 1 && '$' !in name && access and Opcodes.ACC_PUBLIC != 0
}

fun MethodNode.isBehaviour(): Boolean {
    if (name.startsWith("<") || access and Opcodes.ACC_SYNTHETIC != 0) return false
    val ops = instructions.filter { it.opcode >= 0 }.toMutableList()
    // Kotlin inserts a null check before assigning a non-null reference.
    val check = ops.getOrNull(2) as? MethodInsnNode
    if (check?.owner == "kotlin/jvm/internal/Intrinsics" && check.name == "checkNotNullParameter") {
        ops.subList(0, 3).clear()
    }
    val field = ops.filterIsInstance<FieldInsnNode>().singleOrNull() ?: return true
    // Ignore simple field access. A computed property can contain a rule.
    val property = field.name.replaceFirstChar { it.uppercase() }
    val method = name.substringBefore('$')
    return when (field.opcode) {
        Opcodes.GETFIELD, Opcodes.GETSTATIC -> ops.size > 3 || (method != "get$property" && method != field.name)
        Opcodes.PUTFIELD, Opcodes.PUTSTATIC -> ops.size > 4 || !method.startsWith("set")
        else -> true
    }
}

// Kotlin calls a synthetic bridge when a test omits default arguments.
fun MethodInsnNode.calls(method: IMethodCoverage): Boolean =
    (name == method.name && desc == method.desc) ||
        name == method.name + "\$default" ||
        (name == "<init>" && method.name == name && "DefaultConstructorMarker" in desc)

fun Test.executedClasses(): Set<String> {
    val parser = DocumentBuilderFactory.newInstance().apply {
        setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
    }.newDocumentBuilder()
    val files = reports.junitXml.outputLocation.get().asFileTree.matching { include("TEST-*.xml") }
    return buildSet {
        for (report in files) {
            val cases = parser.parse(report).getElementsByTagName("testcase")
            for (i in 0 until cases.length) {
                val name = cases.item(i).attributes.getNamedItem("classname").nodeValue
                add(name.substringBefore('$').replace('.', '/'))
            }
        }
    }
}

val unit = tasks.named<Test>("test")
val sets = project.extensions.getByType<SourceSetContainer>()
fun classes(sourceSet: String) = sets[sourceSet].output.classesDirs.asFileTree.matching { include("**/*.class") }

val checkUnitTests = tasks.register("checkUnitTests") {
    group = "verification"
    description = "Checks for a dedicated unit test for each Kotlin class with behaviour."
    dependsOn(unit)
    doLast {
        val test = unit.get()
        val ran = if (test.state.noSource) emptySet() else test.executedClasses()
        val data = ExecFileLoader()
        if (ran.isNotEmpty()) data.load(checkNotNull(test.extensions.getByType<JacocoTaskExtension>().destinationFile))

        // Include JUnit nested tests and coroutine bodies compiled into separate classes.
        val tests = classes("test").map { ClassNode().apply { ClassReader(it.readBytes()).accept(this, 0) } }
            .groupBy { it.name.substringBefore('$') }
        val problems = mutableListOf<String>()
        for (file in classes("main")) {
            val bytes = file.readBytes()
            val subject = ClassNode().apply { ClassReader(bytes).accept(this, 0) }
            if (!subject.isSubject()) continue
            val methods = subject.methods.filter { it.isBehaviour() }.map { it.name + it.desc }.toSet()
            val coverage = CoverageBuilder()
            Analyzer(data.executionDataStore, coverage).analyzeClass(bytes, file.name)
            val logic = coverage.classes.single().methods.filter {
                it.name + it.desc in methods || (it.name == "<init>" && it.branchCounter.totalCount > 0)
            }
            if (logic.isEmpty()) continue

            val expected = subject.name + "Test"
            val filename = expected.substringAfterLast('/') + ".kt"
            val name = subject.name.replace('/', '.')
            val matching = tests[expected].orEmpty().filter { it.sourceFile == filename }
            val calls = matching.flatMap { it.methods }
                .flatMap { it.instructions.filterIsInstance<MethodInsnNode>() }
                .filter { it.owner == subject.name }
            val tested = logic.any { method ->
                method.instructionCounter.coveredCount > 0 && calls.any { it.calls(method) }
            }
            when {
                expected !in ran || matching.none { it.name == expected } -> problems += "$name needs a runnable $filename in its package."
                calls.isEmpty() -> problems += "$filename must use $name directly."
                !tested -> problems += "$filename must exercise behaviour in $name."
            }
        }
        check(problems.isEmpty()) { problems.sorted().joinToString("\n") }
    }
}

tasks.named("check") { dependsOn(checkUnitTests) }

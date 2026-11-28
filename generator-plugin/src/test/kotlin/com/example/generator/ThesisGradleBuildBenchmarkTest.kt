package com.example.generator

import com.android.tools.idea.wizard.template.ModuleTemplateData
import com.android.tools.idea.wizard.template.ProjectTemplateData
import com.android.tools.idea.wizard.template.RecipeExecutor
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.io.File
import java.lang.reflect.Proxy
import kotlin.math.sqrt

class ThesisGradleBuildBenchmarkTest {

    private val tempDirsToClean = mutableListOf<File>()

    @Before
    fun setUp() {
        tempDirsToClean.clear()
    }

    @After
    fun tearDown() {
        tempDirsToClean.forEach { dir ->
            if (dir.exists()) {
                try {
                    dir.deleteRecursively()
                } catch (_: Exception) {
                    // ignore cleanup exceptions
                }
            }
        }
    }

    private fun createTempTestDir(prefix: String): File {
        val baseDir = try {
            File("C:\\b").canonicalFile.apply { mkdirs() }
        } catch (_: Exception) {
            File("build\\tmp\\b").canonicalFile.apply { mkdirs() }
        }
        val cleanPrefix = prefix.replace("Architecture", "").replace("Feature", "").lowercase()
        val dir = File(baseDir, "${cleanPrefix}_${(100..999).random()}").canonicalFile
        dir.mkdirs()
        tempDirsToClean.add(dir)
        return dir
    }

    private fun findRepoRoot(): File {
        var current = File(".").canonicalFile
        while (current != null && !File(current, "gradlew.bat").exists()) {
            val parent = current.parentFile ?: break
            current = parent
        }
        return current ?: File("C:\\Users\\riaba\\OS Labs\\Mastersfinalwork").canonicalFile
    }

    private fun setupProjectForAutonomousBuild(projectDir: File) {
        val repoRoot = findRepoRoot()

        File(repoRoot, "gradlew").copyTo(File(projectDir, "gradlew"), overwrite = true)
        File(repoRoot, "gradlew.bat").copyTo(File(projectDir, "gradlew.bat"), overwrite = true)

        val wrapperSrc = File(repoRoot, "gradle/wrapper")
        if (wrapperSrc.exists()) {
            wrapperSrc.copyRecursively(File(projectDir, "gradle/wrapper"), overwrite = true)
        }

        val rawSdkPath = System.getenv("ANDROID_HOME")
            ?: System.getenv("ANDROID_SDK_ROOT")
            ?: "C:/Users/${System.getProperty("user.name")}/AppData/Local/Android/Sdk"
        val normalizedSdkPath = File(rawSdkPath).absolutePath.replace('\\', '/')

        File(projectDir, "local.properties").writeText("sdk.dir=$normalizedSdkPath\n")
    }

    private fun runGradleTask(projectDir: File, vararg args: String): Pair<Int, String> {
        val isWindows = System.getProperty("os.name").lowercase().contains("win")
        val cmd = if (isWindows) {
            mutableListOf("cmd.exe", "/c", "gradlew.bat").apply { addAll(args) }
        } else {
            mutableListOf("./gradlew").apply { addAll(args) }
        }

        val processBuilder = ProcessBuilder(cmd)
            .directory(projectDir)
            .redirectErrorStream(true)

        processBuilder.environment().remove("ANDROID_PREFS_ROOT")
        val rawSdkPath = System.getenv("ANDROID_HOME")
            ?: System.getenv("ANDROID_SDK_ROOT")
            ?: "C:/Users/${System.getProperty("user.name")}/AppData/Local/Android/Sdk"
        val normalizedSdkPath = File(rawSdkPath).absolutePath.replace('\\', '/')
        processBuilder.environment()["ANDROID_HOME"] = normalizedSdkPath
        processBuilder.environment()["ANDROID_SDK_ROOT"] = normalizedSdkPath

        val process = processBuilder.start()
        val output = process.inputStream.bufferedReader().readText()
        val exitCode = process.waitFor()

        return Pair(exitCode, output)
    }

    private fun createDefaultValueForType(type: Class<*>, rootDir: File): Any? {
        if (type == File::class.java) return rootDir
        if (type == String::class.java) return "8.8.0"
        if (type == Boolean::class.javaPrimitiveType || type == Boolean::class.javaObjectType) return false
        if (type == Int::class.javaPrimitiveType || type == Int::class.javaObjectType) return 35
        if (type == Long::class.javaPrimitiveType || type == Long::class.javaObjectType) return 35L
        if (type == Double::class.javaPrimitiveType || type == Double::class.javaObjectType) return 0.0
        if (type == Float::class.javaPrimitiveType || type == Float::class.javaObjectType) return 0.0f
        if (type.isEnum) return type.enumConstants?.firstOrNull()
        if (List::class.java.isAssignableFrom(type)) return emptyList<Any>()
        if (Set::class.java.isAssignableFrom(type)) return emptySet<Any>()
        if (Map::class.java.isAssignableFrom(type)) return emptyMap<Any, Any>()

        if (type.isInterface) {
            return Proxy.newProxyInstance(type.classLoader, arrayOf(type)) { _, _, _ -> null }
        }

        if (type.name.contains("AgpVersion")) {
            try {
                val parseMethod = type.methods.firstOrNull { it.name == "parse" || it.name == "tryParse" }
                val res = parseMethod?.invoke(null, "8.8.0")
                if (res != null) return res
            } catch (_: Exception) {}
        }

        if (type.name.contains("ApiVersion")) {
            try {
                val cons = type.constructors.firstOrNull { it.parameterCount == 1 }
                if (cons != null) return cons.newInstance(35)
            } catch (_: Exception) {}
        }

        if (type.name.contains("Language")) {
            type.enumConstants?.firstOrNull { it.toString().contains("Kotlin", ignoreCase = true) }?.let { return it }
        }

        if (type.name.contains("FormFactor")) {
            type.enumConstants?.firstOrNull { it.toString().contains("Mobile", ignoreCase = true) }?.let { return it }
        }

        val constructors = type.constructors.sortedBy { it.parameterCount }
        for (cons in constructors) {
            try {
                val args = Array(cons.parameterCount) { createDefaultValueForType(cons.parameterTypes[it], rootDir) }
                return cons.newInstance(*args)
            } catch (_: Exception) {}
        }

        return try {
            val unsafeField = Class.forName("sun.misc.Unsafe").getDeclaredField("theUnsafe")
            unsafeField.isAccessible = true
            val unsafe = unsafeField.get(null)
            val allocateMethod = unsafe.javaClass.getMethod("allocateInstance", Class::class.java)
            allocateMethod.invoke(unsafe, type)
        } catch (_: Exception) {
            null
        }
    }

    private fun createMockModuleTemplateData(rootDir: File): ModuleTemplateData {
        val srcOut = File(rootDir, "app/src/main/java/com/example/benchmark")
        val resOut = File(rootDir, "app/src/main/res")
        val manifestOut = File(rootDir, "app/src/main")

        val projConstructors = ProjectTemplateData::class.java.constructors
        val projConstructor = projConstructors.maxByOrNull { it.parameterCount }
            ?: error("No constructor found for ProjectTemplateData")

        val projArgs = Array(projConstructor.parameterCount) { idx ->
            val type = projConstructor.parameterTypes[idx]
            if (type == File::class.java) rootDir else createDefaultValueForType(type, rootDir)
        }
        val projectData = projConstructor.newInstance(*projArgs) as ProjectTemplateData

        val moduleConstructors = ModuleTemplateData::class.java.constructors
        val moduleConstructor = moduleConstructors.maxByOrNull { it.parameterCount }
            ?: error("No constructor found for ModuleTemplateData")

        val moduleArgs = Array(moduleConstructor.parameterCount) { idx ->
            val type = moduleConstructor.parameterTypes[idx]
            when {
                ProjectTemplateData::class.java.isAssignableFrom(type) -> projectData
                type == File::class.java -> when (idx) {
                    1 -> srcOut
                    2 -> resOut
                    3 -> manifestOut
                    else -> rootDir
                }
                else -> createDefaultValueForType(type, rootDir)
            }
        }
        return moduleConstructor.newInstance(*moduleArgs) as ModuleTemplateData
    }

    @Test
    fun testRealGradleBuildBenchmark() {
        println("\n=======================================================")
        println("   REAL GRADLE BUILD PERFORMANCE BENCHMARK (SERIES 3B)  ")
        println("=======================================================")

        val presets = listOf(
            ArchitecturePreset.CleanArchitecture,
            ArchitecturePreset.GoogleModernArchitecture,
            ArchitecturePreset.FeatureApiImplMultiModule
        )

        val executor = StandardMockRecipeExecutor()

        presets.forEach { preset ->
            println("\n-------------------------------------------------------")
            println(" Testing Preset: $preset")
            println("-------------------------------------------------------")

            val projectDir = createTempTestDir("bench_$preset")
            val moduleData = createMockModuleTemplateData(projectDir)

            // 1. Generate project
            executor.cleanArchitectureRecipe(
                moduleData = moduleData,
                appName = "BenchApp",
                packageName = "com.example.benchmark",
                architecturePreset = preset,
                presentationPattern = PresentationPattern.MVI,
                stateHolderType = StateHolderType.StateFlow,
                uiStateStyle = UiStateStyle.SealedHierarchy,
                mviStyle = MviStyle.Compact,
                sideEffectStrategy = SideEffectStrategy.ChannelFlow,
                storageType = StorageType.PreferencesDataStore,
                includeAuthFeature = true,
                networkLibrary = NetworkLibrary.Retrofit
            )

            setupProjectForAutonomousBuild(projectDir)

            // 2. Warmup build (1 run)
            println("Running 1 Warmup build (assembleDebug)...")
            val (warmupExit, warmupOut) = runGradleTask(projectDir, "assembleDebug")
            if (warmupExit != 0) {
                println("Warmup build failed!\nOutput:\n$warmupOut")
            }
            assertEquals("Warmup build must succeed for $preset", 0, warmupExit)

            // 3. Clean Builds (3 control runs)
            println("\nRunning 3 Clean Builds (clean assembleDebug --no-build-cache)...")
            val cleanBuildTimesSec = mutableListOf<Double>()
            repeat(3) { i ->
                val startTime = System.nanoTime()
                val (exitCode, out) = runGradleTask(projectDir, "clean", "assembleDebug", "--no-build-cache")
                val elapsedSec = (System.nanoTime() - startTime) / 1_000_000_000.0

                if (exitCode != 0) {
                    println("Clean build $i failed!\nOutput:\n$out")
                }
                assertEquals("Clean build $i must succeed for $preset", 0, exitCode)
                cleanBuildTimesSec.add(elapsedSec)
            }
            printStats("Clean Build Performance [Preset: $preset]", cleanBuildTimesSec)

            // 4. Incremental Builds (3 control runs)
            println("\nRunning 3 Incremental Builds (assembleDebug with HomeViewModel modification)...")
            val homeVmFile = projectDir.walkTopDown().firstOrNull { it.isFile && it.name == "HomeViewModel.kt" }
                ?: error("HomeViewModel.kt not found in $projectDir")

            val incrementalBuildTimesSec = mutableListOf<Double>()
            repeat(3) { i ->
                homeVmFile.appendText("\n// Benchmark tick $i\nprivate val benchTick$i = $i\n")

                val startTime = System.nanoTime()
                val (exitCode, out) = runGradleTask(projectDir, "assembleDebug")
                val elapsedSec = (System.nanoTime() - startTime) / 1_000_000_000.0

                if (exitCode != 0) {
                    println("Incremental build $i failed!\nOutput:\n$out")
                }
                assertEquals("Incremental build $i must succeed for $preset", 0, exitCode)
                incrementalBuildTimesSec.add(elapsedSec)
            }
            printStats("Incremental Build Performance [Preset: $preset]", incrementalBuildTimesSec)
        }
        println("\n=======================================================\n")
    }

    private fun printStats(title: String, values: List<Double>) {
        val n = values.size
        val mean = values.average()
        val variance = if (n > 1) values.sumOf { (it - mean) * (it - mean) } / (n - 1) else 0.0
        val sd = sqrt(variance)
        val minVal = values.minOrNull() ?: 0.0
        val maxVal = values.maxOrNull() ?: 0.0

        println("\n[$title]")
        println("N (Sample Size): $n")
        println(String.format("Mean: %.3f s", mean))
        println(String.format("Variance (S^2): %.3f", variance))
        println(String.format("Std Dev (SD): %.3f s", sd))
        println(String.format("Min: %.3f s | Max: %.3f s", minVal, maxVal))
        println("Raw Values (s): ${values.map { String.format("%.3f", it) }}")
    }
}

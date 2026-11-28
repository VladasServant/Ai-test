package com.example.generator

import com.android.tools.idea.wizard.template.ModuleTemplateData
import com.android.tools.idea.wizard.template.ProjectTemplateData
import com.android.tools.idea.wizard.template.RecipeExecutor
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File
import java.lang.reflect.Proxy
import kotlin.math.sqrt

class FindReferencesMockRecipeExecutor(
    private val delegate: RecipeExecutor = Proxy.newProxyInstance(
        RecipeExecutor::class.java.classLoader,
        arrayOf(RecipeExecutor::class.java)
    ) { _, _, _ -> null } as RecipeExecutor
) : RecipeExecutor by delegate

class StandardMockRecipeExecutor(
    private val delegate: RecipeExecutor = Proxy.newProxyInstance(
        RecipeExecutor::class.java.classLoader,
        arrayOf(RecipeExecutor::class.java)
    ) { _, method, args ->
        when (method.name) {
            "createDirectory" -> {
                (args?.get(0) as? File)?.mkdirs()
                Unit
            }
            "copy" -> {
                val from = args?.get(0) as? File
                val to = args?.get(1) as? File
                if (from != null && to != null) {
                    from.copyTo(to, overwrite = true)
                }
                Unit
            }
            "save" -> {
                val source = args?.get(0) as? String
                val to = args?.get(1) as? File
                if (source != null && to != null) {
                    to.parentFile?.mkdirs()
                    to.writeText(source)
                }
                Unit
            }
            else -> null
        }
    } as RecipeExecutor
) : RecipeExecutor by delegate

class ThesisExperimentBenchmarkTest {

    private val tempDirsToClean = mutableListOf<File>()

    @Before
    fun setUp() {
        tempDirsToClean.clear()
    }

    @After
    fun tearDown() {
        tempDirsToClean.forEach { dir ->
            if (dir.exists()) {
                dir.deleteRecursively()
            }
        }
    }

    private fun createTempTestDir(prefix: String): File {
        val dir = File.createTempFile("thesis_$prefix", "_dir")
        dir.delete()
        dir.mkdirs()
        tempDirsToClean.add(dir)
        return dir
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
        val srcOut = File(rootDir, "app/src/main/java/com/example/testapp")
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
    fun testFunctionalVerification() {
        println("=== Running Functional Verification Tests ===")

        // 1. Dry-Run Check
        val dryRunDir = createTempTestDir("dryrun")
        val dryRunExecutor = FindReferencesMockRecipeExecutor()
        val dryRunData = createMockModuleTemplateData(dryRunDir)

        dryRunExecutor.cleanArchitectureRecipe(
            moduleData = dryRunData,
            appName = "DryRunApp",
            packageName = "com.example.dryrun",
            architecturePreset = ArchitecturePreset.CleanArchitecture,
            presentationPattern = PresentationPattern.MVI,
            stateHolderType = StateHolderType.StateFlow,
            uiStateStyle = UiStateStyle.SealedHierarchy,
            mviStyle = MviStyle.Compact,
            sideEffectStrategy = SideEffectStrategy.ChannelFlow,
            storageType = StorageType.InMemory,
            includeAuthFeature = true,
            networkLibrary = NetworkLibrary.Retrofit
        )

        val filesInDryRun = dryRunDir.walkTopDown().filter { it.isFile }.toList()
        assertEquals("Dry-run execution must not create any files on disk", 0, filesInDryRun.size)

        // 2. Clean Architecture Preset Verification
        val cleanDir = createTempTestDir("clean_verify")
        val executor = StandardMockRecipeExecutor()
        val cleanData = createMockModuleTemplateData(cleanDir)

        executor.cleanArchitectureRecipe(
            moduleData = cleanData,
            appName = "CleanApp",
            packageName = "com.example.cleanapp",
            architecturePreset = ArchitecturePreset.CleanArchitecture,
            presentationPattern = PresentationPattern.MVI,
            stateHolderType = StateHolderType.StateFlow,
            uiStateStyle = UiStateStyle.SealedHierarchy,
            mviStyle = MviStyle.Compact,
            sideEffectStrategy = SideEffectStrategy.ChannelFlow,
            storageType = StorageType.InMemory,
            includeAuthFeature = true,
            networkLibrary = NetworkLibrary.Retrofit
        )

        assertTrue("CleanArchitecture must generate :core:domain module", File(cleanDir, "core/domain").exists())
        assertTrue("CleanArchitecture must generate UseCases", File(cleanDir, "core/domain/src/main/java/com/example/cleanapp/core/domain/GetCounterUseCase.kt").exists())

        // 3. Google Modern Architecture Preset Verification
        val modernDir = createTempTestDir("modern_verify")
        val modernData = createMockModuleTemplateData(modernDir)

        executor.cleanArchitectureRecipe(
            moduleData = modernData,
            appName = "ModernApp",
            packageName = "com.example.modernapp",
            architecturePreset = ArchitecturePreset.GoogleModernArchitecture,
            presentationPattern = PresentationPattern.MVI,
            stateHolderType = StateHolderType.StateFlow,
            uiStateStyle = UiStateStyle.SealedHierarchy,
            mviStyle = MviStyle.Compact,
            sideEffectStrategy = SideEffectStrategy.ChannelFlow,
            storageType = StorageType.InMemory,
            includeAuthFeature = true,
            networkLibrary = NetworkLibrary.Retrofit
        )

        assertFalse("GoogleModernArchitecture must skip :core:domain module", File(modernDir, "core/domain").exists())
        assertTrue("GoogleModernArchitecture generates repository in :core:data", File(modernDir, "core/data/src/main/java/com/example/modernapp/core/data/CounterRepository.kt").exists())

        // 4. Feature API/Impl Multi-Module Verification
        val splitDir = createTempTestDir("split_verify")
        val splitData = createMockModuleTemplateData(splitDir)

        executor.cleanArchitectureRecipe(
            moduleData = splitData,
            appName = "SplitApp",
            packageName = "com.example.splitapp",
            architecturePreset = ArchitecturePreset.FeatureApiImplMultiModule,
            presentationPattern = PresentationPattern.MVI,
            stateHolderType = StateHolderType.StateFlow,
            uiStateStyle = UiStateStyle.SealedHierarchy,
            mviStyle = MviStyle.Compact,
            sideEffectStrategy = SideEffectStrategy.ChannelFlow,
            storageType = StorageType.InMemory,
            includeAuthFeature = true,
            networkLibrary = NetworkLibrary.Retrofit
        )

        assertTrue("FeatureApiImplMultiModule must generate :feature:home:api", File(splitDir, "feature/home/api").exists())
        assertTrue("FeatureApiImplMultiModule must generate :feature:home:impl", File(splitDir, "feature/home/impl").exists())

        println("✓ All Functional Verification Tests PASSED successfully!")
    }

    @Test
    fun testThesisExperimentBenchmarkAndMetrics() {
        println("\n=======================================================")
        println("   MASTER'S THESIS STATISTICAL BENCHMARK & METRICS     ")
        println("=======================================================")

        // Environment Parameters
        println("\n--- Environment Configuration ---")
        println("OS Name: ${System.getProperty("os.name")} ${System.getProperty("os.version")}")
        println("Java/JBR Version: ${System.getProperty("java.version")} (${System.getProperty("java.vendor")})")
        println("Available CPU Cores: ${Runtime.getRuntime().availableProcessors()}")
        println("JVM Max Memory: ${Runtime.getRuntime().maxMemory() / (1024 * 1024)} MB")

        val executor = StandardMockRecipeExecutor()

        // -------------------------------------------------------------
        // SERIES 1: Full Project Generation Benchmark
        // -------------------------------------------------------------
        println("\n--- SERIES 1: Full Project Generation Benchmark ---")
        val presetsToBenchmark = listOf(
            ArchitecturePreset.CleanArchitecture,
            ArchitecturePreset.GoogleModernArchitecture,
            ArchitecturePreset.FeatureApiImplMultiModule
        )

        val series1Results = mutableMapOf<ArchitecturePreset, List<Double>>()
        val generatedPresetDirs = mutableMapOf<ArchitecturePreset, File>()

        presetsToBenchmark.forEach { preset ->
            // Warmup (2 runs)
            repeat(2) {
                val warmupDir = createTempTestDir("warmup_$preset")
                val data = createMockModuleTemplateData(warmupDir)
                executor.cleanArchitectureRecipe(
                    moduleData = data,
                    appName = "WarmupApp",
                    packageName = "com.example.warmup",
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
            }

            // Control Runs (10 runs)
            val timesMs = mutableListOf<Double>()
            var lastDir: File? = null
            repeat(10) { i ->
                val runDir = createTempTestDir("s1_${preset}_run$i")
                lastDir = runDir
                val data = createMockModuleTemplateData(runDir)

                val startTime = System.nanoTime()
                executor.cleanArchitectureRecipe(
                    moduleData = data,
                    appName = "BenchmarkApp",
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
                val elapsedMs = (System.nanoTime() - startTime) / 1_000_000.0
                timesMs.add(elapsedMs)
            }
            series1Results[preset] = timesMs
            if (lastDir != null) {
                generatedPresetDirs[preset] = lastDir!!
            }

            printStats("Series 1 Generation [Preset: $preset]", timesMs)
        }

        // -------------------------------------------------------------
        // SERIES 2: Adding New Feature Module Benchmark
        // -------------------------------------------------------------
        println("\n--- SERIES 2: Adding New Feature Module Benchmark ---")
        val baseAppDir = createTempTestDir("s2_base_app")
        val baseData = createMockModuleTemplateData(baseAppDir)
        executor.cleanArchitectureRecipe(
            moduleData = baseData,
            appName = "BaseApp",
            packageName = "com.example.baseapp",
            architecturePreset = ArchitecturePreset.CleanArchitecture,
            presentationPattern = PresentationPattern.MVI,
            stateHolderType = StateHolderType.StateFlow,
            uiStateStyle = UiStateStyle.SealedHierarchy,
            mviStyle = MviStyle.Compact,
            sideEffectStrategy = SideEffectStrategy.ChannelFlow,
            storageType = StorageType.InMemory,
            includeAuthFeature = true,
            networkLibrary = NetworkLibrary.Retrofit
        )

        val series2TimesMs = mutableListOf<Double>()
        repeat(10) { i ->
            val featureName = "Feature$i"
            val startTime = System.nanoTime()
            executor.featureModuleRecipe(
                moduleData = baseData,
                featureName = featureName,
                packageName = "com.example.baseapp",
                presentationPattern = PresentationPattern.MVI,
                stateHolderType = StateHolderType.StateFlow,
                uiStateStyle = UiStateStyle.SealedHierarchy,
                mviStyle = MviStyle.Compact,
                sideEffectStrategy = SideEffectStrategy.ChannelFlow,
                architecturePreset = ArchitecturePreset.CleanArchitecture
            )
            val elapsedMs = (System.nanoTime() - startTime) / 1_000_000.0
            series2TimesMs.add(elapsedMs)
        }
        printStats("Series 2 Feature Addition [10 Runs]", series2TimesMs)

        // -------------------------------------------------------------
        // SERIES 3A: Structural Metrics Calculation
        // -------------------------------------------------------------
        println("\n--- SERIES 3A: Structural Metrics Comparison ---")
        println(String.format("%-32s | %-14s | %-14s | %-12s", "Architecture Preset", "Gradle Modules", "Source Files", "Total LOC"))
        println("-".repeat(80))

        generatedPresetDirs.forEach { (preset, dir) ->
            val metrics = computeStructuralMetrics(dir)
            println(String.format("%-32s | %-14d | %-14d | %-12d", preset.name, metrics.modulesCount, metrics.filesCount, metrics.totalLoc))
        }
        println("=======================================================\n")
    }

    private data class StructuralMetrics(
        val modulesCount: Int,
        val filesCount: Int,
        val totalLoc: Long
    )

    private fun computeStructuralMetrics(projectDir: File): StructuralMetrics {
        val validExtensions = setOf("kt", "kts", "xml", "toml")
        var filesCount = 0
        var totalLoc = 0L

        projectDir.walkTopDown().forEach { file ->
            val path = file.path
            if (file.isFile &&
                !path.contains("${File.separator}build${File.separator}") &&
                !path.contains("${File.separator}.gradle${File.separator}") &&
                !path.contains("${File.separator}.git${File.separator}")
            ) {
                val ext = file.extension.lowercase()
                if (ext in validExtensions) {
                    filesCount++
                    totalLoc += file.readLines().size
                }
            }
        }

        val settingsFile = File(projectDir, "settings.gradle.kts")
        val modulesCount = if (settingsFile.exists()) {
            settingsFile.readLines().count { it.trim().startsWith("include(") }
        } else {
            0
        }

        return StructuralMetrics(modulesCount, filesCount, totalLoc)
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
        println(String.format("Mean: %.3f ms", mean))
        println(String.format("Variance (S^2): %.3f", variance))
        println(String.format("Std Dev (SD): %.3f ms", sd))
        println(String.format("Min: %.3f ms | Max: %.3f ms", minVal, maxVal))
        println("Raw Values (ms): ${values.map { String.format("%.3f", it) }}")
    }
}

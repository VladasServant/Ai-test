package com.example.generator.templates

import com.example.generator.ArchitecturePreset
import com.example.generator.NetworkLibrary

fun generateCoreBuildGradle(
    moduleName: String, 
    packageName: String, 
    networkLibrary: NetworkLibrary = NetworkLibrary.Retrofit,
    architecturePreset: ArchitecturePreset = ArchitecturePreset.CleanArchitecture
) = """
${when (moduleName) {
    "common" -> """
plugins {
    alias(libs.plugins.kotlin.jvm)
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(libs.coroutines.core)
}
"""
    "domain" -> """
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.jvm)
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(project(":core:common"))
    implementation(libs.coroutines.core)
    implementation("javax.inject:javax.inject:1")
}
"""
    "designsystem" -> """
plugins {
    id("mastersfinalwork.android.library")
    id("mastersfinalwork.android.compose")
}

android {
    namespace = "$packageName.core.$moduleName"
}

dependencies {
    // UI components and theming
}
"""
    "database" -> """
plugins {
    id("mastersfinalwork.android.library")
    id("mastersfinalwork.android.hilt")
    alias(libs.plugins.ksp)
}

android {
    namespace = "$packageName.core.$moduleName"
}

dependencies {
    implementation(project(":core:common"))

    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)
}
"""
    "network" -> """
plugins {
    id("mastersfinalwork.android.library")
    id("mastersfinalwork.android.hilt")
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "$packageName.core.$moduleName"
}

dependencies {
    implementation(project(":core:common"))

${if (networkLibrary == NetworkLibrary.Retrofit) """
    implementation(libs.retrofit.core)
    implementation(libs.retrofit.kotlin.serialization)
    implementation(libs.okhttp.logging)
    implementation(libs.kotlinx.serialization.json)
""" else """
    implementation(libs.ktor.client.core)
    implementation(libs.ktor.client.android)
    implementation(libs.ktor.client.content.negotiation)
    implementation(libs.ktor.serialization.kotlinx.json)
    implementation(libs.ktor.client.logging)
"""}
}
"""
    "data" -> """
plugins {
    id("mastersfinalwork.android.library")
    id("mastersfinalwork.android.hilt")
}

android {
    namespace = "$packageName.core.$moduleName"
}

dependencies {
    implementation(project(":core:common"))
    ${if (architecturePreset != ArchitecturePreset.GoogleModernArchitecture) "implementation(project(\":core:domain\"))" else ""}
    implementation(project(":core:network"))
    implementation(project(":core:database"))
}
"""
    else -> ""
}}
"""

fun generateFeatureBuildGradle(featureName: String, packageName: String) = """
plugins {
    id("mastersfinalwork.android.feature")
}

android {
    namespace = "$packageName.feature.$featureName"
}

dependencies {
    ${if (featureName.endsWith(".impl")) "api(project(\":feature:${featureName.removeSuffix(".impl")}:api\"))" else ""}
}
"""

fun generateResultClass(packageName: String) = """
package $packageName.core.common

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart

sealed interface Result<out T> {
    data class Success<T>(val data: T) : Result<T>
    data class Error(val exception: Throwable) : Result<Nothing>
    data object Loading : Result<Nothing>
}

fun <T> Flow<T>.asResult(): Flow<Result<T>> {
    return this
        .map<T, Result<T>> { Result.Success(it) }
        .onStart { emit(Result.Loading) }
        .catch { emit(Result.Error(it)) }
}
"""

fun generateDesignSystemType(packageName: String) = """
package $packageName.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Typography = Typography(
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    )
)
"""

fun generateDesignSystemTheme(packageName: String) = """
package $packageName.core.designsystem.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme()
private val LightColorScheme = lightColorScheme()

@Composable
fun AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
"""

fun generateUserSession(packageName: String, domainPackage: String = "$packageName.core.domain") = """
package $domainPackage

data class UserSession(
    val email: String,
    val isAuthenticated: Boolean
)
"""

fun generateCounterRepository(packageName: String, domainPackage: String = "$packageName.core.domain") = """
package $domainPackage

import kotlinx.coroutines.flow.Flow

interface CounterRepository {
    fun getCounter(): Flow<Int>
    suspend fun increment()
    suspend fun reset()
}
"""

fun generateAuthRepository(packageName: String, domainPackage: String = "$packageName.core.domain") = """
package $domainPackage

import $packageName.core.common.Result

interface AuthRepository {
    suspend fun login(email: String): Result<UserSession>
    suspend fun logout()
}
"""

fun generateGetCounterUseCase(packageName: String) = """
package $packageName.core.domain

import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetCounterUseCase @Inject constructor(
    private val counterRepository: CounterRepository
) {
    operator fun invoke(): Flow<Int> = counterRepository.getCounter()
}
"""

fun generateIncrementCounterUseCase(packageName: String) = """
package $packageName.core.domain

import javax.inject.Inject

class IncrementCounterUseCase @Inject constructor(
    private val counterRepository: CounterRepository
) {
    suspend operator fun invoke() = counterRepository.increment()
}
"""

fun generateResetCounterUseCase(packageName: String) = """
package $packageName.core.domain

import javax.inject.Inject

class ResetCounterUseCase @Inject constructor(
    private val counterRepository: CounterRepository
) {
    suspend operator fun invoke() = counterRepository.reset()
}
"""

fun generateLoginUseCase(packageName: String) = """
package $packageName.core.domain

import $packageName.core.common.Result
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String): Result<UserSession> {
        if (email.isBlank() || !email.contains("@")) {
            return Result.Error(IllegalArgumentException("Invalid email address"))
        }
        return authRepository.login(email)
    }
}
"""

fun generateCounterEntity(packageName: String) = """
package $packageName.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "counters")
data class CounterEntity(
    @PrimaryKey val id: Int = 1,
    val value: Int
)
"""

fun generateCounterDao(packageName: String) = """
package $packageName.core.database

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface CounterDao {
    @Query("SELECT * FROM counters WHERE id = 1")
    fun getCounter(): Flow<CounterEntity?>

    @Upsert
    suspend fun upsertCounter(counter: CounterEntity)

    @Query("DELETE FROM counters")
    suspend fun clear()
}
"""

fun generateAppDatabase(packageName: String) = """
package $packageName.core.database

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [CounterEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun counterDao(): CounterDao
}
"""

fun generateDatabaseModule(packageName: String) = """
package $packageName.core.database

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "app_database.db"
        ).build()
    }

    @Provides
    fun provideCounterDao(database: AppDatabase): CounterDao {
        return database.counterDao()
    }
}
"""

fun generateAuthResponseDto(packageName: String) = """
package $packageName.core.network

import kotlinx.serialization.Serializable

@Serializable
data class AuthResponseDto(
    val email: String,
    val token: String
)
"""

fun generateAuthApiService(packageName: String, networkLibrary: NetworkLibrary = NetworkLibrary.Retrofit) = if (networkLibrary == NetworkLibrary.Retrofit) """
package $packageName.core.network

import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApiService {
    @POST("auth/login")
    suspend fun login(@Body body: Map<String, String>): AuthResponseDto
}
""" else """
package $packageName.core.network

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

interface AuthApiService {
    suspend fun login(body: Map<String, String>): AuthResponseDto
}

class KtorAuthApiService(
    private val client: HttpClient
) : AuthApiService {
    override suspend fun login(body: Map<String, String>): AuthResponseDto {
        return client.post("https://api.example.com/auth/login") {
            contentType(ContentType.Application.Json)
            setBody(body)
        }.body()
    }
}
"""

fun generateNetworkModule(packageName: String, networkLibrary: NetworkLibrary) = if (networkLibrary == NetworkLibrary.Retrofit) """
package $packageName.core.network

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient, json: Json): Retrofit {
        val contentType = "application/json".toMediaType()
        return Retrofit.Builder()
            .baseUrl("https://api.example.com/")
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
    }

    @Provides
    @Singleton
    fun provideAuthApiService(retrofit: Retrofit): AuthApiService {
        return retrofit.create(AuthApiService::class.java)
    }
}
""" else """
package $packageName.core.network

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideKtorClient(): HttpClient {
        return HttpClient(Android) {
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    coerceInputValues = true
                })
            }
            install(Logging) {
                level = LogLevel.BODY
            }
        }
    }

    @Provides
    @Singleton
    fun provideAuthApiService(client: HttpClient): AuthApiService {
        return KtorAuthApiService(client)
    }
}
"""

fun generateCounterRepositoryImpl(packageName: String, domainPackage: String = "$packageName.core.domain") = """
package $packageName.core.data

import $packageName.core.database.CounterDao
import $packageName.core.database.CounterEntity
import $domainPackage.CounterRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class CounterRepositoryImpl @Inject constructor(
    private val counterDao: CounterDao
) : CounterRepository {

    override fun getCounter(): Flow<Int> {
        return counterDao.getCounter().map { it?.value ?: 0 }
    }

    override suspend fun increment() {
        val current = counterDao.getCounter().firstOrNull()?.value ?: 0
        counterDao.upsertCounter(CounterEntity(id = 1, value = current + 1))
    }

    override suspend fun reset() {
        counterDao.upsertCounter(CounterEntity(id = 1, value = 0))
    }
}
"""

fun generateAuthRepositoryImpl(
    packageName: String, 
    networkLibrary: NetworkLibrary, 
    domainPackage: String = "$packageName.core.domain"
) = """
package $packageName.core.data

import $packageName.core.common.Result
import $domainPackage.AuthRepository
import $domainPackage.UserSession
import $packageName.core.network.AuthApiService
import kotlinx.coroutines.delay
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val authApiService: AuthApiService
) : AuthRepository {

    override suspend fun login(email: String): Result<UserSession> {
        return try {
            delay(500)
            Result.Success(UserSession(email = email, isAuthenticated = true))
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    override suspend fun logout() {
        delay(300)
    }
}
"""

fun generateDataModule(
    packageName: String, 
    domainPackage: String = "$packageName.core.domain",
    includeAuthFeature: Boolean = true
) = """
package $packageName.core.data

${if (includeAuthFeature) "import $domainPackage.AuthRepository" else ""}
import $domainPackage.CounterRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    @Singleton
    abstract fun bindCounterRepository(
        impl: CounterRepositoryImpl
    ): CounterRepository
${if (includeAuthFeature) """
    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        impl: AuthRepositoryImpl
    ): AuthRepository""" else ""}
}
"""

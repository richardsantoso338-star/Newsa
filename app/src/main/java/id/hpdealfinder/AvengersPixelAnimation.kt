// AvengersPixelAnimation.kt
package id.hpdealfinder

import android.content.Context
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import id.hpdealfinder.pixelengine.data.CharacterCatalog
import id.hpdealfinder.pixelengine.engine.*
import id.hpdealfinder.pixelworlds.core.model.EffectDefinition
import id.hpdealfinder.pixelworlds.core.model.EffectKnobs
import id.hpdealfinder.pixelworlds.core.model.Pivot
import id.hpdealfinder.pixelworlds.core.model.VfxLayer
import id.hpdealfinder.pixelworlds.core.vfx.ParticlePool
import id.hpdealfinder.pixelworlds.core.vfx.ParticleSystem
import kotlinx.coroutines.delay
import kotlin.random.Random

/**
 * Cinematic screen that plays three key scenes:
 * 1. Doctor Strange sees 14,000,605 futures.
 * 2. Doctor Strange raises one finger.
 * 3. Tony Stark sacrifices himself with the Infinity Gauntlet.
 */
@Composable
fun AvengersCinematicScreen(
    modifier: Modifier = Modifier,
    onComplete: () -> Unit
) {
    val context = LocalContext.current
    val characters = CharacterCatalog.characters
    val states = remember { characters.map { CharacterAnimState(it) } }

    // Load atlas images
    var bundle by remember { mutableStateOf<AtlasBundle?>(null) }
    LaunchedEffect(Unit) {
        bundle = AtlasLoader.loadAll(context, CharacterCatalog.atlasKeys)
    }

    // Particle system
    val particleSystem = remember { ParticleSystem(ParticlePool(128)) }

    // Overlay text state
    var textOverlay by remember { mutableStateOf<String?>(null) }
    var textAlpha by remember { mutableStateOf(0f) }
    val animatedTextAlpha by animateFloatAsState(targetValue = textAlpha, label = "textAlpha")

    // Scene clock to drive animations and particles
    var running by remember { mutableStateOf(false) }
    LaunchedEffect(bundle) {
        if (bundle?.isUsable == true) {
            running = true
        }
    }

    SceneClock(
        states = states,
        running = running,
        targetFps = 24,
        onTick = { dtMs ->
            particleSystem.tick(dtMs.toInt().coerceIn(1, 50))
        }
    )

    // Cinematic timeline
    LaunchedEffect(bundle) {
        if (bundle?.isUsable != true) return@LaunchedEffect

        // Wait a moment for everything to settle
        delay(500)

        // -------------------- Scene 1: Doctor Strange sees futures --------------------
        val drStrangeIdx = 2 // character list: 0=War Machine, 1=Falcon, 2=Dr. Strange
        val ironManIdx = 10  // second Iron Man (the one that snaps)
        val drStrange = states[drStrangeIdx]

        // Activate Time Stone - play Ultimate animation
        drStrange.play(AnimType.ULTIMATE, force = true)
        // Spawn green time particles
        val timeStoneEffect = createTimeStoneEffect()
        particleSystem.spawn(
            timeStoneEffect,
            originX = characters[drStrangeIdx].anchor.x.toFloat(),
            originY = characters[drStrangeIdx].anchor.y.toFloat(),
            quality = "HIGH"
        )
        delay(1800)

        // Rapid glimpses of possible futures: random characters perform attacks with green particles
        repeat(12) { i ->
            val idx = Random.nextInt(characters.size)
            val charState = states[idx]
            charState.play(AnimType.ATTACK, force = true)
            particleSystem.spawn(
                timeStoneEffect,
                originX = characters[idx].anchor.x.toFloat(),
                originY = characters[idx].anchor.y.toFloat(),
                quality = "MEDIUM"
            )
            delay(150)
        }

        // Show the number 14,000,605
        textOverlay = "14,000,605"
        textAlpha = 1f
        delay(2500)
        textAlpha = 0f
        delay(500)

        // -------------------- Scene 2: One finger gesture --------------------
        // Doctor Strange plays a special animation (interpreted as raising finger)
        drStrange.play(AnimType.SPECIAL, force = true)
        // Small burst of green particles from his hand
        particleSystem.spawn(
            timeStoneEffect,
            originX = characters[drStrangeIdx].anchor.x.toFloat() + 20,
            originY = characters[drStrangeIdx].anchor.y.toFloat() - 30,
            quality = "LOW"
        )
        delay(1200)
        textOverlay = "1"
        textAlpha = 1f
        delay(1500)
        textAlpha = 0f
        delay(800)

        // -------------------- Scene 3: Tony Stark's sacrifice --------------------
        val tony = states[ironManIdx]
        // Tony activates the Nano Gauntlet - play Ultimate animation
        tony.play(AnimType.ULTIMATE, force = true)
        // Massive multi‑colored snap effect
        val snapEffect = createSnapEffect()
        particleSystem.spawn(
            snapEffect,
            originX = characters[ironManIdx].anchor.x.toFloat(),
            originY = characters[ironManIdx].anchor.y.toFloat(),
            quality = "HIGH"
        )
        delay(1000)

        // "I AM IRON MAN" text
        textOverlay = "I AM IRON MAN"
        textAlpha = 1f
        delay(2000)

        // Dust disintegration effect (grey particles)
        val dustEffect = createDustEffect()
        // Spawn dust from all enemies (here approximated around the scene)
        repeat(5) {
            particleSystem.spawn(
                dustEffect,
                originX = characters[ironManIdx].anchor.x.toFloat() + Random.nextFloat() * 100 - 50,
                originY = characters[ironManIdx].anchor.y.toFloat() + Random.nextFloat() * 100 - 50,
                quality = "MEDIUM"
            )
        }
        delay(1500)

        // Fade out text
        textAlpha = 0f
        delay(1000)

        // Finish
        onComplete()
    }

    // Main UI
    Box(modifier = modifier.fillMaxSize()) {
        if (bundle?.isUsable == true) {
            // Draw the 13 characters
            SpriteScene(
                states = states,
                atlases = bundle!!.atlases,
                sceneSize = CharacterCatalog.SCENE,
                modifier = Modifier.fillMaxSize(),
                showAnchors = false
            )
        }

        // Particle overlay
        Canvas(modifier = Modifier.fillMaxSize()) {
            val scale = integerScaleFor(size.width, size.height, CharacterCatalog.SCENE)
            val sceneW = CharacterCatalog.SCENE.width * scale
            val sceneH = CharacterCatalog.SCENE.height * scale
            val originX = (size.width - sceneW) / 2
            val originY = (size.height - sceneH) / 2

            particleSystem.pool.forEachActive { p ->
                val life = 1f - p.ageMs.toFloat() / p.lifeMs.coerceAtLeast(1)
                val x = originX + p.x * scale
                val y = originY + p.y * scale
                val sizePx = p.size * scale
                drawRect(
                    color = Color(p.color).copy(alpha = life),
                    topLeft = Offset(x - sizePx / 2, y - sizePx / 2),
                    size = Size(sizePx, sizePx)
                )
            }
        }

        // Text overlay
        textOverlay?.let { text ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = animatedTextAlpha }
            ) {
                Text(
                    text = text,
                    style = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 36.sp,
                        color = Color.White
                    ),
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}

// ---------- Custom effect definitions ----------

private fun createTimeStoneEffect(): EffectDefinition {
    return EffectDefinition(
        id = "time_stone",
        frameCount = 1,
        frameDurationsMs = intArrayOf(100),
        loop = true,
        pivot = Pivot(8, 8),
        layers = listOf(VfxLayer.SPARK, VfxLayer.GLOW),
        seed = Random.nextLong(),
        palette = intArrayOf(
            0xFF00FF00.toInt(), // bright green
            0xFF00AA00.toInt(), // medium green
            0xFF008800.toInt()  // dark green
        ),
        densityBase = 40,
        beats = null,
        impactFrame = 0,
        environmentEventId = null,
        params = emptyMap(),
        knobs = EffectKnobs(
            brightness = 1.0f,
            particleDensity = 1.0f,
            hitStop = 0.0f,
            screenShake = 0.0f,
            flash = 0.0f,
            pacingContrast = 1.0f,
            dither = false,
            outline = false
        )
    )
}

private fun createSnapEffect(): EffectDefinition {
    return EffectDefinition(
        id = "infinity_snap",
        frameCount = 1,
        frameDurationsMs = intArrayOf(100),
        loop = false,
        pivot = Pivot(8, 8),
        layers = listOf(VfxLayer.SPARK, VfxLayer.DEBRIS, VfxLayer.SHOCKWAVE),
        seed = Random.nextLong(),
        palette = intArrayOf(
            0xFFFF0000.toInt(), // red
            0xFF00FF00.toInt(), // green
            0xFF0000FF.toInt(), // blue
            0xFFFFFF00.toInt(), // yellow
            0xFFFF00FF.toInt(), // magenta
            0xFF00FFFF.toInt()  // cyan
        ),
        densityBase = 80,
        beats = null,
        impactFrame = 0,
        environmentEventId = null,
        params = emptyMap(),
        knobs = EffectKnobs(
            brightness = 1.0f,
            particleDensity = 1.0f,
            hitStop = 0.5f,
            screenShake = 0.8f,
            flash = 0.7f,
            pacingContrast = 1.0f,
            dither = false,
            outline = false
        )
    )
}

private fun createDustEffect(): EffectDefinition {
    return EffectDefinition(
        id = "dust",
        frameCount = 1,
        frameDurationsMs = intArrayOf(100),
        loop = false,
        pivot = Pivot(8, 8),
        layers = listOf(VfxLayer.DUST, VfxLayer.TRAIL),
        seed = Random.nextLong(),
        palette = intArrayOf(
            0xFFAAAAAA.toInt(),
            0xFF888888.toInt(),
            0xFF666666.toInt()
        ),
        densityBase = 30,
        beats = null,
        impactFrame = 0,
        environmentEventId = null,
        params = emptyMap(),
        knobs = EffectKnobs(
            brightness = 1.0f,
            particleDensity = 1.0f,
            hitStop = 0.0f,
            screenShake = 0.0f,
            flash = 0.0f,
            pacingContrast = 1.0f,
            dither = false,
            outline = false
        )
    )
}

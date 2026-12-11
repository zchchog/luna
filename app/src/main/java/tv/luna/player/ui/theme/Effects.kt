package tv.luna.player.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlin.math.sin
import kotlin.random.Random

private class Flake(val x: Float, val y: Float, val r: Float, val speed: Float, val sway: Float, val phase: Float, val alpha: Float)

/** Gentle falling snow for Christmas: small, slow, soft, and thinning out towards the bottom of the screen. */
@Composable
fun Snowfall(modifier: Modifier) {
    val flakes = remember {
        val rnd = Random(25)
        List(90) {
            Flake(rnd.nextFloat(), rnd.nextFloat(), 1f + rnd.nextFloat() * 1.6f, .004f + rnd.nextFloat() * .006f,
                3f + rnd.nextFloat() * 5f, rnd.nextFloat() * 6.28f, .3f + rnd.nextFloat() * .4f)
        }
    }
    var ms by remember { mutableStateOf(0L) }
    // About 20 updates a second is plenty for snow this slow, and much lighter than every frame.
    LaunchedEffect(Unit) { val start = withFrameMillis { it }; while (true) { kotlinx.coroutines.delay(50); withFrameMillis { ms = it - start } } }
    Canvas(modifier) {
        val t = ms / 1000f
        flakes.forEach { f ->
            val y = ((f.y + t * f.speed) % 1f) * size.height
            val x = f.x * size.width + sin(t * .15f + f.phase) * f.sway * density
            val fade = 1f - (y / size.height) * .7f
            drawCircle(Color.White.copy(alpha = f.alpha * fade), radius = f.r * density, center = Offset(x, y))
        }
    }
}

private class Spark(val x: Float, val y: Float, val r: Float, val rate: Float, val phase: Float, val warm: Float)

/** Twinkling gold stars for New Year: each one swells and fades on its own beat, and there is always a few catching the light. */
@Composable
fun Sparkles(modifier: Modifier) {
    val sparks = remember {
        val rnd = Random(31)
        List(44) { Spark(rnd.nextFloat(), rnd.nextFloat(), 4f + rnd.nextFloat() * 8f, .5f + rnd.nextFloat() * 1.1f, rnd.nextFloat() * 6.28f, rnd.nextFloat()) }
    }
    var ms by remember { mutableStateOf(0L) }
    LaunchedEffect(Unit) { val start = withFrameMillis { it }; while (true) { kotlinx.coroutines.delay(60); withFrameMillis { ms = it - start } } }
    Canvas(modifier) {
        val t = ms / 1000f
        sparks.forEach { s ->
            val beat = (sin(t * s.rate + s.phase) + 1f) / 2f
            val a = beat * beat // dim most of the time, with a bright moment
            if (a < .03f) return@forEach
            val c = Offset(s.x * size.width, s.y * size.height)
            val colour = if (s.warm > .35f) Color(0xFFFFE08A) else Color.White
            val r = s.r * density * (.5f + .7f * a)
            // A soft glow that fades to nothing (a flat disc looked like a grey blob).
            drawCircle(androidx.compose.ui.graphics.Brush.radialGradient(listOf(colour.copy(alpha = a * .4f), Color.Transparent), center = c, radius = r * 2.2f), radius = r * 2.2f, center = c)
            star(c, r, colour.copy(alpha = a * .95f))
        }
    }
}

/** A four-pointed star. */
private fun DrawScope.star(c: Offset, r: Float, colour: Color) {
    val n = r * .16f
    val p = Path().apply {
        moveTo(c.x, c.y - r); lineTo(c.x + n, c.y - n); lineTo(c.x + r, c.y); lineTo(c.x + n, c.y + n)
        lineTo(c.x, c.y + r); lineTo(c.x - n, c.y + n); lineTo(c.x - r, c.y); lineTo(c.x - n, c.y - n); close()
    }
    drawPath(p, colour)
}

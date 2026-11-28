package at.petrak.hexcasting.client.gui

import at.petrak.hexcasting.api.casting.eval.ExecutionClientView
import at.petrak.hexcasting.api.casting.eval.ResolvedPattern
import at.petrak.hexcasting.api.casting.eval.ResolvedPatternType
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.math.HexAngle
import at.petrak.hexcasting.api.casting.math.HexCoord
import at.petrak.hexcasting.api.casting.math.HexDir
import at.petrak.hexcasting.api.casting.math.HexPattern
import at.petrak.hexcasting.api.casting.math.HexSignature
import at.petrak.hexcasting.api.mod.HexConfig
import at.petrak.hexcasting.api.mod.HexTags
import at.petrak.hexcasting.api.utils.asTranslatedComponent
import at.petrak.hexcasting.client.ClientTickCounter
import at.petrak.hexcasting.client.sound.GridSoundInstance
import at.petrak.hexcasting.common.lib.HexAttributes
import at.petrak.hexcasting.common.lib.HexSounds
import at.petrak.hexcasting.common.lib.hex.HexActions
import at.petrak.hexcasting.common.msgs.MsgNewSpellPatternC2S
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.input.MouseButtonEvent
import net.neoforged.neoforge.client.network.ClientPacketDistributor
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.resources.sounds.SimpleSoundInstance
import net.minecraft.client.resources.sounds.SoundInstance
import net.minecraft.sounds.SoundSource
import net.minecraft.util.FormattedCharSequence
import net.minecraft.util.Mth
import net.minecraft.world.InteractionHand
import net.minecraft.world.phys.Vec2
import kotlin.math.*

// TODO winfy: fix this class to use ExecutionClientView
class GuiSpellcasting constructor(
    private val handOpenedWith: InteractionHand,
    private var patterns: MutableList<ResolvedPattern>,
    private var cachedStack: List<Iota>,
    private var cachedRavenmind: Iota?,
    private var parenCount: Int,
) : Screen("gui.hexcasting.spellcasting".asTranslatedComponent) {
    private var stackDescs: List<FormattedCharSequence> = listOf()
    private var parenDescs: List<FormattedCharSequence> = listOf()
    private var ravenmind: FormattedCharSequence? = null

    private var drawState: PatternDrawState = PatternDrawState.BetweenPatterns
    private val usedSpots: MutableSet<HexCoord> = HashSet()

    private var ambianceSoundInstance: GridSoundInstance? = null

    private val randSrc = SoundInstance.createUnseededRandom()

    init {
        for ((pattern, origin) in patterns) {
            this.usedSpots.addAll(pattern.positions(origin))
        }
        this.calculateIotaDisplays()
    }

    fun recvServerUpdate(info: ExecutionClientView, index: Int) {
        if (info.isStackClear) {
            Minecraft.getInstance().gui.setScreen(null)
            return
        }

        // TODO this is the kinda hacky bit
        if (info.resolutionType == ResolvedPatternType.UNDONE) {
            // find the last undo-able pattern and set its coloring to UNDONE
            this.patterns.reversed().drop(1).firstOrNull { canBeUndone(it) }?.let { it.type = ResolvedPatternType.UNDONE }
            // use the normal EVALUATED coloring for the Evanition that was just drawn
            this.patterns.getOrNull(index)?.let { it.type = ResolvedPatternType.EVALUATED }
        } else this.patterns.getOrNull(index)?.let {
                it.type = info.resolutionType
            }

        this.cachedStack = info.stackDescs
        this.cachedRavenmind = info.ravenmind
        this.calculateIotaDisplays()
    }

    fun canBeUndone(resolvedPat: ResolvedPattern): Boolean {
        return when (resolvedPat.type) {
            // standard escaped patterns can always be undone
            ResolvedPatternType.ESCAPED -> true
            // everything else cannot be undone, with three exceptions:
            // - unescaped Introspection and Meditation can be undone if there's nothing else left to undo
            // - Interjection can always be undone (undoing its inserted iota) despite using the EVALUATED coloring
            ResolvedPatternType.EVALUATED -> {
                resolvedPat.pattern.signature == HexActions.OPEN_PAREN.value().prototype.signature ||
                resolvedPat.pattern.signature == HexActions.OPEN_N_PARENS.value().prototype.signature ||
                resolvedPat.pattern.signature == HexActions.READ_INTO_PARENS.value().prototype.signature
            }
            else -> false
        }
    }

    fun calculateIotaDisplays() {
        val mc = Minecraft.getInstance()
        val width = (this.width * LHS_IOTAS_ALLOCATION).toInt()
        this.stackDescs =
            this.cachedStack.map { at.petrak.hexcasting.api.client.IotaClientDisplay.displayWithMaxWidth(it, width, mc.font) }
                .asReversed()
//        this.parenDescs = if (this.cachedParens.isNotEmpty())
//            this.cachedParens.flatMap { HexIotaTypes.getDisplayWithMaxWidth(it, width, mc.font) }
//        else if (this.parenCount > 0)
//            listOf("...".gold.visualOrderText)
//        else
//            emptyList()
        this.parenDescs = emptyList()
        this.ravenmind = this.cachedRavenmind?.let { at.petrak.hexcasting.api.client.IotaClientDisplay.displayWithMaxWidth(it, (this.width * RHS_IOTAS_ALLOCATION).toInt(), mc.font) }

    }

    override fun init() {
        val minecraft = Minecraft.getInstance()
        val soundManager = minecraft.soundManager
        soundManager.stop(HexSounds.CASTING_AMBIANCE.value().location, null)
        val player = minecraft.player
        if (player != null) {
            this.ambianceSoundInstance = GridSoundInstance(player)
            soundManager.play(this.ambianceSoundInstance!!)
        }

        this.calculateIotaDisplays()
    }

    override fun tick() {
        val minecraft = Minecraft.getInstance()
        val player = minecraft.player
        if (player != null) {
            val heldItem = player.getItemInHand(handOpenedWith)
            if (heldItem.isEmpty || !heldItem.`is`(HexTags.Items.STAVES) || player.getAttributeValue(HexAttributes.FEEBLE_MIND) > 0)
                closeForReal()
        }
    }

    override fun mouseClicked(event: MouseButtonEvent, doubleClick: Boolean): Boolean {
        if (Minecraft.getInstance().options.keySprint.matchesMouse(event)) sprintKeyDown = true
        val mxOut = event.x(); val myOut = event.y()
        if (super.mouseClicked(event, doubleClick)) {
            return true
        }
        if (HexConfig.client().clickingTogglesDrawing()) {
            return if (this.drawState is PatternDrawState.BetweenPatterns)
                drawStart(mxOut, myOut)
            else
                drawEnd()
        }
        return drawStart(mxOut, myOut)
    }

    private fun drawStart(mxOut: Double, myOut: Double): Boolean {
        val mx = Mth.clamp(mxOut, 0.0, this.width.toDouble())
        val my = Mth.clamp(myOut, 0.0, this.height.toDouble())
        if (this.drawState is PatternDrawState.BetweenPatterns) {
            val coord = this.pxToCoord(Vec2(mx.toFloat(), my.toFloat()))
            if (!this.usedSpots.contains(coord)) {
                this.drawState = PatternDrawState.JustStarted(coord)
                Minecraft.getInstance().soundManager.play(
                    SimpleSoundInstance(
                        HexSounds.START_PATTERN.value(),
                        SoundSource.PLAYERS,
                        0.25f,
                        1f,
                        randSrc,
                        this.ambianceSoundInstance!!.x,
                        this.ambianceSoundInstance!!.y,
                        this.ambianceSoundInstance!!.z,
                    )
                )
            }
        }

        return false
    }

    override fun mouseMoved(mxOut: Double, myOut: Double) {
        super.mouseMoved(mxOut, myOut)

        if (HexConfig.client().clickingTogglesDrawing() && this.drawState !is PatternDrawState.BetweenPatterns)
            drawMove(mxOut, myOut)
    }

    override fun mouseDragged(event: MouseButtonEvent, pDragX: Double, pDragY: Double): Boolean {
        val mxOut = event.x(); val myOut = event.y()
        if (super.mouseDragged(event, pDragX, pDragY)) {
            return true
        }
        if (HexConfig.client().clickingTogglesDrawing())
            return false
        return drawMove(mxOut, myOut)
    }

    private fun drawMove(mxOut: Double, myOut: Double): Boolean {
        val mx = Mth.clamp(mxOut, 0.0, this.width.toDouble())
        val my = Mth.clamp(myOut, 0.0, this.height.toDouble())

        val anchorCoord = when (this.drawState) {
            PatternDrawState.BetweenPatterns -> null
            is PatternDrawState.JustStarted -> (this.drawState as PatternDrawState.JustStarted).start
            is PatternDrawState.Drawing -> (this.drawState as PatternDrawState.Drawing).current
        }
        if (anchorCoord != null) {
            val anchor = this.coordToPx(anchorCoord)
            val mouse = Vec2(mx.toFloat(), my.toFloat())
            val snapDist =
                this.hexSize() * this.hexSize() * 2.0 * Mth.clamp(HexConfig.client().gridSnapThreshold(), 0.5, 1.0)
            if (anchor.distanceToSqr(mouse) >= snapDist) {
                val delta = mouse.add(anchor.negated())
                val angle = atan2(delta.y, delta.x)
                // 0 is right, increases clockwise(?)
                val snappedAngle = angle.div(Mth.TWO_PI).mod(6.0f)
                val newdir = HexDir.entries[(snappedAngle.times(6).roundToInt() + 1).mod(6)]
                // The player might have a lousy aim, so set the new anchor point to the "ideal"
                // location as if they had hit it exactly on the nose.
                val idealNextLoc = anchorCoord + newdir
                var playSound = false
                if (!this.usedSpots.contains(idealNextLoc)) {
                    if (this.drawState is PatternDrawState.JustStarted) {
                        this.drawState = (this.drawState as PatternDrawState.JustStarted).startDrawing(anchorCoord, newdir, idealNextLoc)
                        playSound = true
                    } else if (this.drawState is PatternDrawState.Drawing) {
                        // how anyone gets around without a borrowck is beyond me
                        val ds = (this.drawState as PatternDrawState.Drawing)
                        val lastDir = ds.recentDirection()
                        if (newdir == lastDir.rotatedBy(HexAngle.BACK)) {
                            // We're diametrically opposite! Do a backtrack
                            if (ds.wipPattern.size() == 0) {
                                this.drawState = PatternDrawState.JustStarted(ds.current + newdir)
                            } else {
                                ds.undo()
                            }
                            playSound = true
                        } else {
                            playSound = ds.go(newdir)
                        }
                    }
                }

                if (playSound) {
                    Minecraft.getInstance().soundManager.play(
                        SimpleSoundInstance(
                            HexSounds.ADD_TO_PATTERN.value(),
                            SoundSource.PLAYERS,
                            0.25f,
                            1f + (Math.random().toFloat() - 0.5f) * 0.1f,
                            randSrc,
                            this.ambianceSoundInstance!!.x,
                            this.ambianceSoundInstance!!.y,
                            this.ambianceSoundInstance!!.z,
                        )
                    )
                }
            }
        }

        return false
    }

    override fun mouseReleased(event: MouseButtonEvent): Boolean {
        if (Minecraft.getInstance().options.keySprint.matchesMouse(event)) sprintKeyDown = false
        if (super.mouseReleased(event)) {
            return true
        }
        if (HexConfig.client().clickingTogglesDrawing())
            return false
        return drawEnd()
    }

    private fun drawEnd(): Boolean {
        when (this.drawState) {
            PatternDrawState.BetweenPatterns -> {}
            is PatternDrawState.JustStarted -> {
                // Well, we never managed to get anything on the stack this go-around.
                this.drawState = PatternDrawState.BetweenPatterns
            }

            is PatternDrawState.Drawing -> {
                val (start, _, orientation, sig) = this.drawState as PatternDrawState.Drawing
                val pat = HexPattern(orientation, sig.build())
                this.drawState = PatternDrawState.BetweenPatterns
                this.patterns.add(ResolvedPattern(pat, start, ResolvedPatternType.UNRESOLVED))

                this.usedSpots.addAll(pat.positions(start))

                ClientPacketDistributor.sendToServer(
                    MsgNewSpellPatternC2S(
                        this.handOpenedWith,
                        pat,
                        this.patterns
                    )
                )
            }
        }

        return false
    }

    // Screen-local accumulation replaces the old accessor into MouseHandler's private state.
    private var accumulatedScroll = 0.0
    // NeoForge suppresses IN_GAME KeyMapping.isDown while this screen is open.
    // Keep the actual remapped key's GUI callbacks, including mouse bindings.
    private var sprintKeyDown = false
    fun isSprintModifierDown(): Boolean {
        if (sprintKeyDown) return true
        val key = Minecraft.getInstance().options.keySprint.key
        // Also preserve modifiers already held when opening the screen.
        if (key.value <= 0) return false
        return when (key.type) {
            com.mojang.blaze3d.platform.InputConstants.Type.KEYBOARD -> com.mojang.blaze3d.platform.InputConstants.isKeyDown(key.value)
            com.mojang.blaze3d.platform.InputConstants.Type.MOUSE ->
                (org.lwjgl.sdl.SDLMouse.SDL_GetMouseState(null as java.nio.FloatBuffer?, null as java.nio.FloatBuffer?) and (1 shl (key.value - 1))) != 0
            else -> false
        }
    }

    override fun mouseScrolled(mouseX: Double, mouseY: Double, scrollX: Double, scrollY: Double): Boolean {
        super.mouseScrolled(mouseX, mouseY, scrollX, scrollY)
        if (accumulatedScroll != 0.0 && kotlin.math.sign(scrollY) != kotlin.math.sign(accumulatedScroll)) accumulatedScroll = 0.0
        accumulatedScroll += scrollY
        val accumulation = accumulatedScroll.toInt()
        if (accumulation == 0) return true
        accumulatedScroll -= accumulation.toDouble()
        at.petrak.hexcasting.client.ShiftScrollListener.onScroll(scrollY, false)
        return true
    }

    override fun keyPressed(event: net.minecraft.client.input.KeyEvent): Boolean {
        if (Minecraft.getInstance().options.keySprint.matches(event)) sprintKeyDown = true
        if (super.keyPressed(event)) return true
        if (at.petrak.hexcasting.client.Keybinds.spellbookPrev.matches(event)) {
            at.petrak.hexcasting.client.ShiftScrollListener.onScroll(1.0, false, false)
            return true
        } else if (at.petrak.hexcasting.client.Keybinds.spellbookNext.matches(event)) {
            at.petrak.hexcasting.client.ShiftScrollListener.onScroll(-1.0, false, false)
            return true
        }
        return false
    }

    override fun keyReleased(event: net.minecraft.client.input.KeyEvent): Boolean {
        if (Minecraft.getInstance().options.keySprint.matches(event)) sprintKeyDown = false
        return super.keyReleased(event)
    }

    override fun onClose() {
        if (drawState == PatternDrawState.BetweenPatterns)
            closeForReal()
        else
            drawState = PatternDrawState.BetweenPatterns
    }

    fun closeForReal() {
        Minecraft.getInstance().soundManager.stop(HexSounds.CASTING_AMBIANCE.value().location, null)

        super.onClose()
    }


    // Match the original in-world casting HUD: do not apply menu blur.
    override fun extractBackground(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) {}

    override fun extractRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick)
        this.ambianceSoundInstance?.mousePosX = mouseX / this.width.toDouble()
        // The vertical sound position must use the Y coordinate and screen height.
        this.ambianceSoundInstance?.mousePosY = mouseY / this.height.toDouble()
        val mesh = at.petrak.hexcasting.client.render.PatternMesh()
        val mat = org.joml.Matrix4f()
        val control = at.petrak.hexcasting.client.render.GuiPatternMesh.controlDown()
        val inverted = HexConfig.client().ctrlTogglesOffStrokeOrder()
        val cursor = Vec2(mouseX.toFloat(), mouseY.toFloat())
        val radius = 3
        for (coord in pxToCoord(cursor).rangeAround(radius)) {
            if (coord !in usedSpots) {
                val point = coordToPx(coord)
                val delta = point.add(cursor.negated()).length()
                val distance = Mth.clamp(1f - ((delta - hexSize()) / (radius * hexSize())), 0f, 1f)
                val color = net.minecraft.util.ARGB.color((distance * 255).toInt(),
                    (Mth.lerp(distance, .4f, .5f) * 255).toInt(),
                    (Mth.lerp(distance, .8f, 1f) * 255).toInt(),
                    (Mth.lerp(distance, .7f, .9f) * 255).toInt())
                at.petrak.hexcasting.client.render.drawSpot(mat, point, distance * 2f, color,
                    at.petrak.hexcasting.client.render.VCDrawHelper.Basic(mesh, 1f, control, inverted))
            }
        }
        for ((index, resolved) in patterns.withIndex()) {
            val (pattern, origin, result) = resolved
            at.petrak.hexcasting.client.render.drawPatternFromPoints(mat,
                pattern.toLines(hexSize(), coordToPx(origin)),
                at.petrak.hexcasting.client.render.findDupIndices(pattern.positions()), true,
                result.color or (0xc8 shl 24), result.fadeColor or (0xc8 shl 24),
                if (result.success) .2f else .9f,
                at.petrak.hexcasting.client.render.DEFAULT_READABILITY_OFFSET, 1f, index.toDouble(),
                mesh, control, inverted)
        }
        if (drawState !is PatternDrawState.BetweenPatterns) {
            val points = mutableListOf<Vec2>()
            var duplicates: Set<Int>? = null
            when (val state = drawState) {
                is PatternDrawState.JustStarted -> points.add(coordToPx(state.start))
                is PatternDrawState.Drawing -> {
                    duplicates = at.petrak.hexcasting.client.render.findDupIndices(state.positions)
                    points.addAll(state.positions.map { coordToPx(it) })
                }
                else -> {}
            }
            points.add(cursor)
            at.petrak.hexcasting.client.render.drawPatternFromPoints(mat, points, duplicates, false,
                0xff64c8ff.toInt(), 0xfffecbe6.toInt(), .1f,
                at.petrak.hexcasting.client.render.DEFAULT_READABILITY_OFFSET, 1f, patterns.size.toDouble(),
                mesh, control, inverted)
        }
        if (stackDescs.isNotEmpty())
            drawBox(mesh, 10f, 10f, (width * LHS_IOTAS_ALLOCATION + 5).toFloat(), (stackDescs.size + 1f) * 10f)
        if (ravenmind != null)
            drawBox(mesh, (width * (1 - RHS_IOTAS_ALLOCATION * 1.5) - 10).toFloat(), 10f,
                (width * RHS_IOTAS_ALLOCATION * 1.5).toFloat(), 22.5f)
        at.petrak.hexcasting.client.render.GuiPatternMesh.submit(graphics, mesh)
        stackDescs.forEachIndexed { index, text -> graphics.text(Minecraft.getInstance().font, text, 15, 17 + index * 10, -1) }
        ravenmind?.let { text ->
            graphics.pose().pushMatrix()
            graphics.pose().translate((width * (1 - RHS_IOTAS_ALLOCATION * 1.5) - 5).toFloat(), 15f)
            graphics.pose().scale(1.5f, 1.5f)
            val time = ClientTickCounter.getTotal() * .2f
            val opacity = Mth.map(sin(time), -1f, 1f, 150f, 255f).toInt()
            graphics.text(Minecraft.getInstance().font, text, 0, 0, 0x00ffffff or (opacity shl 24))
            graphics.pose().popMatrix()
        }
    }

    private fun drawBox(mesh: at.petrak.hexcasting.client.render.PatternMesh, x: Float, y: Float, w: Float, h: Float, leftMargin: Float = 2.5f) {
        fun quad(x0: Float, y0: Float, width: Float, height: Float) {
            val buffer = mesh.begin(at.petrak.hexcasting.client.render.PatternMesh.Mode.QUADS)
            val matrix = org.joml.Matrix4f()
            for (point in listOf(Vec2(x0,y0), Vec2(x0,y0+height), Vec2(x0+width,y0+height), Vec2(x0+width,y0)))
                buffer.vertex(0x50303030, point, 0f, matrix)
            buffer.finish()
        }
        quad(x,y,w,h)
        quad(x+leftMargin,y+2.5f,w-leftMargin-2.5f,h-5f)
    }

    // why the hell is this default true
    override fun isPauseScreen(): Boolean = false

    /** Distance between adjacent hex centers */
    fun hexSize(): Float {
        val scaleModifier = Minecraft.getInstance().player!!.getAttributeValue(HexAttributes.GRID_ZOOM)

        // Originally, we allowed 32 dots across. Assuming a 1920x1080 screen this allowed like 500-odd area.
        // Let's be generous and give them 512.
        val baseScale = sqrt(this.width.toDouble() * this.height / 512.0)
        return (baseScale / scaleModifier).toFloat()
    }

    fun coordsOffset(): Vec2 = Vec2(this.width.toFloat() * 0.5f, this.height.toFloat() * 0.5f)

    fun coordToPx(coord: HexCoord) =
        at.petrak.hexcasting.api.utils.coordToPx(coord, this.hexSize(), this.coordsOffset())

    fun pxToCoord(px: Vec2) = at.petrak.hexcasting.api.utils.pxToCoord(px, this.hexSize(), this.coordsOffset())


    private sealed class PatternDrawState {
        /** We're waiting on the player to right-click again */
        object BetweenPatterns : PatternDrawState()

        /** We just started drawing and haven't drawn the first line yet. */
        data class JustStarted(val start: HexCoord) : PatternDrawState() {
            fun startDrawing(anchorCoord: HexCoord, newDir: HexDir, idealNextLoc: HexCoord): Drawing =
                Drawing(
                    anchorCoord,
                    idealNextLoc,
                    newDir,
                    HexSignature.Builder(),
                    mutableListOf(anchorCoord, idealNextLoc)
                )
        }

        /** We've started drawing a pattern for real. */
        data class Drawing(
            val start: HexCoord,
            var current: HexCoord,
            val orientation: HexDir,
            val wipPattern: HexSignature.Builder,
            val positions: MutableList<HexCoord>
        ) : PatternDrawState() {
            fun go(direction: HexDir): Boolean {
                val angle = direction.angleFrom(this.recentDirection())
                try {
                    wipPattern.addAngle(angle)
                    current = current.plus(direction)
                    positions.add(current)
                    return true
                } catch (ise: IllegalStateException) {
                    return false
                }
            }

            fun recentDirection(): HexDir {
                return positions[positions.size - 2].immediateDelta(positions[positions.size - 1])!!
            }

            fun undo() {
                positions.removeLast()
                current = positions.last()
                wipPattern.undoAngle()
            }
        }
    }

    companion object {
        const val LHS_IOTAS_ALLOCATION = 0.7
        const val RHS_IOTAS_ALLOCATION = 0.15

    }
}

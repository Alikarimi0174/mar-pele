package com.buffy.boardgames

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.widget.FrameLayout
import com.buffy.boardgames.ludo.LudoScreen
import com.buffy.boardgames.snakes.SnakesScreen
import com.buffy.boardgames.ui.AboutScreen
import com.buffy.boardgames.ui.EngineLog
import com.buffy.boardgames.ui.FeedbackManager
import com.buffy.boardgames.ui.GameKind
import com.buffy.boardgames.ui.LoadResult
import com.buffy.boardgames.ui.MenuScreen
import com.buffy.boardgames.ui.Palette
import com.buffy.boardgames.ui.SavedGame
import com.buffy.boardgames.ui.SavedGames
import com.buffy.boardgames.ui.SettingsScreen
import com.buffy.boardgames.ui.Ui

/**
 * Hosts the start screen, the settings and about screens, the Ludo game and the
 * Snakes and Ladders game.
 */
class MainActivity : Activity() {

    private lateinit var root: FrameLayout
    private var menuVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        EngineLog.install()
        Palette.load(this)

        root = FrameLayout(this)
        root.setBackgroundColor(Ui.BG)
        root.layoutDirection = View.LAYOUT_DIRECTION_RTL
        setContentView(root)

        showMenu()
    }

    override fun onDestroy() {
        EngineLog.uninstall()
        FeedbackManager.release()
        super.onDestroy()
    }

    private fun showMenu() {
        menuVisible = true
        val loaded = SavedGames.load(this)
        val saved = (loaded as? LoadResult.Restored)?.game
        val notice = if (loaded == LoadResult.Incompatible) MenuScreen.UNSUPPORTED_SAVE else null
        val screen = MenuScreen(
            this,
            ::showSettings,
            ::showAbout,
            onStart = { kind, players, withBots ->
                // Seat 0 is always the person holding the phone; the others can be bots.
                SavedGames.clear(this)
                val bots = BooleanArray(players) { withBots && it > 0 }
                when (kind) {
                    GameKind.LUDO -> showLudo(bots)
                    GameKind.SNAKES -> showSnakes(bots)
                }
            },
            onResume = saved?.let { game -> { resume(game) } },
            notice = notice,
            resumeDetails = saved?.summary(),
            onDeleteSaved = {
                SavedGames.clear(this)
                showMenu()
            }
        )
        show(screen.view)
    }

    /** Continues the game that was in progress when the process died. */
    private fun resume(saved: SavedGame) {
        menuVisible = false
        when (saved.kind) {
            GameKind.LUDO -> show(
                LudoScreen(this, saved.bots, { showMenu() }, { showLudo(saved.bots) }, saved).view
            )
            GameKind.SNAKES -> show(
                SnakesScreen(this, saved.bots, { showMenu() }, { showSnakes(saved.bots) }, saved).view
            )
        }
    }

    private fun showSettings() {
        menuVisible = false
        show(SettingsScreen(this, ::showMenu, ::showAbout).view)
    }

    private fun showAbout() {
        menuVisible = false
        show(AboutScreen(this, ::showMenu).view)
    }

    private fun showLudo(bots: BooleanArray) {
        menuVisible = false
        SavedGames.clear(this)
        show(LudoScreen(this, bots, { showMenu() }, { showLudo(bots) }).view)
    }

    private fun showSnakes(bots: BooleanArray) {
        menuVisible = false
        SavedGames.clear(this)
        show(SnakesScreen(this, bots, { showMenu() }, { showSnakes(bots) }).view)
    }

    private fun show(content: View) {
        root.removeAllViews()
        root.addView(
            content,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )
    }

    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        if (menuVisible) super.onBackPressed() else showMenu()
    }
}

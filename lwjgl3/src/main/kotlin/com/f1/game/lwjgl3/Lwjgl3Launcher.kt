package com.f1.game.lwjgl3

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration
import com.f1.game.F1Game

object Lwjgl3Launcher {
    @JvmStatic
    fun main(args: Array<String>) {
        // Sur macOS, relance la JVM avec -XstartOnFirstThread si nécessaire.
        if (StartupHelper.startNewJvmIfRequired()) return

        Lwjgl3Application(F1Game(), configuration())
    }

    private fun configuration() = Lwjgl3ApplicationConfiguration().apply {
        setTitle("F1 Retro Racer")
        setWindowedMode(800, 600)
        disableAudio(true)
    }
}

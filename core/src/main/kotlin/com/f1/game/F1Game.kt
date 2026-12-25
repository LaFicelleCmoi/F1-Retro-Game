package com.f1.game

import com.badlogic.gdx.Game
import com.badlogic.gdx.Gdx

class F1Game : Game() {
    lateinit var settings: Settings
        private set

    override fun create() {
        settings = Settings(Gdx.app.getPreferences(Settings.FILE_NAME))
        setScreen(MainMenuScreen(this))
    }
}

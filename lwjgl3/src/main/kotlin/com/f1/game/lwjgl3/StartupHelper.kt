/*
 * Copyright 2020 damios
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at:
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
//Note, the above license and copyright applies to this file only.
// Converti de Java en Kotlin pour ce projet.

package com.f1.game.lwjgl3

import com.badlogic.gdx.Version
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3NativesLoader
import org.lwjgl.system.JNI.invokePPP
import org.lwjgl.system.JNI.invokePPZ
import org.lwjgl.system.macosx.LibC
import org.lwjgl.system.macosx.ObjCRuntime
import org.lwjgl.system.macosx.ObjCRuntime.objc_getClass
import org.lwjgl.system.macosx.ObjCRuntime.sel_getUid
import java.io.File
import java.lang.management.ManagementFactory

/**
 * Vérifie que la JVM a démarré avec `-XstartOnFirstThread`, indispensable à LWJGL 3 sur macOS.
 * Évite aussi un plantage au démarrage sous Windows quand le nom d'utilisateur contient
 * des caractères hors de l'alphabet latin.
 *
 * [D'après ce message de kappa sur java-gaming.org](https://jvm-gaming.org/t/starting-jvm-on-mac-with-xstartonfirstthread-programmatically/57547)
 *
 * @author damios
 */
object StartupHelper {
    private const val JVM_RESTARTED_ARG = "jvmIsRestarted"

    /**
     * Relance la JVM si nécessaire.
     *
     * @param redirectOutput affiche la sortie de la nouvelle JVM dans l'ancienne, qui reste alors ouverte
     * @return vrai si une nouvelle JVM a été lancée : l'appelant doit alors s'arrêter
     */
    fun startNewJvmIfRequired(redirectOutput: Boolean = true): Boolean {
        val osName = System.getProperty("os.name").lowercase()
        if ("mac" !in osName) {
            if ("windows" in osName) loadWindowsNatives()
            return false
        }

        // Une image native Graal n'a pas besoin de -XstartOnFirstThread.
        if (System.getProperty("org.graalvm.nativeimage.imagecode", "").isNotEmpty()) return false

        // Déjà sur le thread principal, par exemple via Construo.
        if (isMainThread()) return false

        val pid = LibC.getpid()
        if (System.getenv("JAVA_STARTED_ON_FIRST_THREAD_$pid") == "1") return false

        // Évite une boucle de relances.
        if (System.getProperty(JVM_RESTARTED_ARG) == "true") {
            System.err.println("There was a problem evaluating whether the JVM was started with the -XstartOnFirstThread argument.")
            return false
        }

        val command = restartCommand(pid) ?: return false
        try {
            val builder = ProcessBuilder(command)
            if (redirectOutput) {
                val process = builder.redirectErrorStream(true).start()
                process.inputStream.bufferedReader().forEachLine(::println)
                process.waitFor()
            } else {
                builder.start()
            }
        } catch (e: Exception) {
            System.err.println("There was a problem restarting the JVM")
            e.printStackTrace()
        }
        return true
    }

    /**
     * LWJGL 3 extrait ses .dll dans un dossier qui dépend du nom d'utilisateur. On le remplace,
     * le temps du chargement, par un chemin sans caractères problématiques.
     */
    private fun loadWindowsNatives() {
        val programData = System.getenv("ProgramData") ?: "C:\\Temp\\"
        val previousTmpDir = System.getProperty("java.io.tmpdir", programData)
        val previousUser = System.getProperty("user.name", "libGDX_User")
        System.setProperty("java.io.tmpdir", "$programData/libGDX-temp")
        System.setProperty("user.name", "User_${previousUser.hashCode()}_GDX${Version.VERSION}".replace('.', '_'))
        Lwjgl3NativesLoader.load()
        System.setProperty("java.io.tmpdir", previousTmpDir)
        System.setProperty("user.name", previousUser)
    }

    private fun isMainThread(): Boolean {
        val msgSend = ObjCRuntime.getLibrary().getFunctionAddress("objc_msgSend")
        val currentThread = invokePPP(objc_getClass("NSThread"), sel_getUid("currentThread"), msgSend)
        return invokePPZ(currentThread, sel_getUid("isMainThread"), msgSend)
    }

    private fun restartCommand(pid: Long): List<String>? {
        val java = File(System.getProperty("java.home"), "bin/java")
        if (!java.exists()) {
            System.err.println("A Java installation could not be found. If you are distributing this app with a bundled JRE, be sure to set the -XstartOnFirstThread argument manually!")
            return null
        }
        val mainClass = System.getenv("JAVA_MAIN_CLASS_$pid")
            ?: Thread.currentThread().stackTrace.lastOrNull()?.className
        if (mainClass == null) {
            System.err.println("The main class could not be determined.")
            return null
        }
        return listOf(java.path, "-XstartOnFirstThread", "-D$JVM_RESTARTED_ARG=true") +
            ManagementFactory.getRuntimeMXBean().inputArguments +
            listOf("-cp", System.getProperty("java.class.path"), mainClass)
    }
}

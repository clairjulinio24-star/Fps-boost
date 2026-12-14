package com.julinio.fpsboost

object Booster {

    fun boost(pkg: String): List<String> {
        val log = mutableListOf<String>()
        log += ShellRunner.run("cmd game mode performance $pkg")
        log += ShellRunner.run("cmd game set --mode 2 --downscale 0.8 --fps 120 $pkg")
        log += ShellRunner.run("settings put system peak_refresh_rate 120")
        log += ShellRunner.run("settings put system min_refresh_rate 120")
        log += ShellRunner.run("settings put system user_refresh_rate 120")
        log += ShellRunner.run("settings put global window_animation_scale 0.5")
        log += ShellRunner.run("settings put global transition_animation_scale 0.5")
        log += ShellRunner.run("settings put global animator_duration_scale 0.5")
        log += ShellRunner.run("cmd package compile -m speed -f $pkg")
        log += ShellRunner.run("am kill-all")
        return log
    }

    fun reset(pkg: String): List<String> {
        val log = mutableListOf<String>()
        log += ShellRunner.run("cmd game mode standard $pkg")
        log += ShellRunner.run("settings put system min_refresh_rate 60")
        log += ShellRunner.run("settings put global window_animation_scale 1.0")
        log += ShellRunner.run("settings put global transition_animation_scale 1.0")
        log += ShellRunner.run("settings put global animator_duration_scale 1.0")
        return log
    }
}

package com.amahmouddm.scene.core.testing.android

import org.robolectric.annotation.Config
import org.robolectric.pluginapi.config.GlobalConfigProvider

private const val DEFAULT_SDK = 37
private const val DEFAULT_FONT_SCALE = 1f

class SceneRobolectricConfigProvider : GlobalConfigProvider {
    override fun get(): Config = Config.Builder()
        .setSdk(DEFAULT_SDK)
        .setQualifiers(REGULAR_PHONE_WINDOW)
        .setFontScale(DEFAULT_FONT_SCALE)
        .build()
}

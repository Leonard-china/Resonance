package com.resonance.player.design

import java.awt.GraphicsEnvironment

actual fun platformLiquidGlassTier(): LiquidGlassTier {
    val api = System.getProperty("skiko.renderApi").orEmpty()
    if (api.contains("SOFTWARE", ignoreCase = true) || GraphicsEnvironment.isHeadless()) {
        return LiquidGlassTier.Flat
    }
    val os = System.getProperty("os.name").orEmpty()
    return when {
        os.startsWith("Linux", ignoreCase = true) -> {
            // Linux 下 Skiko 离屏或部分驱动会落回软件光栅；仅明确声明硬件后端时启用实时模糊。
            if (api.equals("OPENGL", ignoreCase = true) || api.equals("VULKAN", ignoreCase = true)) {
                LiquidGlassTier.Blur
            } else {
                LiquidGlassTier.Flat
            }
        }
        else -> LiquidGlassTier.Full
    }
}

package com.resonance.player.design

import android.os.Build

actual fun platformLiquidGlassTier(): LiquidGlassTier = when {
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> LiquidGlassTier.Full
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> LiquidGlassTier.Blur
    else -> LiquidGlassTier.Flat
}

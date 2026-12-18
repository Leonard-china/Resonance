package com.resonance.player.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier

@Composable
internal fun <T : Any> LibraryDetailTransition(
    detail: T?,
    modifier: Modifier = Modifier,
    swipeBackEnabled: Boolean = true,
    onBack: () -> Unit,
    content: @Composable (T?) -> Unit,
) {
    val listState = rememberSaveableStateHolder()
    ContinuousPageTransition(
        target = detail,
        modifier = modifier,
        direction = { _, to -> if (to == null) -1 else 1 },
        isParent = { from, to -> from == null && to != null },
        swipePages = if (swipeBackEnabled && detail != null) listOf(null, detail) else emptyList(),
        onSwipe = { onBack() },
    ) { page ->
        if (page == null) listState.SaveableStateProvider("library-list") { content(null) }
        else content(page)
    }
}

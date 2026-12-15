package me.rerere.awara.ui.page.index.layout

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import me.rerere.awara.ui.LocalRouterProvider
import me.rerere.awara.ui.page.index.IndexNavigation

@Composable
fun IndexPageTabletLayout(
    currentNavigation: IndexNavigation,
    onNavigationSelected: (String) -> Unit,
    content: @Composable () -> Unit,
) {
    val navController = LocalRouterProvider.current
    // Consume horizontal safe insets once for both siblings; each keeps its vertical insets.
    Row(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
    ) {
        IndexTaskNavigation(currentNavigation, onNavigationSelected, rail = true)
        Scaffold(
            modifier = Modifier.weight(1f).fillMaxHeight(),
            topBar = {
                Column {
                    TopAppBar(
                        title = { IndexTopBarTitle(currentNavigation) },
                        actions = {
                            IndexTopBarActions(
                                showViewMenu = currentNavigation.groupRes != null,
                                onSearch = { navController.navigate("search") },
                            )
                        },
                    )
                    IndexSecondaryTabs(currentNavigation, onNavigationSelected)
                }
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
                    .fillMaxSize(),
            ) {
                content()
            }
        }
    }
}
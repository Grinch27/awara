package me.rerere.awara.ui.page.index.layout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Subscriptions
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import me.rerere.awara.R
import me.rerere.awara.ui.component.iwara.MEDIA_LIST_MODE_DETAIL
import me.rerere.awara.ui.component.iwara.MEDIA_LIST_MODE_THUMBNAIL
import me.rerere.awara.ui.component.iwara.rememberMediaListModePreference
import me.rerere.awara.ui.page.index.IndexNavigation
import me.rerere.awara.ui.page.index.IndexTask
import me.rerere.awara.ui.page.index.indexNavigations

@Composable
internal fun IndexTopBarTitle(
    currentNavigation: IndexNavigation,
    modifier: Modifier = Modifier,
) {
    Text(
        text = stringResource(currentNavigation.groupRes ?: currentNavigation.titleRes),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}

@Composable
internal fun IndexTopBarActions(
    showViewMenu: Boolean,
    onSearch: () -> Unit,
) {
    IconButton(onClick = onSearch) {
        Icon(Icons.Outlined.Search, stringResource(R.string.search))
    }

    if (showViewMenu) IndexViewMenu()
}

@Composable
internal fun IndexSecondaryTabs(
    current: IndexNavigation,
    onNavigationSelected: (String) -> Unit,
) {
    val group = current.groupRes ?: return
    val sections = indexNavigations.filter { it.groupRes == group }
    PrimaryTabRow(selectedTabIndex = sections.indexOfFirst { it.name == current.name }) {
        sections.forEach { section ->
            Tab(
                selected = section.name == current.name,
                onClick = { onNavigationSelected(section.name) },
                text = section.title,
            )
        }
    }
}

@Composable
internal fun IndexTaskNavigation(
    current: IndexNavigation,
    onNavigationSelected: (String) -> Unit,
    rail: Boolean,
) {
    val selected = IndexTask.fromSection(current.name)
    if (rail) {
        NavigationRail {
            // Keep all tasks reachable when the available rail height is constrained.
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                IndexTask.entries.forEach { task ->
                    NavigationRailItem(
                        selected = selected == task,
                        onClick = { if (selected != task) onNavigationSelected(task.entryName) },
                        icon = { IndexTaskIcon(task) },
                        label = { IndexTaskLabel(task) },
                    )
                }
            }
        }
    } else {
        NavigationBar {
            IndexTask.entries.forEach { task ->
                NavigationBarItem(
                    selected = selected == task,
                    onClick = { if (selected != task) onNavigationSelected(task.entryName) },
                    icon = { IndexTaskIcon(task) },
                    label = { IndexTaskLabel(task) },
                )
            }
        }
    }
}

@Composable
private fun IndexTaskIcon(task: IndexTask) {
    Icon(
        imageVector = when (task) {
            IndexTask.DISCOVER -> Icons.Outlined.Explore
            IndexTask.SUBSCRIPTION -> Icons.Outlined.Subscriptions
            IndexTask.FORUM -> Icons.Outlined.Forum
            IndexTask.MY -> Icons.Outlined.Person
        },
        contentDescription = null,
    )
}

@Composable
private fun IndexTaskLabel(task: IndexTask) {
    Text(
        stringResource(when (task) {
            IndexTask.DISCOVER -> R.string.index_nav_discover
            IndexTask.SUBSCRIPTION -> R.string.index_nav_subscription
            IndexTask.FORUM -> R.string.index_nav_forum
            IndexTask.MY -> R.string.index_nav_my
        }),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun IndexViewMenu() {
    var expanded by remember { mutableStateOf(false) }
    var listMode by rememberMediaListModePreference()

    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(Icons.Outlined.ViewAgenda, stringResource(R.string.index_view_menu))
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            IndexViewMenuHeader(text = stringResource(R.string.index_view_menu_view))
            DropdownMenuItem(
                text = { Text(stringResource(R.string.media_list_mode_detail)) },
                leadingIcon = { Icon(Icons.Outlined.ViewAgenda, null) },
                trailingIcon = {
                    if (listMode == MEDIA_LIST_MODE_DETAIL) {
                        Icon(Icons.Outlined.Check, null)
                    }
                },
                onClick = {
                    listMode = MEDIA_LIST_MODE_DETAIL
                    expanded = false
                },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.media_list_mode_thumbnail)) },
                leadingIcon = { Icon(Icons.Outlined.Image, null) },
                trailingIcon = {
                    if (listMode == MEDIA_LIST_MODE_THUMBNAIL) {
                        Icon(Icons.Outlined.Check, null)
                    }
                },
                onClick = {
                    listMode = MEDIA_LIST_MODE_THUMBNAIL
                    expanded = false
                },
            )
        }
    }
}

@Composable
private fun IndexViewMenuHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(
            start = 16.dp,
            top = 10.dp,
            end = 16.dp,
            bottom = 4.dp,
        ),
    )
}
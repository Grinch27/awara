package me.rerere.awara.ui.page.index

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.VideoLabel
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.flow.collectLatest
import me.rerere.awara.R
import me.rerere.awara.ui.LocalDialogProvider
import me.rerere.awara.ui.LocalRouterProvider
import me.rerere.awara.ui.page.index.pager.IndexForumPage
import me.rerere.awara.ui.page.index.pager.IndexImagePage
import me.rerere.awara.ui.page.index.pager.IndexSubscriptionPage
import me.rerere.awara.ui.page.index.pager.IndexVideoPage
import me.rerere.awara.ui.stores.LocalUserStore
import me.rerere.awara.ui.stores.collectAsState
import me.rerere.compose_setting.preference.rememberStringPreference
import me.rerere.awara.ui.component.iwara.RichText
import me.rerere.awara.ui.hooks.rememberWindowSizeClass
import me.rerere.awara.ui.page.index.layout.IndexPagePhoneLayout
import me.rerere.awara.ui.page.index.layout.IndexPageTabletLayout
import me.rerere.awara.util.openUrl
import me.rerere.awara.util.versionCode
import org.koin.androidx.compose.koinViewModel

@Composable
fun IndexPage(
    vm: IndexVM = koinViewModel()
) {
    val userId = LocalUserStore.current.collectAsState().user?.id
    val router = LocalRouterProvider.current
    val navigations = remember(userId) {
        indexNavigations.filter { !it.needLogin || userId != null }
    }
    val preferredHomeSection = rememberStringPreference(
        key = SETTING_HOME_DEFAULT_SECTION,
        default = "video",
    )
    val defaultName = preferredHomeSection.value.takeIf { name ->
        name in defaultEntryNavigations && navigations.any { it.name == name }
    } ?: "video"
    // Keep selection above the two window layouts.
    var selectedName by rememberSaveable(userId) { mutableStateOf(defaultName) }
    val current = navigations.firstOrNull {
        it.name == selectedName && (it.name in defaultEntryNavigations || it.name == "my")
    } ?: navigations.first { it.name == defaultName }

    LaunchedEffect(preferredHomeSection.value) {
        if (preferredHomeSection.value !in defaultEntryNavigations) {
            preferredHomeSection.value = defaultName
        }
    }
    LaunchedEffect(current.name, selectedName) {
        if (selectedName != current.name) selectedName = current.name
    }
    LaunchedEffect(userId, current.subscriptionType) {
        vm.updateSubscriptionSelection(userId, current.subscriptionType)
    }

    LaunchedEffect(userId, current.name == "my") {
        vm.loadCounts(if (current.name == "my") userId else null)
    }

    val onNavigationSelected: (String) -> Unit = { name ->
        if (userId == null && name in listOf("subscription", "subscription_image")) {
            router.navigate("login")
        } else if (navigations.any { it.name == name }) {
            if (name in defaultEntryNavigations || name == "my") {
                selectedName = name
            } else {
                router.navigate(name)
            }
        }
    }
    val content: @Composable () -> Unit = {
        when (current.name) {
            "subscription", "subscription_image" ->
                IndexSubscriptionPage(vm, requireNotNull(current.subscriptionType), userId)
            "image" -> IndexImagePage(vm)
            "my" -> IndexMyPage(vm, onNavigationSelected)
            "forum" -> IndexForumPage(
                onBrowseVideo = { onNavigationSelected("video") },
                onBrowseImage = { onNavigationSelected("image") },
            )
            else -> IndexVideoPage(vm)
        }
    }

    when (rememberWindowSizeClass().widthSizeClass) {
        WindowWidthSizeClass.Expanded, WindowWidthSizeClass.Medium ->
            IndexPageTabletLayout(current, onNavigationSelected, content)
        WindowWidthSizeClass.Compact ->
            IndexPagePhoneLayout(current, onNavigationSelected, content)
    }

    UpdateCheck(vm)
}

private const val DOWNLOAD_LINK = "https://github.com/awara-app/awara/releases"
const val SETTING_HOME_DEFAULT_SECTION = "setting.home_default_section"

@Composable
private fun UpdateCheck(vm: IndexVM) {
    val dialog = LocalDialogProvider.current
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        vm.events.collectLatest {
            when (it) {
                is IndexVM.IndexEvent.ShowUpdateDialog -> {
                    if (it.code > context.versionCode) {
                        dialog.show(
                            title = {
                                Text(stringResource(R.string.update_title, it.version))
                            },
                            content = {
                                RichText(
                                    text = it.changes,
                                    onLinkClick = { context.openUrl(it) }
                                )
                            },
                            positiveAction = {
                                context.openUrl(DOWNLOAD_LINK)
                            },
                            positiveText = {
                                Text(stringResource(R.string.update_confirm))
                            }
                        )
                    }
                }
            }
        }
    }
}

data class IndexNavigation(
    val name: String,
    val titleRes: Int,
    val title: @Composable () -> Unit,
    val icon: @Composable () -> Unit,
    val needLogin: Boolean = false,
    val groupRes: Int? = null,
    val subscriptionType: IndexVM.SubscriptionType? = null,
)

val indexNavigations = listOf(
    IndexNavigation(
        name = "video",
        titleRes = R.string.index_nav_discover_video,
        title = { Text(stringResource(R.string.video), maxLines = 1) },
        icon = { Icon(Icons.Outlined.VideoLabel, null) },
        groupRes = R.string.index_nav_discover,
    ),
    IndexNavigation(
        name = "image",
        titleRes = R.string.index_nav_discover_image,
        title = { Text(stringResource(R.string.image), maxLines = 1) },
        icon = { Icon(Icons.Outlined.Image, null) },
        groupRes = R.string.index_nav_discover,
    ),
    IndexNavigation(
        name = "subscription",
        titleRes = R.string.index_nav_subscription_video,
        title = { Text(stringResource(R.string.video), maxLines = 1) },
        icon = { Icon(Icons.Outlined.VideoLabel, null) },
        needLogin = true,
        groupRes = R.string.index_nav_subscription,
        subscriptionType = IndexVM.SubscriptionType.VIDEO,
    ),
    IndexNavigation(
        name = "subscription_image",
        titleRes = R.string.index_nav_subscription_image,
        title = { Text(stringResource(R.string.image), maxLines = 1) },
        icon = { Icon(Icons.Outlined.Image, null) },
        needLogin = true,
        groupRes = R.string.index_nav_subscription,
        subscriptionType = IndexVM.SubscriptionType.IMAGE,
    ),
    IndexNavigation(
        name = "forum",
        titleRes = R.string.index_nav_forum,
        title = {
            Text(stringResource(R.string.index_nav_forum), maxLines = 1)
        },
        icon = {
            Icon(Icons.Outlined.Forum, "Forum")
        },
    ),
    IndexNavigation(
        name = "my",
        titleRes = R.string.index_nav_my,
        title = { Text(stringResource(R.string.index_nav_my), maxLines = 1) },
        icon = { Icon(Icons.Outlined.Person, null) },
    ),
    IndexNavigation(
        name = "history",
        titleRes = R.string.drawer_history,
        title = {
            Text(stringResource(R.string.drawer_history), maxLines = 1)
        },
        icon = {
            Icon(Icons.Outlined.History, "History")
        },
    ),
    IndexNavigation(
        name = "download",
        titleRes = R.string.drawer_downloads,
        title = {
            Text(stringResource(R.string.drawer_downloads), maxLines = 1)
        },
        icon = {
            Icon(Icons.Outlined.Download, "Downloads")
        },
    ),
    IndexNavigation(
        name = "setting",
        titleRes = R.string.drawer_setting,
        title = {
            Text(stringResource(R.string.drawer_setting), maxLines = 1)
        },
        icon = {
            Icon(Icons.Outlined.Settings, "Settings")
        },
    ),
)

// One section selection drives both the primary task and its media tab.
internal enum class IndexTask(val entryName: String) {
    DISCOVER("video"),
    SUBSCRIPTION("subscription"),
    FORUM("forum"),
    MY("my");

    companion object {
        fun fromSection(name: String): IndexTask = when (name) {
            "video", "image" -> DISCOVER
            "subscription", "subscription_image" -> SUBSCRIPTION
            "forum" -> FORUM
            "my" -> MY
            else -> error("Not a home section: $name")
        }
    }
}

internal val defaultEntryNavigations = indexNavigations
    .filter { it.groupRes != null || it.name == "forum" }
    .map { it.name }

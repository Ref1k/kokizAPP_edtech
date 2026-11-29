package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.LocalMemberProfile
import com.example.data.model.AuthSheetTab
import com.example.data.model.EducationLevel
import com.example.data.model.KokizDestination
import com.example.data.model.KokizThemeMode
import com.example.data.model.LegalDocumentType
import com.example.ui.theme.KokizMonoFontFamily
import com.example.ui.theme.KokizThemeTokens
import com.example.ui.theme.KokizWordmarkFontFamily
import com.google.firebase.FirebaseApp
import kotlin.math.roundToInt

@Composable
fun KokizWordmarkLogo(
    height: Dp,
    modifier: Modifier = Modifier,
    contentDescription: String? = "kökiz"
) {
    val imgHeight = height * 1.26f
    val imgWidth = imgHeight * (869f / 287f)
    Box(
        modifier = modifier
            .height(height)
            .width(height * 3.56f)
            .clipToBounds(),
        contentAlignment = Alignment.TopCenter
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_kokiz_wordmark),
            contentDescription = contentDescription,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .requiredSize(width = imgWidth, height = imgHeight)
                .offset { IntOffset(0, -(height.toPx() * 0.035f).roundToInt()) }
        )
    }
}

@Composable
fun KokizBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val colors = KokizThemeTokens.colors
    val isPureBlack = colors.themeMode == KokizThemeMode.PURE_BLACK
    val vortexAlpha = when (colors.themeMode) {
        KokizThemeMode.PURE_BLACK -> 0.09f
        KokizThemeMode.WARM_LINEN -> 0.04f
        KokizThemeMode.LIGHT -> 0.03f
    }
    val violetGlowAlpha = when (colors.themeMode) {
        KokizThemeMode.PURE_BLACK -> 0.035f
        KokizThemeMode.WARM_LINEN -> 0.06f
        KokizThemeMode.LIGHT -> 0.08f
    }
    val cyanGlowAlpha = when (colors.themeMode) {
        KokizThemeMode.PURE_BLACK -> 0.02f
        KokizThemeMode.WARM_LINEN -> 0.045f
        KokizThemeMode.LIGHT -> 0.06f
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                if (isPureBlack) {
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF000000),
                            Color(0xFF050505),
                            Color(0xFF000000)
                        )
                    )
                } else {
                    Brush.verticalGradient(
                        colors = listOf(
                            colors.obsidianDeep,
                            colors.obsidianBase,
                            colors.obsidianIndigo,
                            colors.obsidianDeep
                        )
                    )
                }
            )
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            colors.violet.copy(alpha = violetGlowAlpha),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.06f),
                        radius = size.width * 0.9f
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.06f),
                    radius = size.width * 0.9f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            colors.cyan.copy(alpha = cyanGlowAlpha),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.88f, size.height * 0.68f),
                        radius = size.width * 0.7f
                    ),
                    center = Offset(size.width * 0.88f, size.height * 0.68f),
                    radius = size.width * 0.7f
                )
            }
    ) {
        Image(
            painter = painterResource(id = R.drawable.bg_kokiz_vortex),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = vortexAlpha,
            modifier = Modifier.fillMaxSize()
        )
        content()
    }
}

@Composable
fun KokizTopBar(
    currentDestination: KokizDestination,
    themeMode: KokizThemeMode,
    isSignedIn: Boolean,
    memberBadgeLabel: String,
    avatarPath: String?,
    memberInitials: String,
    onOpenDrawer: () -> Unit,
    onToggleTheme: () -> Unit,
    onOpenProfileClick: () -> Unit,
    onSignUpClick: () -> Unit,
    onSignInClick: () -> Unit
) {
    val colors = KokizThemeTokens.colors
    Surface(
        color = colors.obsidianDeep.copy(alpha = 0.94f),
        tonalElevation = 0.dp
    ) {
        Column(modifier = Modifier.statusBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    IconButton(
                        onClick = onOpenDrawer,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("drawer_menu_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Menu,
                            contentDescription = stringResource(R.string.nav_menu_open),
                            tint = colors.inkPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    if (currentDestination == KokizDestination.ANA_MENU) {
                        KokizWordmarkLogo(height = 23.dp)
                    } else {
                        KokizWordmarkLogo(height = 17.dp)
                        Text(
                            text = " / ",
                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = KokizMonoFontFamily),
                            color = colors.inkTertiary,
                            maxLines = 1
                        )
                        Text(
                            text = currentDestination.label,
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.inkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = onToggleTheme,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("top_theme_toggle")
                    ) {
                        val themeIcon = when (themeMode) {
                            KokizThemeMode.WARM_LINEN -> Icons.Rounded.Palette
                            KokizThemeMode.PURE_BLACK -> Icons.Rounded.DarkMode
                            KokizThemeMode.LIGHT -> Icons.Rounded.LightMode
                        }
                        val themeTint = when (themeMode) {
                            KokizThemeMode.WARM_LINEN -> colors.violet
                            KokizThemeMode.PURE_BLACK -> colors.amberBright
                            KokizThemeMode.LIGHT -> colors.cyanBright
                        }
                        Icon(
                            imageVector = themeIcon,
                            contentDescription = "Tema değiştir: ${themeMode.label}",
                            tint = themeTint
                        )
                    }

                    if (isSignedIn) {
                        OutlinedButton(
                            onClick = onOpenProfileClick,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, colors.cyan.copy(alpha = 0.45f)),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("member_status_button")
                        ) {
                            ProfileAvatarCircle(
                                avatarPath = avatarPath,
                                initials = memberInitials,
                                size = 24.dp,
                                showEditBadge = false,
                                onClick = null
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = memberBadgeLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.cyanBright,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else {
                        if (currentDestination != KokizDestination.ANA_MENU) {
                            IconButton(
                                onClick = onOpenProfileClick,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("top_profile_button")
                            ) {
                                ProfileAvatarCircle(
                                    avatarPath = avatarPath,
                                    initials = "",
                                    size = 30.dp,
                                    showEditBadge = false,
                                    onClick = null
                                )
                            }
                        }
                        Button(
                            onClick = onSignUpClick,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.violet,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 11.dp, vertical = 8.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("top_sign_up_button")
                        ) {
                            Text(
                                text = stringResource(R.string.action_sign_up),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        OutlinedButton(
                            onClick = onSignInClick,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, colors.surfaceOutline),
                            contentPadding = PaddingValues(horizontal = 11.dp, vertical = 8.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("top_sign_in_button")
                        ) {
                            Text(
                                text = stringResource(R.string.action_sign_in),
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.inkPrimary,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
            HorizontalDivider(
                thickness = 1.dp,
                color = colors.surfaceOutlineSubtle
            )
        }
    }
}

private data class DrawerNavItem(
    val destination: KokizDestination,
    val icon: ImageVector,
    val accent: Color,
    val testTag: String
)

@Composable
fun KokizDrawerSheetContent(
    currentDestination: KokizDestination,
    isSignedIn: Boolean,
    localMember: LocalMemberProfile?,
    isCloudSynced: Boolean,
    activeGapCount: Int,
    onSelectDestination: (KokizDestination) -> Unit,
    onOpenAuthSheet: () -> Unit,
    onCloseDrawer: () -> Unit
) {
    val colors = KokizThemeTokens.colors
    val drawerItems = listOf(
        DrawerNavItem(KokizDestination.AYARLAR, Icons.Rounded.Settings, colors.inkSecondary, "drawer_item_ayarlar"),
        DrawerNavItem(KokizDestination.ANA_MENU, Icons.Rounded.Home, colors.violetBright, "drawer_item_ana_menu"),
        DrawerNavItem(KokizDestination.DERSLERIM, Icons.Rounded.PieChart, colors.cyanBright, "drawer_item_derslerim"),
        DrawerNavItem(KokizDestination.PROFIL, Icons.Rounded.AccountCircle, colors.cyanBright, "drawer_item_profil"),
        DrawerNavItem(KokizDestination.AKIS, Icons.Rounded.Timeline, colors.violet, "drawer_item_akis"),
        DrawerNavItem(KokizDestination.LAB, Icons.Rounded.Science, colors.cyan, "drawer_item_kokiz_lab"),
        DrawerNavItem(KokizDestination.SAHNE_3D, Icons.Rounded.ViewInAr, colors.cyanBright, "drawer_item_sahne_3d"),
        DrawerNavItem(KokizDestination.SOHBET, Icons.AutoMirrored.Rounded.Chat, colors.violetBright, "drawer_item_sohbet"),
        DrawerNavItem(KokizDestination.EKSIKLERIM, Icons.Rounded.TrackChanges, colors.amber, "drawer_item_eksiklerim"),
        DrawerNavItem(KokizDestination.FETIH, Icons.Rounded.Bolt, colors.amberBright, "drawer_item_fetih"),
        DrawerNavItem(KokizDestination.KUTUPHANE, Icons.AutoMirrored.Rounded.MenuBook, colors.cyanBright, "drawer_item_kutuphane"),
        DrawerNavItem(KokizDestination.YARDIM_KVKK, Icons.AutoMirrored.Rounded.HelpOutline, colors.inkSecondary, "drawer_item_yardim_kvkk")
    )

    ModalDrawerSheet(
        drawerContainerColor = colors.obsidianIndigo,
        drawerContentColor = colors.inkPrimary,
        modifier = Modifier
            .fillMaxHeight()
            .width(312.dp)
            .testTag("kokiz_navigation_drawer")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    KokizWordmarkLogo(height = 25.dp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = when {
                            localMember != null -> localMember.fullName
                            isCloudSynced -> "Bulut Üyeliği Aktif"
                            else -> "Misafir Deneme Modu"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSignedIn) colors.cyanBright else colors.amberBright,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onCloseDrawer,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Menüyü kapat",
                        tint = colors.inkTertiary
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = colors.surfaceOutlineSubtle)
            Spacer(modifier = Modifier.height(12.dp))

            drawerItems.forEach { item ->
                val selected = currentDestination == item.destination
                NavigationDrawerItem(
                    label = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.destination.label,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (item.destination == KokizDestination.EKSIKLERIM && activeGapCount > 0) {
                                Surface(
                                    color = colors.amberContainer,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = activeGapCount.toString(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.amberBright,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    },
                    selected = selected,
                    onClick = { onSelectDestination(item.destination) },
                    icon = {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = null,
                            tint = if (selected) colors.violetBright else item.accent
                        )
                    },
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = colors.violetContainer,
                        selectedTextColor = colors.inkPrimary,
                        unselectedContainerColor = Color.Transparent,
                        unselectedTextColor = colors.inkSecondary
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .padding(vertical = 2.dp)
                        .testTag(item.testTag)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = colors.surfaceOutlineSubtle)
            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                color = colors.surfaceCard,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, colors.surfaceOutlineSubtle)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = colors.cyanBright,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isSignedIn) "Sınırsız Üyelik Aktif" else "Ücretsiz Üyelik",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.inkPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (isSignedIn) {
                            "Tüm araçlara sınırsız erişimin açık. Yapay zekâya kişisel adın ve e-postan asla gönderilmez."
                        } else {
                            "Misafir olarak her aracı 1 kez deneyebilir, ücretsiz üye olarak sınırsız devam edebilirsin."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.inkTertiary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = onOpenAuthSheet,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, colors.violet.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("drawer_auth_button")
                    ) {
                        Icon(
                            imageVector = if (isSignedIn) Icons.AutoMirrored.Rounded.Logout else Icons.AutoMirrored.Rounded.Login,
                            contentDescription = null,
                            tint = colors.violetBright,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isSignedIn) "Hesap ve Güvenli Çıkış" else "Üye Ol / Giriş Yap",
                            color = colors.inkPrimary
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KokizAuthSheet(
    initialTab: AuthSheetTab,
    isSignedIn: Boolean,
    localMember: LocalMemberProfile?,
    isCloudSynced: Boolean,
    isLoading: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onRegisterLocal: (
        firstName: String,
        lastName: String,
        email: String,
        password: String,
        ageRaw: String,
        schoolName: String,
        educationLevel: EducationLevel,
        kvkkAccepted: Boolean,
        universityDepartment: String
    ) -> Unit,
    onLoginLocal: (email: String, password: String) -> Unit,
    onGoogleSignIn: () -> Unit,
    onSignOut: () -> Unit,
    onOpenProfile: () -> Unit,
    onContinueGuest: () -> Unit,
    onOpenLegalDocument: (LegalDocumentType) -> Unit,
    onClearError: () -> Unit
) {
    val colors = KokizThemeTokens.colors
    var activeTab by remember(initialTab) { mutableStateOf(initialTab) }

    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var ageRaw by remember { mutableStateOf("") }
    var schoolName by remember { mutableStateOf("") }
    var universityDepartment by remember { mutableStateOf("") }
    var educationLevel by remember { mutableStateOf(EducationLevel.LISE) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var kvkkChecked by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val isGoogleSignInReady = remember(context) {
        runCatching {
            FirebaseApp.getApps(context).isNotEmpty() &&
                context.getString(R.string.default_web_client_id).isNotBlank()
        }.getOrDefault(false)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.obsidianIndigo,
        contentColor = colors.inkPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 12.dp)
        ) {
            if (isSignedIn) {
                // --- SIGNED-IN ACCOUNT OVERVIEW ---
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ProfileAvatarCircle(
                        avatarPath = localMember?.avatarUri,
                        initials = localMember?.let {
                            "${it.firstName.firstOrNull() ?: ""}${it.lastName.firstOrNull() ?: ""}"
                        }.orEmpty(),
                        size = 52.dp,
                        showEditBadge = false,
                        onClick = null
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        if (localMember != null) {
                            Text(
                                text = localMember.fullName,
                                style = MaterialTheme.typography.headlineSmall,
                                color = colors.inkPrimary
                            )
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                KokizWordmarkLogo(height = 18.dp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Bulut Üyesi",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = colors.inkPrimary
                                )
                            }
                        }
                        if (localMember != null) {
                            Text(
                                text = "${localMember.educationLevel.displayLabel} • ${localMember.age} yaş",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.cyanBright
                            )
                            if (localMember.schoolName.isNotBlank()) {
                                Text(
                                    text = localMember.schoolName,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.inkSecondary
                                )
                            }
                        }
                        Text(
                            text = localMember?.maskedEmail ?: "Google ile doğrulanmış oturum",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.inkTertiary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Surface(
                    color = colors.surfaceCard,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, colors.surfaceOutlineSubtle)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = colors.success,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (localMember != null) {
                                    "Yerel Bireysel Üyelik (PBKDF2-SHA256)"
                                } else {
                                    "Bulut Senkronizasyonu Aktif"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.inkPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Akış, kökiz Lab, 3D Lab, kökiz Sohbet ve Sinaptik modüllerine sınırsız erişimin açık. Yapay zekâya gönderilen hiçbir analiz isteğine adın, soyadın, okul adın veya e-posta adresin dahil edilmez.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.inkSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = onOpenProfile,
                    border = BorderStroke(1.dp, colors.cyan.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("sheet_open_profile_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AccountCircle,
                        contentDescription = null,
                        tint = colors.cyanBright,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Profil, Ders Durumu ve Programı Aç", color = colors.inkPrimary)
                }

                if (localMember != null && !isCloudSynced && isGoogleSignInReady) {
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onGoogleSignIn,
                        enabled = !isLoading,
                        border = BorderStroke(1.dp, colors.surfaceOutline),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("İsteğe Bağlı: Google ile Buluta Yedekle", color = colors.inkPrimary)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = onSignOut,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.danger,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("sheet_sign_out_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.action_sign_out), fontWeight = FontWeight.SemiBold)
                }
            } else {
                // --- REGISTER / LOGIN HEADER ---
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(colors.violetContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (activeTab == AuthSheetTab.REGISTER) {
                                Icons.Rounded.PersonAdd
                            } else {
                                Icons.AutoMirrored.Rounded.Login
                            },
                            contentDescription = null,
                            tint = colors.violetBright
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        if (activeTab == AuthSheetTab.REGISTER) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                KokizWordmarkLogo(height = 18.dp)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "'e Ücretsiz Katıl",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = colors.inkPrimary
                                )
                            }
                        } else {
                            Text(
                                text = "Hesabına Giriş Yap",
                                style = MaterialTheme.typography.headlineSmall,
                                color = colors.inkPrimary
                            )
                        }
                        Text(
                            text = "Sınırsız öğrenme • Anonim yapay zekâ koruması",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.cyanBright
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Underline Tab Switcher (skills.sh style)
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AuthTabPill(
                            label = "Üye Ol",
                            selected = activeTab == AuthSheetTab.REGISTER,
                            testTag = "auth_tab_register",
                            onClick = {
                                activeTab = AuthSheetTab.REGISTER
                                onClearError()
                            },
                            modifier = Modifier.weight(1f)
                        )
                        AuthTabPill(
                            label = "Giriş Yap",
                            selected = activeTab == AuthSheetTab.LOGIN,
                            testTag = "auth_tab_login",
                            onClick = {
                                activeTab = AuthSheetTab.LOGIN
                                onClearError()
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    HorizontalDivider(color = colors.surfaceOutlineSubtle)
                }

                Spacer(modifier = Modifier.height(16.dp))

                val fieldColors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.violet,
                    unfocusedBorderColor = colors.surfaceOutline,
                    focusedTextColor = colors.inkPrimary,
                    unfocusedTextColor = colors.inkPrimary,
                    focusedLabelColor = colors.violetBright,
                    unfocusedLabelColor = colors.inkTertiary,
                    cursorColor = colors.cyanBright
                )

                if (activeTab == AuthSheetTab.REGISTER) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = firstName,
                            onValueChange = {
                                firstName = it.take(40)
                                onClearError()
                            },
                            label = { Text("Ad") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                            colors = fieldColors,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("auth_first_name_input")
                        )
                        OutlinedTextField(
                            value = lastName,
                            onValueChange = {
                                lastName = it.take(40)
                                onClearError()
                            },
                            label = { Text("Soyad") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                            colors = fieldColors,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("auth_last_name_input")
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = ageRaw,
                            onValueChange = {
                                ageRaw = it.filter { ch -> ch.isDigit() }.take(2)
                                onClearError()
                            },
                            label = { Text("Yaş") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = fieldColors,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .width(92.dp)
                                .testTag("auth_age_input")
                        )

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Eğitim Kademesi",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.inkTertiary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                EducationLevel.entries.forEach { level ->
                                    val selected = educationLevel == level
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            educationLevel = level
                                            onClearError()
                                        },
                                        label = {
                                            Text(
                                                text = level.displayLabel,
                                                style = MaterialTheme.typography.labelMedium,
                                                maxLines = 1
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = colors.cyanContainer,
                                            selectedLabelColor = colors.cyanBright,
                                            containerColor = colors.obsidianBase,
                                            labelColor = colors.inkSecondary
                                        ),
                                        modifier = Modifier.testTag("auth_level_${level.key}")
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = schoolName,
                        onValueChange = {
                            schoolName = it.take(80)
                            onClearError()
                        },
                        label = { Text("Okul Adı") },
                        placeholder = {
                            Text(
                                text = if (educationLevel == EducationLevel.LISE) {
                                    "Örn: Atatürk Anadolu Lisesi"
                                } else {
                                    "Örn: İstanbul Teknik Üniversitesi"
                                },
                                color = colors.inkTertiary
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.School,
                                contentDescription = null,
                                tint = colors.inkTertiary
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_school_name_input")
                    )

                    if (educationLevel == EducationLevel.UNIVERSITE) {
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = universityDepartment,
                            onValueChange = {
                                universityDepartment = it.take(80)
                                onClearError()
                            },
                            label = { Text("Bölüm (Üniversite)") },
                            placeholder = {
                                Text(
                                    text = "Örn: Bilgisayar Mühendisliği",
                                    color = colors.inkTertiary
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                            colors = fieldColors,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_department_input")
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                }

                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it.take(120)
                        onClearError()
                    },
                    label = { Text("E-posta adresi") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    colors = fieldColors,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("auth_email_input")
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it.take(72)
                        onClearError()
                    },
                    label = { Text("Şifre") },
                    supportingText = if (activeTab == AuthSheetTab.REGISTER) {
                        {
                            Text(
                                text = "En az 8 karakter, bir harf ve bir rakam. Şifren yerel olarak tuzlanıp özetlenir.",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.inkTertiary
                            )
                        }
                    } else null,
                    singleLine = true,
                    visualTransformation = if (passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        IconButton(
                            onClick = { passwordVisible = !passwordVisible },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = if (passwordVisible) {
                                    Icons.Rounded.VisibilityOff
                                } else {
                                    Icons.Rounded.Visibility
                                },
                                contentDescription = if (passwordVisible) "Şifreyi gizle" else "Şifreyi göster",
                                tint = colors.inkTertiary
                            )
                        }
                    },
                    colors = fieldColors,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("auth_password_input")
                )

                if (activeTab == AuthSheetTab.REGISTER) {
                    Spacer(modifier = Modifier.height(12.dp))

                    // Mandatory KVKK Aydınlatma & Açık Rıza Consent Checkbox
                    Surface(
                        color = colors.surfaceCard,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            1.dp,
                            if (kvkkChecked) colors.violet.copy(alpha = 0.55f) else colors.surfaceOutline
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Checkbox(
                                checked = kvkkChecked,
                                onCheckedChange = {
                                    kvkkChecked = it
                                    onClearError()
                                },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = colors.violet,
                                    uncheckedColor = colors.inkTertiary,
                                    checkmarkColor = Color.White
                                ),
                                modifier = Modifier.testTag("auth_kvkk_checkbox")
                            )
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(top = 6.dp, end = 6.dp)
                            ) {
                                Text(
                                    text = "KVKK Aydınlatma Metni ve Açık Rıza Onayı",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.cyanBright,
                                    textDecoration = TextDecoration.Underline,
                                    modifier = Modifier
                                        .clickable {
                                            onOpenLegalDocument(LegalDocumentType.KVKK_AYDINLATMA)
                                        }
                                        .testTag("auth_open_kvkk_link")
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "Okudum, anladım ve kabul ediyorum. Adım ve soyadım yapay zekâ isteklerine gönderilmeden anonim analiz yapılmasına açık rıza veriyorum.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.inkSecondary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    AiTransparencyBadge(compact = true)
                }

                if (!errorMessage.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        color = colors.dangerContainer,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, colors.danger.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.inkPrimary,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = {
                        if (activeTab == AuthSheetTab.REGISTER) {
                            onRegisterLocal(
                                firstName,
                                lastName,
                                email,
                                password,
                                ageRaw,
                                schoolName,
                                educationLevel,
                                kvkkChecked,
                                universityDepartment
                            )
                        } else {
                            onLoginLocal(email, password)
                        }
                    },
                    enabled = !isLoading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.violet,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("auth_primary_submit_button")
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = if (activeTab == AuthSheetTab.REGISTER) {
                                Icons.Rounded.Lock
                            } else {
                                Icons.AutoMirrored.Rounded.Login
                            },
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (activeTab == AuthSheetTab.REGISTER) {
                                "Ücretsiz Hesap Oluştur"
                            } else {
                                "Giriş Yap"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                if (isGoogleSignInReady) {
                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            color = colors.surfaceOutlineSubtle
                        )
                        Text(
                            text = "veya",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.inkTertiary,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            color = colors.surfaceOutlineSubtle
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedButton(
                        onClick = onGoogleSignIn,
                        enabled = !isLoading,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, colors.surfaceOutline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("google_sign_in_button")
                    ) {
                        Text(
                            text = stringResource(R.string.action_google_continue),
                            color = colors.inkPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                TextButton(
                    onClick = onContinueGuest,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .testTag("guest_demo_continue_button")
                ) {
                    Text(
                        text = stringResource(R.string.action_guest_continue),
                        color = colors.inkTertiary
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text("Kapat", color = colors.inkTertiary)
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun AuthTabPill(
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = KokizThemeTokens.colors
    Column(
        modifier = modifier
            .height(44.dp)
            .clickable(onClick = onClick)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = if (selected) colors.inkPrimary else colors.inkTertiary
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(if (selected) colors.violetBright else Color.Transparent)
        )
    }
}

@Composable
fun KokizCard(
    modifier: Modifier = Modifier,
    borderColor: Color = KokizThemeTokens.colors.surfaceOutlineSubtle,
    containerColor: Color = KokizThemeTokens.colors.surfaceCard,
    contentPadding: PaddingValues = PaddingValues(20.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun AccentTag(
    text: String,
    accentColor: Color,
    containerColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = containerColor,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.25f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = accentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun AiDisclaimerStrip(modifier: Modifier = Modifier) {
    AiTransparencyBadge(
        modifier = modifier,
        compact = true
    )
}

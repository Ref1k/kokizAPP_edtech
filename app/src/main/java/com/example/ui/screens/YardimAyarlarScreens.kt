package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Cookie
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DemoSeedData
import com.example.data.model.GuestTrialFeature
import com.example.data.model.KokizThemeMode
import com.example.data.model.LegalDocumentType
import com.example.data.notifications.KokizNotificationHelper
import com.example.ui.components.AccentTag
import com.example.ui.components.KokizCard
import com.example.ui.components.LegalSecurityCenterCard
import com.example.ui.theme.KokizThemeTokens
import com.example.viewmodel.KokizUiState

@Composable
fun YardimKvkkScreen(
    kvkkConsent: Boolean,
    analyticsCookiesEnabled: Boolean,
    onToggleKvkkConsent: (Boolean) -> Unit,
    onOpenLegalDocument: (LegalDocumentType) -> Unit
) {
    val colors = KokizThemeTokens.colors
    var expandedId by remember { mutableStateOf<String?>(DemoSeedData.faqItems.first().id) }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 660.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 20.dp)
        ) {
            AccentTag(
                text = "YARDIM VE VERİ KORUMA",
                accentColor = colors.cyanBright,
                containerColor = colors.cyanContainer
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Yasal ve Güvenlik Merkezi",
                style = MaterialTheme.typography.headlineMedium,
                color = colors.inkPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "KVKK aydınlatma metni, gizlilik politikası, çerez yönetimi ve yapay zekâ şeffaflık standartlarını buradan inceleyebilirsin.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkSecondary
            )

            Spacer(modifier = Modifier.height(20.dp))

            LegalSecurityCenterCard(
                kvkkConsent = kvkkConsent,
                analyticsCookiesEnabled = analyticsCookiesEnabled,
                onToggleKvkkConsent = onToggleKvkkConsent,
                onOpenDocument = onOpenLegalDocument
            )

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "SIK SORULAN SORULAR",
                style = MaterialTheme.typography.labelSmall,
                color = colors.violetBright
            )
            Spacer(modifier = Modifier.height(12.dp))

            KokizCard(contentPadding = PaddingValues(0.dp)) {
                DemoSeedData.faqItems.forEachIndexed { idx, faq ->
                    val expanded = expandedId == faq.id
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expandedId = if (expanded) null else faq.id }
                            .padding(horizontal = 20.dp, vertical = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = faq.question,
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.inkPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Icon(
                                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = null,
                                tint = colors.violetBright
                            )
                        }
                        AnimatedVisibility(visible = expanded) {
                            Text(
                                text = faq.answer,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.inkSecondary,
                                modifier = Modifier.padding(top = 10.dp)
                            )
                        }
                    }
                    if (idx < DemoSeedData.faqItems.lastIndex) {
                        HorizontalDivider(color = colors.surfaceOutlineSubtle)
                    }
                }
            }

            Spacer(modifier = Modifier.height(36.dp))
        }
    }
}

@Composable
fun AyarlarScreen(
    state: KokizUiState,
    onSelectThemeMode: (KokizThemeMode) -> Unit,
    onSetNotificationsEnabled: (Boolean, Boolean) -> Unit,
    onOpenProfile: () -> Unit,
    onToggleKvkkConsent: (Boolean) -> Unit,
    onOpenAuthSheet: () -> Unit,
    onOpenLegalDocument: (LegalDocumentType) -> Unit,
    onResetGuestDemo: () -> Unit
) {
    val colors = KokizThemeTokens.colors
    val context = LocalContext.current

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onSetNotificationsEnabled(granted, granted)
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 660.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 20.dp)
        ) {
            Text(
                text = "Ayarlar",
                style = MaterialTheme.typography.headlineMedium,
                color = colors.inkPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Tema görünümü, bildirim izinleri, hesap güvenliği ve KVKK tercihleri.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkSecondary
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Theme Mode Card (Sıcak Keten / Tam Siyah / Aydınlık)
            KokizCard {
                Text(
                    text = "Görünüm Teması",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.inkPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Varsayılan Sıcak Keten, yüksek kontrastlı Tam Siyah veya ferah Aydınlık görünüm arasında dilediğin an geçiş yap.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkSecondary
                )
                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    color = colors.obsidianIndigo,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, colors.surfaceOutlineSubtle)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(5.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ThemeModePill(
                            label = KokizThemeMode.WARM_LINEN.label,
                            icon = Icons.Rounded.Palette,
                            selected = state.themeMode == KokizThemeMode.WARM_LINEN,
                            testTag = "settings_theme_linen",
                            onClick = { onSelectThemeMode(KokizThemeMode.WARM_LINEN) },
                            modifier = Modifier.weight(1f)
                        )
                        ThemeModePill(
                            label = KokizThemeMode.PURE_BLACK.label,
                            icon = Icons.Rounded.DarkMode,
                            selected = state.themeMode == KokizThemeMode.PURE_BLACK,
                            testTag = "settings_theme_dark",
                            onClick = { onSelectThemeMode(KokizThemeMode.PURE_BLACK) },
                            modifier = Modifier.weight(1f)
                        )
                        ThemeModePill(
                            label = KokizThemeMode.LIGHT.label,
                            icon = Icons.Rounded.LightMode,
                            selected = state.themeMode == KokizThemeMode.LIGHT,
                            testTag = "settings_theme_light",
                            onClick = { onSelectThemeMode(KokizThemeMode.LIGHT) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Notifications Preference Card
            KokizCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = colors.cyanBright,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Çalışma ve Program Bildirimleri",
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.inkPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Hatırlatma saati: ${state.reminderTime} • Program ve eksik onarım bildirimlerini yönet.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.inkSecondary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Switch(
                        checked = state.notificationsEnabled,
                        onCheckedChange = { enable ->
                            if (enable) {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    !KokizNotificationHelper.hasNotificationPermission(context)
                                ) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    onSetNotificationsEnabled(true, true)
                                }
                            } else {
                                onSetNotificationsEnabled(false, true)
                            }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = colors.violet
                        ),
                        modifier = Modifier.testTag("settings_notifications_switch")
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Account / Membership Card
            KokizCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.AccountCircle,
                        contentDescription = null,
                        tint = if (state.isMemberSignedIn) colors.cyanBright else colors.violetBright,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = when {
                                state.localMember != null -> state.localMember.fullName
                                state.isCloudSynced -> "Bulut Üyesi Oturumu Açık"
                                else -> "Misafir Deneme Modu"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.inkPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = when {
                                state.localMember != null -> "${state.localMember.educationLevel.displayLabel} • ${state.localMember.age} yaş • ${state.localMember.maskedEmail}"
                                state.isCloudSynced -> "Verilerin Google hesabınla güvenli bulut veritabanında eşleniyor."
                                else -> "Her aracı 1 kez ücretsiz deneyebilirsin (${state.guestUsedFeatures.size}/${GuestTrialFeature.entries.size} denendi)."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.inkSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedButton(
                    onClick = onOpenProfile,
                    border = BorderStroke(1.dp, colors.cyan.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("settings_open_profile_button")
                ) {
                    Text("Profil, Fotoğraf ve Programı Aç", color = colors.inkPrimary)
                }

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = onOpenAuthSheet,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (state.isMemberSignedIn) colors.surfaceHighlight else colors.violet,
                        contentColor = if (state.isMemberSignedIn) colors.inkPrimary else Color.White
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("settings_auth_button")
                ) {
                    Icon(
                        imageVector = if (state.isMemberSignedIn) Icons.AutoMirrored.Rounded.Logout else Icons.AutoMirrored.Rounded.Login,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (state.isMemberSignedIn) "Hesap ve Güvenli Çıkış" else "Ücretsiz Üye Ol / Giriş Yap")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // KVKK Consent Card
            KokizCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = colors.cyanBright,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.kvkk_consent_label),
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.inkPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Açık olduğunda Akış, kökiz Lab ve Sohbet analizleri adın ve soyadın gönderilmeden tamamen anonim yürütülür.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.inkSecondary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Switch(
                        checked = state.kvkkConsent,
                        onCheckedChange = onToggleKvkkConsent,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = colors.violet
                        ),
                        modifier = Modifier.testTag("settings_kvkk_switch")
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = colors.surfaceOutlineSubtle)
                Spacer(modifier = Modifier.height(14.dp))

                OutlinedButton(
                    onClick = { onOpenLegalDocument(LegalDocumentType.CEREZ_TERCIHLERI) },
                    border = BorderStroke(1.dp, colors.surfaceOutline),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("settings_cookies_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Cookie,
                        contentDescription = null,
                        tint = colors.amberBright,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Çerez ve Yasal Tercihleri Yönet", color = colors.inkPrimary)
                }
            }

            if (!state.isMemberSignedIn) {
                Spacer(modifier = Modifier.height(16.dp))
                KokizCard {
                    Text(
                        text = "Misafir Demo Oturumu",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.inkPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Örnek eksikleri, Sinaptik skorlarını ve misafir tek deneme haklarını başlangıç haline döndürebilirsin.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.inkSecondary
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedButton(
                        onClick = onResetGuestDemo,
                        border = BorderStroke(1.dp, colors.surfaceOutline),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_reset_demo_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RestartAlt,
                            contentDescription = null,
                            tint = colors.amberBright,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Demo Verilerini ve Denemeleri Sıfırla", color = colors.inkPrimary)
                    }
                }
            }

            Spacer(modifier = Modifier.height(36.dp))
        }
    }
}

@Composable
private fun ThemeModePill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = KokizThemeTokens.colors
    Surface(
        onClick = onClick,
        color = if (selected) colors.violetContainer else Color.Transparent,
        shape = RoundedCornerShape(12.dp),
        border = if (selected) BorderStroke(1.dp, colors.violet.copy(alpha = 0.55f)) else null,
        modifier = modifier
            .height(60.dp)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) colors.violetBright else colors.inkTertiary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) colors.inkPrimary else colors.inkTertiary,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

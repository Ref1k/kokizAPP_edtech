package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Cookie
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.GuestTrialFeature
import com.example.data.model.LegalDocumentType
import com.example.ui.theme.KokizThemeTokens

/**
 * Refined AI Transparency Badge carrying the required clear notice.
 */
@Composable
fun AiTransparencyBadge(
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val colors = KokizThemeTokens.colors
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = colors.amberContainer.copy(alpha = 0.52f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, colors.amber.copy(alpha = 0.32f))
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (compact) 14.dp else 16.dp,
                vertical = if (compact) 11.dp else 14.dp
            ),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(colors.amber.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = colors.amberBright,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                if (!compact) {
                    Text(
                        text = stringResource(R.string.ai_disclaimer_title),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.amberBright
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }
                Text(
                    text = stringResource(R.string.ai_disclaimer_body),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkSecondary
                )
            }
        }
    }
}

/**
 * Complete Publish-Ready Legal & Security Center card for Landing footer and Help/KVKK screen.
 */
@Composable
fun LegalSecurityCenterCard(
    kvkkConsent: Boolean,
    analyticsCookiesEnabled: Boolean,
    onToggleKvkkConsent: (Boolean) -> Unit,
    onOpenDocument: (LegalDocumentType) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = KokizThemeTokens.colors
    KokizCard(
        modifier = modifier.testTag("legal_security_center_card"),
        borderColor = colors.surfaceOutline,
        contentPadding = PaddingValues(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.cyanContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.VerifiedUser,
                    contentDescription = null,
                    tint = colors.cyanBright,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = stringResource(R.string.kvkk_section_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.inkPrimary
                )
                Text(
                    text = "Şeffaf veri koruma, çerez kontrolü ve güvenli oturum ilkeleri",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkTertiary
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // AI Transparency Badge
        AiTransparencyBadge()

        Spacer(modifier = Modifier.height(16.dp))

        // KVKK Consent Toggle Surface
        Surface(
            color = colors.obsidianIndigo,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, colors.surfaceOutlineSubtle)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.kvkk_consent_label),
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.inkPrimary
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = stringResource(R.string.kvkk_consent_sub),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.inkTertiary
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Switch(
                    checked = kvkkConsent,
                    onCheckedChange = onToggleKvkkConsent,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = colors.violet,
                        uncheckedThumbColor = colors.inkTertiary,
                        uncheckedTrackColor = colors.surfaceHighlight
                    ),
                    modifier = Modifier.testTag("legal_kvkk_consent_switch")
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Interactive Legal Document Links
        Surface(
            color = colors.obsidianIndigo,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, colors.surfaceOutlineSubtle)
        ) {
            Column {
                LegalRowItem(
                    icon = Icons.Rounded.Policy,
                    title = "KVKK Aydınlatma ve Açık Rıza Metni",
                    badge = "Zorunlu Bilgilendirme",
                    accent = colors.violetBright,
                    testTag = "legal_row_kvkk",
                    onClick = { onOpenDocument(LegalDocumentType.KVKK_AYDINLATMA) }
                )
                HorizontalDivider(color = colors.surfaceOutlineSubtle)
                LegalRowItem(
                    icon = Icons.Rounded.Lock,
                    title = "Gizlilik Politikası",
                    badge = "Anonim AI Hattı",
                    accent = colors.cyanBright,
                    testTag = "legal_row_privacy",
                    onClick = { onOpenDocument(LegalDocumentType.GIZLILIK_POLITIKASI) }
                )
                HorizontalDivider(color = colors.surfaceOutlineSubtle)
                LegalRowItem(
                    icon = Icons.Rounded.Gavel,
                    title = "Kullanım Koşulları",
                    badge = "Eğitim Lisansı",
                    accent = colors.inkSecondary,
                    testTag = "legal_row_terms",
                    onClick = { onOpenDocument(LegalDocumentType.KULLANIM_KOSULLARI) }
                )
                HorizontalDivider(color = colors.surfaceOutlineSubtle)
                LegalRowItem(
                    icon = Icons.Rounded.Cookie,
                    title = "Çerez Tercihleri",
                    badge = if (analyticsCookiesEnabled) "Zorunlu + Analitik" else "Yalnızca Zorunlu",
                    accent = colors.amberBright,
                    testTag = "legal_row_cookies",
                    onClick = { onOpenDocument(LegalDocumentType.CEREZ_TERCIHLERI) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Security Standards Summary
        Surface(
            color = colors.obsidianBase,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, colors.surfaceOutlineSubtle)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Description,
                        contentDescription = null,
                        tint = colors.cyanBright,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "AKTİF GÜVENLİK STANDARTLARI",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.cyanBright
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                SecurityStandardBullet("İstemci tarafı girdi doğrulama ve zararlı içerik arındırma")
                SecurityStandardBullet("Tuzlanmış PBKDF2-SHA256 yerel şifre koruması ve maskeleme")
                SecurityStandardBullet("Yapay zekâ isteklerinden ad, soyad ve e-posta izolasyonu")
                SecurityStandardBullet("Kontrollü yerel ve bulut oturum yönetimi")
            }
        }
    }
}

@Composable
private fun LegalRowItem(
    icon: ImageVector,
    title: String,
    badge: String,
    accent: Color,
    testTag: String,
    onClick: () -> Unit
) {
    val colors = KokizThemeTokens.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.inkPrimary
                )
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.inkTertiary
                )
            }
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = "İncele",
            tint = colors.inkTertiary,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun SecurityStandardBullet(text: String) {
    val colors = KokizThemeTokens.colors
    Row(
        modifier = Modifier.padding(vertical = 3.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = colors.success,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(14.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = colors.inkSecondary
        )
    }
}

/**
 * Full readable modal sheet for KVKK, Privacy Policy, Terms of Use, and Cookie Preferences.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LegalDocumentSheet(
    documentType: LegalDocumentType,
    analyticsCookiesEnabled: Boolean,
    onToggleAnalyticsCookies: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = KokizThemeTokens.colors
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
            AccentTag(
                text = "YASAL VE GÜVENLİK MERKEZİ",
                accentColor = colors.cyanBright,
                containerColor = colors.cyanContainer
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = documentType.title,
                style = MaterialTheme.typography.headlineSmall,
                color = colors.inkPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = documentType.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkTertiary
            )

            Spacer(modifier = Modifier.height(18.dp))
            HorizontalDivider(color = colors.surfaceOutlineSubtle)
            Spacer(modifier = Modifier.height(16.dp))

            when (documentType) {
                LegalDocumentType.KVKK_AYDINLATMA -> {
                    LegalSectionParagraph(
                        heading = "1. Veri Sorumlusu ve İşleme Amacı",
                        body = "kökiz öğrenme uygulaması kapsamında paylaştığın ad, soyad ve e-posta bilgileri yalnızca bireysel üyelik hesabını cihazında yönetmek, öğrenme ilerlemeni saklamak ve oturum güvenliğini sağlamak amacıyla 6698 sayılı Kişisel Verilerin Korunması Kanunu (KVKK) ilkelerine uygun olarak işlenir."
                    )
                    LegalSectionParagraph(
                        heading = "2. Yapay Zekâ İsteklerinde Tam Anonimleştirme",
                        body = "Akış, kökiz Lab ve kökiz Sohbet modüllerinde yapay zekâya iletilen akıl yürütme metinlerine adın, soyadın, e-posta adresin veya hesap kimliğin kesinlikle eklenmez. Tüm teşhis istekleri kimlik bilgisinden arındırılmış bağlamla yürütülür."
                    )
                    LegalSectionParagraph(
                        heading = "3. Açık Rıza ve Hakların",
                        body = "Anonim yapay zekâ teşhisi için verdiğin açık rızayı Ayarlar veya Yardım / KVKK bölümünden dilediğin zaman geri çekebilir, yerel oturumunu kapatabilir veya demo verilerini sıfırlayabilirsin. KVKK madde 11 kapsamındaki bilgi talep etme ve silme hakların saklıdır."
                    )
                }

                LegalDocumentType.GIZLILIK_POLITIKASI -> {
                    LegalSectionParagraph(
                        heading = "Veri Minimizasyonu İlkesi",
                        body = "kökiz yalnızca öğrenme deneyimini sürdürmek için gerekli asgari bilgileri toplar. Üye olmadan misafir modunda her aracı 1 kez kimlik paylaşmadan deneyebilirsin."
                    )
                    LegalSectionParagraph(
                        heading = "Şifre Güvenliği ve Saklama",
                        body = "Bireysel üyelik şifrelerin düz metin olarak hiçbir yerde saklanmaz. Şifreler her kullanıcı için rastgele üretilmiş tuz (salt) ile PBKDF2-HMAC-SHA256 algoritmasıyla tek yönlü özetlenerek cihazındaki yerel veritabanında korunur."
                    )
                    LegalSectionParagraph(
                        heading = "İsteğe Bağlı Bulut Senkronizasyonu",
                        body = "Google ile giriş yapmayı seçersen yalnızca öğrenme ilerlemen (teşhis edilen kavram yanılgıları, yer imleri ve Sinaptik rekorları) kullanıcı kimliğine izole edilmiş güvenlik kurallarıyla saklanır."
                    )
                }

                LegalDocumentType.KULLANIM_KOSULLARI -> {
                    LegalSectionParagraph(
                        heading = "Eğitim ve Bireysel Kullanım Kapsamı",
                        body = "kökiz; Türev, Newton'un Hareket Yasaları ve benzeri ders konularında kavram yanılgılarını fark etmene yardımcı olmak için tasarlanmış bireysel bir öğrenme asistanıdır."
                    )
                    LegalSectionParagraph(
                        heading = "Yapay Zekâ İçerik Sorumluluğu",
                        body = "kökiz yapay zekâ destekli bir öğrenme asistanıdır; ürettiği analizler hata yapabilir. Kritik akademik kararlarda ve sınav hazırlık süreçlerinde ders kitapları ve öğretmen rehberliğiyle doğrulama önerilir."
                    )
                    LegalSectionParagraph(
                        heading = "Misafir Deneme ve Ücretsiz Üyelik",
                        body = "Misafir kullanıcılar her öğrenme modülünü 1 kez deneyimleyebilir. Ücretsiz bireysel üyelik oluşturarak tüm araçları sınırsız kullanabilirsin."
                    )
                }

                LegalDocumentType.CEREZ_TERCIHLERI -> {
                    Text(
                        text = "Uygulama içi yerel depolama ve tercih verilerini aşağıdan yönetebilirsin.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.inkSecondary
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    Surface(
                        color = colors.surfaceCard,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, colors.surfaceOutline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Zorunlu Oturum ve Güvenlik Verileri",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.inkPrimary
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "Üyelik oturumu, KVKK onay durumu ve deneme sayacının çalışması için gereklidir. Kapatılamaz.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.inkTertiary
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Switch(
                                checked = true,
                                onCheckedChange = null,
                                enabled = false
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Surface(
                        color = colors.surfaceCard,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, colors.surfaceOutline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Analitik ve Deneyim İyileştirme Tercihi",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.inkPrimary
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "Hangi öğrenme modüllerinin daha faydalı olduğunu anonim olarak ölçmemize yardımcı olur. Tamamen isteğe bağlıdır.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.inkTertiary
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Switch(
                                checked = analyticsCookiesEnabled,
                                onCheckedChange = onToggleAnalyticsCookies,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = colors.violet
                                ),
                                modifier = Modifier.testTag("cookie_analytics_switch")
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.violet,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Anladım ve Kapat", fontWeight = FontWeight.SemiBold)
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun LegalSectionParagraph(
    heading: String,
    body: String
) {
    val colors = KokizThemeTokens.colors
    Column(modifier = Modifier.padding(bottom = 16.dp)) {
        Text(
            text = heading,
            style = MaterialTheme.typography.titleSmall,
            color = colors.violetBright
        )
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.inkSecondary
        )
    }
}

/**
 * Calm, natural, non-intrusive bottom sheet shown when a guest attempts a 2nd trial of a feature.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuestTrialLimitSheet(
    feature: GuestTrialFeature,
    onSignUpClick: () -> Unit,
    onSignInClick: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = KokizThemeTokens.colors
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.obsidianIndigo,
        contentColor = colors.inkPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.violetContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PersonAdd,
                        contentDescription = null,
                        tint = colors.violetBright,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    AccentTag(
                        text = "DENEYİMLENEN ARAÇ: ${feature.displayName.uppercase()}",
                        accentColor = colors.cyanBright,
                        containerColor = colors.cyanContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.guest_limit_headline),
                style = MaterialTheme.typography.headlineSmall,
                color = colors.inkPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.guest_limit_message),
                style = MaterialTheme.typography.bodyLarge,
                color = colors.inkSecondary
            )

            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                color = colors.surfaceCard,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, colors.surfaceOutlineSubtle)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SecurityStandardBullet("Akış, kökiz Lab, Sinaptik, 3D Sahne ve Sohbet sınırsız açılır")
                    SecurityStandardBullet("Eksiklerim haritan ve ilerlemen hesabında güvenle saklanır")
                    SecurityStandardBullet("Yapay zekâ analizlerinde adın ve soyadın kesinlikle paylaşılmaz")
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = onSignUpClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.violet,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("guest_limit_signup_cta")
            ) {
                Text(
                    text = "Ücretsiz Üye Ol",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = onSignInClick,
                border = BorderStroke(1.dp, colors.surfaceOutline),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("guest_limit_signin_cta")
            ) {
                Text("Zaten üyeyim, giriş yap", color = colors.inkPrimary)
            }

            Spacer(modifier = Modifier.height(6.dp))

            TextButton(
                onClick = onDismiss,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text("Şimdilik kapat", color = colors.inkTertiary)
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

/**
 * Subtle, friendly inline invitation card placed softly inside a tool after its 1 free guest trial is completed.
 */
@Composable
fun GuestTrialInlineBanner(
    featureName: String,
    onSignUpClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = KokizThemeTokens.colors
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("guest_inline_limit_banner"),
        color = colors.violetContainer.copy(alpha = 0.65f),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, colors.violet.copy(alpha = 0.42f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "$featureName ücretsiz denemeni tamamladın",
                style = MaterialTheme.typography.titleSmall,
                color = colors.violetBright
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = stringResource(R.string.guest_limit_message),
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkSecondary
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onSignUpClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.violet,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                modifier = Modifier.height(48.dp)
            ) {
                Text("Ücretsiz Üye Ol", fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

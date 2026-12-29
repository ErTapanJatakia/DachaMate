package com.dachamate.app.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.dachamate.app.R
import com.dachamate.app.ui.theme.LocalDachaMateColors

internal data class StatementSection(
    val heading: String,
    val body: String,
)

internal data class LegalContactInfo(
    val title: String,
    val name: String,
    val email: String,
    val phone: String,
    val phoneUri: String,
    val website: String,
)

@Composable
fun PrivacyStatementDialog(onDismiss: () -> Unit) {
    val russian = stringResource(R.string.legal_language) == "ru"
    LegalStatementDialog(
        title = stringResource(R.string.privacy_policy_title),
        metaLines = if (russian) PRIVACY_META_RU else PRIVACY_META_EN,
        sections = if (russian) PRIVACY_SECTIONS_RU else PRIVACY_SECTIONS_EN,
        contacts = if (russian) PRIVACY_CONTACTS_RU else PRIVACY_CONTACTS_EN,
        headerIcon = Icons.Filled.Shield,
        isRussian = russian,
        testTag = "privacy_statement_dialog",
        onDismiss = onDismiss,
    )
}

@Composable
fun AccessibilityStatementDialog(onDismiss: () -> Unit) {
    val russian = stringResource(R.string.legal_language) == "ru"
    LegalStatementDialog(
        title = stringResource(R.string.accessibility_statement_title),
        metaLines = if (russian) ACCESSIBILITY_META_RU else ACCESSIBILITY_META_EN,
        sections = if (russian) ACCESSIBILITY_SECTIONS_RU else ACCESSIBILITY_SECTIONS_EN,
        contacts = if (russian) ACCESSIBILITY_CONTACTS_RU else ACCESSIBILITY_CONTACTS_EN,
        headerIcon = Icons.Filled.AccessibilityNew,
        isRussian = russian,
        testTag = "accessibility_statement_dialog",
        onDismiss = onDismiss,
        showWcagBadge = true,
    )
}

@Composable
private fun LegalStatementDialog(
    title: String,
    metaLines: List<String>,
    sections: List<StatementSection>,
    contacts: List<LegalContactInfo>,
    headerIcon: ImageVector,
    isRussian: Boolean,
    testTag: String,
    onDismiss: () -> Unit,
    showWcagBadge: Boolean = false,
) {
    val context = LocalContext.current
    val semantic = LocalDachaMateColors.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                // Constrain the dialog's available height before measuring the weighted body.
                .fillMaxHeight(0.9f)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .widthIn(max = 720.dp)
                    // Dialog windows can provide an unbounded vertical maximum when
                    // usePlatformDefaultWidth is disabled. A real minimum height keeps
                    // the weighted body from consuming the dismissal footer.
                    .heightIn(min = 320.dp, max = 760.dp)
                    .testTag(testTag),
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 3.dp,
                shadowElevation = 8.dp,
                border = BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (semantic.isDark) 0.36f else 0.2f),
                ),
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 20.dp, end = 8.dp, top = 16.dp, bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = headerIcon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .weight(1f)
                                .semantics { heading() },
                        )
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = stringResource(R.string.cancel),
                            )
                        }
                    }

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.22f),
                    )

                    // Scrollable body
                    SelectionContainer(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 20.dp, vertical = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            // Metadata pill block
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    metaLines.forEach { line ->
                                        Text(
                                            text = line,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }

                            if (showWcagBadge) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                    border = BorderStroke(
                                        1.dp,
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                                    ),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        Text(
                                            text = stringResource(R.string.wcag_badge_title),
                                            color = MaterialTheme.colorScheme.primary,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.semantics { heading() },
                                        )
                                        Text(
                                            text = stringResource(R.string.wcag_badge_status),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            style = MaterialTheme.typography.bodySmall,
                                            textAlign = TextAlign.Center,
                                        )
                                    }
                                }
                            }

                            sections.forEach { section ->
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Text(
                                        text = section.heading,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.semantics { heading() },
                                    )
                                    Text(
                                        text = section.body,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }

                            contacts.forEach { contact ->
                                LegalContactCard(
                                    contact = contact,
                                    isRussian = isRussian,
                                    context = context,
                                )
                            }

                            if (showWcagBadge) {
                                Spacer(Modifier.height(6.dp))
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Image(
                                        painter = painterResource(R.drawable.wcag_22_aa_gold),
                                        contentDescription = stringResource(R.string.wcag_badge_title),
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .widthIn(min = 140.dp, max = 220.dp)
                                            .fillMaxWidth(0.58f)
                                            .aspectRatio(368f / 130f)
                                            .testTag("accessibility_wcag_badge"),
                                    )
                                    Text(
                                        text = stringResource(R.string.wcag_badge_status),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        style = MaterialTheme.typography.labelSmall,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }

                            Spacer(Modifier.height(4.dp))
                        }
                    }

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.22f),
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        Button(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("legal_statement_dismiss"),
                        ) {
                            Text(stringResource(R.string.cancel))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegalContactCard(
    contact: LegalContactInfo,
    isRussian: Boolean,
    context: Context,
) {
    val semantic = LocalDachaMateColors.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (semantic.isDark) 0.55f else 0.45f),
        ),
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (semantic.isDark) 0.35f else 0.22f),
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = contact.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .padding(bottom = 4.dp)
                    .semantics { heading() },
            )
            ContactDetailRow(
                icon = Icons.Filled.Person,
                label = if (isRussian) "Имя" else "Name",
                value = contact.name,
                onClick = null,
            )
            ContactDetailRow(
                icon = Icons.Filled.Email,
                label = if (isRussian) "Эл. почта" else "Email",
                value = contact.email,
                onClick = { launchExternalIntent(context, Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${contact.email}"))) },
            )
            ContactDetailRow(
                icon = Icons.Filled.Phone,
                label = if (isRussian) "Телефон" else "Phone",
                value = contact.phone,
                onClick = { launchExternalIntent(context, Intent(Intent.ACTION_DIAL, Uri.parse("tel:${contact.phoneUri}"))) },
            )
            ContactDetailRow(
                icon = Icons.Filled.Public,
                label = if (isRussian) "Сайт" else "Website",
                value = contact.website,
                onClick = { launchExternalIntent(context, Intent(Intent.ACTION_VIEW, Uri.parse(contact.website))) },
            )
        }
    }
}

@Composable
private fun ContactDetailRow(
    icon: ImageVector,
    label: String,
    value: String,
    onClick: (() -> Unit)?,
) {
    val rowModifier = if (onClick != null) {
        Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(role = Role.Button, onClickLabel = "$label: $value", onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 6.dp)
    } else {
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 4.dp)
    }

    Row(
        modifier = rowModifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (onClick != null) FontWeight.Medium else FontWeight.Normal,
                color = if (onClick != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                textDecoration = if (onClick != null) TextDecoration.Underline else TextDecoration.None,
            )
        }
    }
}

private fun launchExternalIntent(context: Context, intent: Intent) {
    runCatching {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }
}

// ---------------------------------------------------------------------------
// Privacy / Data Processing Content
// ---------------------------------------------------------------------------

internal val PRIVACY_META_EN = listOf(
    "Last updated: 23 December 2026",
    "App version covered: 1.0.0",
)

internal val PRIVACY_META_RU = listOf(
    "Обновлено: 23 декабря 2026 г.",
    "Версия приложения: 1.0.0",
)

internal val PRIVACY_SECTIONS_EN = listOf(
    StatementSection(
        heading = "1. Overview",
        body = "DachaMate is an offline-first garden and dacha record application. It does not require an account. Garden and household records remain on your Android device; the app uses network access only for Tracer crash and ANR diagnostics when Tracer is configured in a release build.",
    ),
    StatementSection(
        heading = "2. Information you choose to enter",
        body = "Depending on the features you use, records can include garden and zone names; plant names, varieties, locations, growth stages and dates; care notes and journal entries; seed and soil records; harvest quantities and sales; household members and assigned tasks; property, asset and utility records; irrigation and greenhouse readings; expenses, purchases, stock movements and seasonal checklist progress. These records may contain personal information if you choose to enter it. Please avoid entering information about other people unless you have an appropriate reason and permission.",
    ),
    StatementSection(
        heading = "3. Photos",
        body = "When you choose a plant photo, Android provides access to the selected item. DachaMate copies the selected image into its private app storage (plant-photos) for offline display. The app does not upload the image. Photos are included in a manual DachaMate backup.",
    ),
    StatementSection(
        heading = "4. Storage and security",
        body = "Application records and preferences are stored locally in app-private SharedPreferences files; plant image files are stored in the app-private files directory. DachaMate does not use a remote database, account service or cloud synchronisation. Android app-private storage is protected by the Android platform and device security; no storage method is a guarantee against device compromise, rooting, insecure sharing or physical access by an unauthorised person.",
    ),
    StatementSection(
        heading = "5. Notifications and device features",
        body = "If you enable reminders, DachaMate schedules local notifications on your device. Android notification permission may be requested. Reminder schedules are maintained locally and can be affected by Android notification settings, battery management, device time or timezone changes. A home-screen widget can display locally stored garden and reminder summaries. The app registers for the Android boot/time-change events needed to refresh local reminders.",
    ),
    StatementSection(
        heading = "6. Export, backup and restore",
        body = "Export and backup are user-initiated. Exported records are handed to Android's sharing interface and the destination app or service you choose may process them under its own terms. A DachaMate backup is a JSON file and is not encrypted by DachaMate. It can contain app preference records and selected plant photos. Keep it in a location you control and do not share it publicly. Restoring a backup replaces the corresponding DachaMate records on this device; review the file and keep a separate copy before restoring. A backup or export already saved outside the app is not automatically deleted when you remove app data.",
    ),
    StatementSection(
        heading = "7. Data sharing, tracking and advertising",
        body = "DachaMate contains no advertising SDK, account sign-in, remote database or cloud synchronisation. The Android manifest declares the INTERNET permission for optional diagnostics. Release builds can use Tracer (operated by OK.TECH/VK) to report application crashes, ANRs and crash-free session metrics when both Tracer build credentials are configured. This permission is not used for garden-data synchronisation, cloud storage or advertising. For these diagnostic reports, Tracer may process technical device and app information such as device model, manufacturer, ABI, Android version, mobile operator, installer package, app version and diagnostic stack traces. Tracer's documentation states that event data is retained for 90 days. DachaMate does not deliberately attach garden records, household records, plant photos, backups or user-entered notes to diagnostic events. However, an exception message or stack trace can contain information included by the code that raised the error; diagnostic events should therefore be treated as potentially sensitive. The app's ordinary garden workflows and local data remain available offline; only diagnostic delivery requires network access. Tracer is a third-party service and its own privacy terms apply to data it receives. Debug builds do not send Tracer reports.",
    ),
    StatementSection(
        heading = "8. Retention and deletion",
        body = "Records remain in the app's local storage until you remove them using available app controls, clear DachaMate's storage in Android settings, or uninstall the app. Clearing storage or uninstalling removes local app data and locally stored plant photos. Separately exported or backed-up files remain wherever you saved or shared them and must be deleted separately.",
    ),
    StatementSection(
        heading = "9. Children and sensitive information",
        body = "DachaMate is a general-purpose gardening and household record tool, not a service designed to collect children's information. Do not enter sensitive personal information or information about another person unless necessary and lawful.",
    ),
    StatementSection(
        heading = "10. Changes to this notice",
        body = "This notice describes the app version identified above and may be revised when the app's data practices change.",
    ),
)

internal val PRIVACY_SECTIONS_RU = listOf(
    StatementSection(
        heading = "1. Общая информация",
        body = "DachaMate — автономное приложение для ведения записей о саде и дачном хозяйстве. Учётная запись не требуется. Садовые и бытовые записи хранятся на вашем устройстве Android; сетевой доступ используется только для диагностических отчётов Tracer о сбоях и ANR, если Tracer настроен в release-сборке.",
    ),
    StatementSection(
        heading = "2. Данные, которые вы вводите",
        body = "В зависимости от используемых функций записи могут включать названия садов и зон; названия растений, сорта, расположение, стадии роста и даты; заметки об уходе и записи журнала; сведения о семенах и почве; объёмы урожая и продажи; членов семьи и назначенные задачи; сведения об участке, имуществе и коммунальных показателях; данные об орошении и микроклимате теплиц; расходы, покупки, остатки и сезонные контрольные списки. Введённые вами сведения могут содержать персональные данные. Не добавляйте сведения о других людях без надлежащего основания и разрешения.",
    ),
    StatementSection(
        heading = "3. Фотографии",
        body = "Когда вы выбираете фотографию растения, Android предоставляет доступ к выбранному файлу. DachaMate копирует изображение в закрытое хранилище приложения (plant-photos), чтобы оно было доступно офлайн. Изображение не загружается приложением в Интернет. Фотографии включаются в создаваемую вручную резервную копию DachaMate.",
    ),
    StatementSection(
        heading = "4. Хранение и защита",
        body = "Записи и настройки приложения хранятся локально в закрытых файлах SharedPreferences; фотографии растений — в закрытом каталоге файлов приложения. DachaMate не использует удалённую базу данных, учётную запись или облачную синхронизацию. Защиту закрытого хранилища обеспечивает платформа Android и безопасность устройства; это не гарантирует защиту при компрометации, root-доступе, небезопасной передаче файлов или физическом доступе посторонних лиц.",
    ),
    StatementSection(
        heading = "5. Уведомления и функции устройства",
        body = "При включении напоминаний DachaMate планирует локальные уведомления на устройстве. Android может запросить разрешение на уведомления. Расписание хранится локально; на него могут влиять системные настройки уведомлений, энергосбережение, изменение времени или часового пояса. Виджет главного экрана может показывать локальную сводку сада и напоминаний. Приложение использует системные события перезагрузки и изменения времени для обновления локальных напоминаний.",
    ),
    StatementSection(
        heading = "6. Экспорт, резервное копирование и восстановление",
        body = "Экспорт и резервное копирование запускаются пользователем. Экспортируемые записи передаются в системный интерфейс Android для отправки; выбранное вами приложение или служба назначения обрабатывает их по собственным правилам. Резервная копия DachaMate представляет собой JSON-файл и не шифруется приложением. Она может содержать записи настроек и выбранные фотографии растений. Храните её в контролируемом вами месте и не публикуйте. Восстановление заменяет соответствующие записи DachaMate на этом устройстве; перед восстановлением проверьте файл и сохраните отдельную копию. Файлы, ранее сохранённые или отправленные за пределы приложения, не удаляются автоматически при удалении данных приложения.",
    ),
    StatementSection(
        heading = "7. Передача данных, отслеживание и реклама",
        body = "DachaMate не содержит рекламных SDK, входа в учётную запись, удалённой базы данных или облачной синхронизации. В манифесте Android указано разрешение INTERNET для необязательной диагностики. Release-сборки могут использовать Tracer (сервис OK.TECH/VK) для отправки отчётов о сбоях приложения, ANR и расчёта показателя сессий без сбоев, если при сборке настроены оба учётных параметра Tracer. Это разрешение не используется для синхронизации садовых данных, облачного хранения или рекламы. Для диагностики Tracer может обрабатывать технические сведения об устройстве и приложении, например модель и производителя устройства, ABI, версию Android, мобильного оператора, установщик пакета, версию приложения и диагностические stack trace. Согласно документации Tracer, события хранятся 90 дней. DachaMate намеренно не прикрепляет к диагностическим событиям садовые и бытовые записи, фотографии растений, резервные копии или введённые пользователем заметки. При этом текст исключения или stack trace может содержать сведения, добавленные кодом, вызвавшим ошибку; поэтому диагностические события следует считать потенциально чувствительными. Обычные функции сада и локальные данные доступны офлайн; сетевое соединение требуется только для доставки диагностики. Tracer является сторонним сервисом, и к полученным им данным применяются его собственные условия конфиденциальности. Debug-сборки не отправляют отчёты Tracer.",
    ),
    StatementSection(
        heading = "8. Срок хранения и удаление",
        body = "Записи остаются в локальном хранилище, пока вы не удалите их доступными средствами приложения, не очистите данные DachaMate в настройках Android или не удалите приложение. Очистка данных или удаление приложения удаляет локальные записи и фотографии растений. Отдельно экспортированные и резервные файлы остаются в местах сохранения или отправки; их необходимо удалить отдельно.",
    ),
    StatementSection(
        heading = "9. Дети и чувствительная информация",
        body = "DachaMate — универсальный инструмент для садовых и бытовых записей, не предназначенный для сбора данных детей. Не вводите чувствительные персональные данные или сведения о других людях без необходимости и законного основания.",
    ),
    StatementSection(
        heading = "10. Изменения уведомления",
        body = "Уведомление описывает указанную выше версию приложения и может обновляться при изменении практик обработки данных.",
    ),
)

internal val PRIVACY_CONTACTS_EN = listOf(
    LegalContactInfo(
        title = "Developer and Support Contact",
        name = "Er. Tapan Jatakia (C.Eng.)",
        email = "ertapanjatakia@yandex.com",
        phone = "+91 9664332984",
        phoneUri = "+919664332984",
        website = "https://linktr.ee/ertapanjatakia",
    ),
    LegalContactInfo(
        title = "Data Protection Officer (DPO)",
        name = "Er. Tapan Jatakia (C.Eng.)",
        email = "cyber.litigation.advisor@gmail.com",
        phone = "+91 9664332984",
        phoneUri = "+919664332984",
        website = "https://linktr.ee/ertapanjatakia",
    ),
)

internal val PRIVACY_CONTACTS_RU = listOf(
    LegalContactInfo(
        title = "Контакт разработчика и поддержки",
        name = "Er. Tapan Jatakia (C.Eng.)",
        email = "ertapanjatakia@yandex.com",
        phone = "+91 9664332984",
        phoneUri = "+919664332984",
        website = "https://linktr.ee/ertapanjatakia",
    ),
    LegalContactInfo(
        title = "Ответственный за защиту данных (DPO)",
        name = "Er. Tapan Jatakia (C.Eng.)",
        email = "cyber.litigation.advisor@gmail.com",
        phone = "+91 9664332984",
        phoneUri = "+919664332984",
        website = "https://linktr.ee/ertapanjatakia",
    ),
)

// ---------------------------------------------------------------------------
// Accessibility Statement Content
// ---------------------------------------------------------------------------

internal val ACCESSIBILITY_META_EN = listOf(
    "Last updated: 23 December 2026",
    "App version covered: 1.0.0",
)

internal val ACCESSIBILITY_META_RU = listOf(
    "Обновлено: 23 декабря 2026 г.",
    "Версия приложения: 1.0.0",
)

internal val ACCESSIBILITY_SECTIONS_EN = listOf(
    StatementSection(
        heading = "Our commitment",
        body = "DachaMate is designed to support inclusive, practical garden and household record-keeping. Its native Android experience uses labelled navigation, text-based controls, scrollable content and the accessibility capabilities of the Android platform.",
    ),
    StatementSection(
        heading = "Accessibility assessment status",
        body = "DachaMate V1.0.0 is being assessed against the applicable WCAG 2.2 Level A and Level AA success criteria for equivalent native Android user experiences. The WCAG 2.2 AA label is a design target, not a certification or declaration of conformance. Accessibility improvements and automated regression checks are being implemented in stages. The assessment remains in progress while screen-wide contrast, text and display scaling, touch-target dimensions, keyboard and switch access, focus behavior, TalkBack announcements, forms, dialogs and widget interactions are verified.",
    ),
    StatementSection(
        heading = "Assessment scope",
        body = "The planned assessment covers the DachaMate V1.0.0 Android application, including screens, navigation, dialogs, forms, status and feedback messages, garden planner, settings, privacy and accessibility information, reminder workflows, data export, backup and restore flows, and supported home-screen widget interactions. Each WCAG criterion will be evaluated for applicability to native Android behavior and equivalent user outcomes.",
    ),
    StatementSection(
        heading = "Accessibility support",
        body = "DachaMate uses Android accessibility services and semantic interface information to support assistive technologies. Users can adjust Android display and accessibility settings to suit their needs. Accessibility improvements are maintained as part of the application's ongoing V1 quality process.",
    ),
    StatementSection(
        heading = "Assessment record",
        body = "Assessment owner: Er. Tapan Jatakia\nProfessional designation: Chartered Engineer, The Institution of Engineers (India) (IEI)\nAccessibility role: WCAG Auditor\nAssessment status: In progress\nApplication version: 1.0.0",
    ),
)

internal val ACCESSIBILITY_SECTIONS_RU = listOf(
    StatementSection(
        heading = "Наш подход",
        body = "DachaMate создан для удобного и доступного ведения садовых и бытовых записей. В нативном приложении Android используются подписанная навигация, текстовые элементы управления, прокручиваемые разделы и возможности платформы Android для обеспечения доступности.",
    ),
    StatementSection(
        heading = "Статус оценки доступности",
        body = "DachaMate V1.0.0 проходит оценку по применимым критериям WCAG 2.2 уровней A и AA с учётом эквивалентных пользовательских сценариев нативного приложения Android. Обозначение WCAG 2.2 AA является целевым ориентиром, а не сертификацией или заявлением о соответствии. Улучшения доступности и автоматизированные регрессионные проверки внедряются поэтапно. Оценка продолжается: предстоит проверить контраст на всех экранах, масштабирование текста и интерфейса, размеры интерактивных областей, управление с клавиатуры и переключателей, фокус, объявления TalkBack, формы, диалоги и виджеты.",
    ),
    StatementSection(
        heading = "Область оценки",
        body = "Планируемая оценка охватывает Android-приложение DachaMate V1.0.0, включая экраны, навигацию, диалоги, формы, сообщения о состоянии и обратной связи, планировщик сада, настройки, сведения о конфиденциальности и доступности, напоминания, экспорт данных, резервное копирование и восстановление, а также поддерживаемые взаимодействия с виджетом главного экрана. Применимость каждого критерия рассматривается с учётом особенностей нативной среды Android и эквивалентных пользовательских сценариев.",
    ),
    StatementSection(
        heading = "Поддержка доступности",
        body = "DachaMate использует службы специальных возможностей Android и семантическую информацию интерфейса для поддержки вспомогательных технологий. Пользователи могут настраивать параметры экрана и специальные возможности Android в соответствии со своими потребностями. Улучшение доступности входит в постоянный процесс обеспечения качества V1.",
    ),
    StatementSection(
        heading = "Сведения об оценке",
        body = "Ответственный за оценку: Er. Tapan Jatakia\nПрофессиональный статус: дипломированный инженер, The Institution of Engineers (India) (IEI)\nРоль: аудитор WCAG\nСтатус оценки: в процессе\nВерсия приложения: 1.0.0",
    ),
)

internal val ACCESSIBILITY_CONTACTS_EN = listOf(
    LegalContactInfo(
        title = "Accessibility Support and WCAG Auditor",
        name = "Er. Tapan Jatakia (C.Eng.)",
        email = "cyber.litigation.advisor@gmail.com",
        phone = "+91 9664332984",
        phoneUri = "+919664332984",
        website = "https://linktr.ee/ertapanjatakia",
    ),
)

internal val ACCESSIBILITY_CONTACTS_RU = listOf(
    LegalContactInfo(
        title = "Поддержка доступности и аудитор WCAG",
        name = "Er. Tapan Jatakia (C.Eng.)",
        email = "cyber.litigation.advisor@gmail.com",
        phone = "+91 9664332984",
        phoneUri = "+919664332984",
        website = "https://linktr.ee/ertapanjatakia",
    ),
)

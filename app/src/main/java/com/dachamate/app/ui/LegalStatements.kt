package com.dachamate.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.dachamate.app.R

@Composable
fun PrivacyStatementDialog(onDismiss: () -> Unit) {
    val russian = stringResource(R.string.legal_language) == "ru"
    val content = if (russian) PRIVACY_RU else PRIVACY_EN
    LegalStatementDialog(
        title = stringResource(R.string.privacy_policy_title),
        content = content,
        onDismiss = onDismiss,
    )
}

@Composable
fun AccessibilityStatementDialog(onDismiss: () -> Unit) {
    val russian = stringResource(R.string.legal_language) == "ru"
    LegalStatementDialog(
        title = stringResource(R.string.accessibility_statement_title),
        content = if (russian) ACCESSIBILITY_RU else ACCESSIBILITY_EN,
        onDismiss = onDismiss,
        showWcagBadge = true,
    )
}

@Composable
private fun LegalStatementDialog(
    title: String,
    content: String,
    onDismiss: () -> Unit,
    showWcagBadge: Boolean = false,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(Modifier.fillMaxWidth().heightIn(max = 520.dp).verticalScroll(rememberScrollState())) {
                if (showWcagBadge) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = stringResource(R.string.wcag_badge_title),
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            text = stringResource(R.string.wcag_badge_status),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
                Text(content, style = MaterialTheme.typography.bodyMedium)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        },
    )
}

private val PRIVACY_EN = """
Last updated: 23 December 2026
App version covered: 1.0.0

1. Overview
DachaMate is an offline-first garden and dacha record application. It does not require an account. Garden and household records remain on your Android device; the app uses network access only for Tracer crash and ANR diagnostics when Tracer is configured in a release build.

2. Information you choose to enter
Depending on the features you use, records can include garden and zone names; plant names, varieties, locations, growth stages and dates; care notes and journal entries; seed and soil records; harvest quantities and sales; household members and assigned tasks; property, asset and utility records; irrigation and greenhouse readings; expenses, purchases, stock movements and seasonal checklist progress. These records may contain personal information if you choose to enter it. Please avoid entering information about other people unless you have an appropriate reason and permission.

3. Photos
When you choose a plant photo, Android provides access to the selected item. DachaMate copies the selected image into its private app storage (plant-photos) for offline display. The app does not upload the image. Photos are included in a manual DachaMate backup.

4. Storage and security
Application records and preferences are stored locally in app-private SharedPreferences files; plant image files are stored in the app-private files directory. DachaMate does not use a remote database, account service or cloud synchronisation. Android app-private storage is protected by the Android platform and device security; no storage method is a guarantee against device compromise, rooting, insecure sharing or physical access by an unauthorised person.

5. Notifications and device features
If you enable reminders, DachaMate schedules local notifications on your device. Android notification permission may be requested. Reminder schedules are maintained locally and can be affected by Android notification settings, battery management, device time or timezone changes. A home-screen widget can display locally stored garden and reminder summaries. The app registers for the Android boot/time-change events needed to refresh local reminders.

6. Export, backup and restore
Export and backup are user-initiated. Exported records are handed to Android's sharing interface and the destination app or service you choose may process them under its own terms. A DachaMate backup is a JSON file and is not encrypted by DachaMate. It can contain app preference records and selected plant photos. Keep it in a location you control and do not share it publicly. Restoring a backup replaces the corresponding DachaMate records on this device; review the file and keep a separate copy before restoring. A backup or export already saved outside the app is not automatically deleted when you remove app data.

7. Data sharing, tracking and advertising
DachaMate contains no advertising SDK, account sign-in, remote database or cloud synchronisation. The Android manifest declares the INTERNET permission for optional diagnostics. Release builds can use Tracer (operated by OK.TECH/VK) to report application crashes, ANRs and crash-free session metrics when both Tracer build credentials are configured. This permission is not used for garden-data synchronisation, cloud storage or advertising. For these diagnostic reports, Tracer may process technical device and app information such as device model, manufacturer, ABI, Android version, mobile operator, installer package, app version and diagnostic stack traces. Tracer's documentation states that event data is retained for 90 days. DachaMate does not deliberately attach garden records, household records, plant photos, backups or user-entered notes to diagnostic events. However, an exception message or stack trace can contain information included by the code that raised the error; diagnostic events should therefore be treated as potentially sensitive. The app's ordinary garden workflows and local data remain available offline; only diagnostic delivery requires network access. Tracer is a third-party service and its own privacy terms apply to data it receives. Debug builds do not send Tracer reports.

8. Retention and deletion
Records remain in the app's local storage until you remove them using available app controls, clear DachaMate's storage in Android settings, or uninstall the app. Clearing storage or uninstalling removes local app data and locally stored plant photos. Separately exported or backed-up files remain wherever you saved or shared them and must be deleted separately.

9. Children and sensitive information
DachaMate is a general-purpose gardening and household record tool, not a service designed to collect children's information. Do not enter sensitive personal information or information about another person unless necessary and lawful.

10. Changes and contact
This notice describes the app version identified above and may be revised when the app's data practices change. For questions or to report a privacy concern, use the DachaMate repository's issue tracker: https://github.com/ErTapanJatakia/DachaMate/issues. Do not include private records, backup files or personal data in a public issue.
""".trimIndent()

private val PRIVACY_RU = """
Обновлено: 23 декабря 2026 г.
Версия приложения: 1.0.0

1. Общая информация
DachaMate — автономное приложение для ведения записей о саде и дачном хозяйстве. Учётная запись не требуется. Садовые и бытовые записи хранятся на вашем устройстве Android; сетевой доступ используется только для диагностических отчётов Tracer о сбоях и ANR, если Tracer настроен в release-сборке.

2. Данные, которые вы вводите
В зависимости от используемых функций записи могут включать названия садов и зон; названия растений, сорта, расположение, стадии роста и даты; заметки об уходе и записи журнала; сведения о семенах и почве; объёмы урожая и продажи; членов семьи и назначенные задачи; сведения об участке, имуществе и коммунальных показателях; данные об орошении и микроклимате теплиц; расходы, покупки, остатки и сезонные контрольные списки. Введённые вами сведения могут содержать персональные данные. Не добавляйте сведения о других людях без надлежащего основания и разрешения.

3. Фотографии
Когда вы выбираете фотографию растения, Android предоставляет доступ к выбранному файлу. DachaMate копирует изображение в закрытое хранилище приложения (plant-photos), чтобы оно было доступно офлайн. Изображение не загружается приложением в Интернет. Фотографии включаются в создаваемую вручную резервную копию DachaMate.

4. Хранение и защита
Записи и настройки приложения хранятся локально в закрытых файлах SharedPreferences; фотографии растений — в закрытом каталоге файлов приложения. DachaMate не использует удалённую базу данных, учётную запись или облачную синхронизацию. Защиту закрытого хранилища обеспечивает платформа Android и безопасность устройства; это не гарантирует защиту при компрометации, root-доступе, небезопасной передаче файлов или физическом доступе посторонних лиц.

5. Уведомления и функции устройства
При включении напоминаний DachaMate планирует локальные уведомления на устройстве. Android может запросить разрешение на уведомления. Расписание хранится локально; на него могут влиять системные настройки уведомлений, энергосбережение, изменение времени или часового пояса. Виджет главного экрана может показывать локальную сводку сада и напоминаний. Приложение использует системные события перезагрузки и изменения времени для обновления локальных напоминаний.

6. Экспорт, резервное копирование и восстановление
Экспорт и резервное копирование запускаются пользователем. Экспортируемые записи передаются в системный интерфейс Android для отправки; выбранное вами приложение или служба назначения обрабатывает их по собственным правилам. Резервная копия DachaMate представляет собой JSON-файл и не шифруется приложением. Она может содержать записи настроек и выбранные фотографии растений. Храните её в контролируемом вами месте и не публикуйте. Восстановление заменяет соответствующие записи DachaMate на этом устройстве; перед восстановлением проверьте файл и сохраните отдельную копию. Файлы, ранее сохранённые или отправленные за пределы приложения, не удаляются автоматически при удалении данных приложения.

7. Передача данных, отслеживание и реклама
DachaMate не содержит рекламных SDK, входа в учётную запись, удалённой базы данных или облачной синхронизации. В манифесте Android указано разрешение INTERNET для необязательной диагностики. Release-сборки могут использовать Tracer (сервис OK.TECH/VK) для отправки отчётов о сбоях приложения, ANR и расчёта показателя сессий без сбоев, если при сборке настроены оба учётных параметра Tracer. Это разрешение не используется для синхронизации садовых данных, облачного хранения или рекламы. Для диагностики Tracer может обрабатывать технические сведения об устройстве и приложении, например модель и производителя устройства, ABI, версию Android, мобильного оператора, установщик пакета, версию приложения и диагностические stack trace. Согласно документации Tracer, события хранятся 90 дней. DachaMate намеренно не прикрепляет к диагностическим событиям садовые и бытовые записи, фотографии растений, резервные копии или введённые пользователем заметки. При этом текст исключения или stack trace может содержать сведения, добавленные кодом, вызвавшим ошибку; поэтому диагностические события следует считать потенциально чувствительными. Обычные функции сада и локальные данные доступны офлайн; сетевое соединение требуется только для доставки диагностики. Tracer является сторонним сервисом, и к полученным им данным применяются его собственные условия конфиденциальности. Debug-сборки не отправляют отчёты Tracer.

8. Срок хранения и удаление
Записи остаются в локальном хранилище, пока вы не удалите их доступными средствами приложения, не очистите данные DachaMate в настройках Android или не удалите приложение. Очистка данных или удаление приложения удаляет локальные записи и фотографии растений. Отдельно экспортированные и резервные файлы остаются в местах сохранения или отправки; их необходимо удалить отдельно.

9. Дети и чувствительная информация
DachaMate — универсальный инструмент для садовых и бытовых записей, не предназначенный для сбора данных детей. Не вводите чувствительные персональные данные или сведения о других людях без необходимости и законного основания.

10. Изменения и связь
Уведомление описывает указанную выше версию приложения и может обновляться при изменении практик обработки данных. По вопросам конфиденциальности используйте систему обращений в репозитории DachaMate: https://github.com/ErTapanJatakia/DachaMate/issues. Не публикуйте в открытом обращении личные записи, резервные копии или персональные данные.
""".trimIndent()

private val ACCESSIBILITY_EN = """
Last updated: 23 December 2026
App version covered: 1.0.0

Our commitment
DachaMate is designed to support inclusive, practical garden and household record-keeping. Its native Android experience uses labelled navigation, text-based controls, scrollable content and the accessibility capabilities of the Android platform.

Accessibility assessment status
DachaMate V1.0.0 is being assessed against the applicable WCAG 2.2 Level A and Level AA success criteria for equivalent native Android user experiences. The WCAG 2.2 AA label is a design target, not a certification or declaration of conformance. Accessibility improvements and automated regression checks are being implemented in stages. The assessment remains in progress while screen-wide contrast, text and display scaling, touch-target dimensions, keyboard and switch access, focus behavior, TalkBack announcements, forms, dialogs and widget interactions are verified.

Assessment scope
The planned assessment covers the DachaMate V1.0.0 Android application, including screens, navigation, dialogs, forms, status and feedback messages, garden planner, settings, privacy and accessibility information, reminder workflows, data export, backup and restore flows, and supported home-screen widget interactions. Each WCAG criterion will be evaluated for applicability to native Android behavior and equivalent user outcomes.

Accessibility support
DachaMate uses Android accessibility services and semantic interface information to support assistive technologies. Users can adjust Android display and accessibility settings to suit their needs. Accessibility improvements are maintained as part of the application's ongoing V1 quality process.

Feedback and assistance
To share an accessibility observation or request an improvement, use https://github.com/ErTapanJatakia/DachaMate/issues. Include the affected screen, Android version, assistive technology and steps to reproduce. Please do not include personal or garden data in a public issue.

Assessment record
Assessment owner: Er. Tapan Jatakia
Professional designation: Chartered Engineer, The Institution of Engineers (India) (IEI)
Accessibility role: WCAG Auditor
Assessment status: In progress
Application version: 1.0.0
""".trimIndent()

private val ACCESSIBILITY_RU = """
Обновлено: 23 декабря 2026 г.
Версия приложения: 1.0.0

Наш подход
DachaMate создан для удобного и доступного ведения садовых и бытовых записей. В нативном приложении Android используются подписанная навигация, текстовые элементы управления, прокручиваемые разделы и возможности платформы Android для обеспечения доступности.

Статус оценки доступности
DachaMate V1.0.0 проходит оценку по применимым критериям WCAG 2.2 уровней A и AA с учётом эквивалентных пользовательских сценариев нативного приложения Android. Обозначение WCAG 2.2 AA является целевым ориентиром, а не сертификацией или заявлением о соответствии. Улучшения доступности и автоматизированные регрессионные проверки внедряются поэтапно. Оценка продолжается: предстоит проверить контраст на всех экранах, масштабирование текста и интерфейса, размеры интерактивных областей, управление с клавиатуры и переключателей, фокус, объявления TalkBack, формы, диалоги и виджеты.

Область оценки
Планируемая оценка охватывает Android-приложение DachaMate V1.0.0, включая экраны, навигацию, диалоги, формы, сообщения о состоянии и обратной связи, планировщик сада, настройки, сведения о конфиденциальности и доступности, напоминания, экспорт данных, резервное копирование и восстановление, а также поддерживаемые взаимодействия с виджетом главного экрана. Применимость каждого критерия рассматривается с учётом особенностей нативной среды Android и эквивалентных пользовательских сценариев.

Поддержка доступности
DachaMate использует службы специальных возможностей Android и семантическую информацию интерфейса для поддержки вспомогательных технологий. Пользователи могут настраивать параметры экрана и специальные возможности Android в соответствии со своими потребностями. Улучшение доступности входит в постоянный процесс обеспечения качества V1.

Обратная связь и помощь
Чтобы сообщить о проблеме доступности или предложить улучшение, используйте https://github.com/ErTapanJatakia/DachaMate/issues. Укажите экран, версию Android, вспомогательную технологию и шаги воспроизведения. Не публикуйте персональные данные или записи о саде.

Сведения об оценке
Ответственный за оценку: Er. Tapan Jatakia
Профессиональный статус: дипломированный инженер, The Institution of Engineers (India) (IEI)
Роль: аудитор WCAG
Статус оценки: в процессе
Версия приложения: 1.0.0
""".trimIndent()

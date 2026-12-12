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
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.dachamate.app.R

@Composable
fun PrivacyStatementDialog(onDismiss: () -> Unit) {
    val russian = stringResource(R.string.app_name) == "DachaMate" &&
        java.util.Locale.getDefault().language == "ru"
    val content = if (russian) PRIVACY_RU else PRIVACY_EN
    LegalStatementDialog(
        title = stringResource(R.string.privacy_policy_title),
        content = content,
        onDismiss = onDismiss,
    )
}

@Composable
fun AccessibilityStatementDialog(onDismiss: () -> Unit) {
    val russian = java.util.Locale.getDefault().language == "ru"
    LegalStatementDialog(
        title = stringResource(R.string.accessibility_statement_title),
        content = if (russian) ACCESSIBILITY_RU else ACCESSIBILITY_EN,
        onDismiss = onDismiss,
    )
}

@Composable
private fun LegalStatementDialog(title: String, content: String, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(Modifier.fillMaxWidth().heightIn(max = 520.dp).verticalScroll(rememberScrollState())) {
                Text(content, style = MaterialTheme.typography.bodyMedium)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(if (java.util.Locale.getDefault().language == "ru") "Закрыть" else "Close") }
        },
    )
}

private val PRIVACY_EN = """
Last updated: 12 December 2026
App version covered: 1.0.0

1. Overview
DachaMate is an offline-first garden and dacha record application. It does not require an account and the app manifest requests no Internet permission. The app is designed to keep its working records on your Android device.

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
The current app build contains no app-level analytics, advertising SDK, account sign-in, remote database or network upload feature. Because the app does not request Internet permission, it cannot send app records to an online service through its own network connection. Android and other apps you choose to use for sharing, backup destinations, device services and the app distribution platform operate independently and have their own privacy practices.

8. Retention and deletion
Records remain in the app's local storage until you remove them using available app controls, clear DachaMate's storage in Android settings, or uninstall the app. Clearing storage or uninstalling removes local app data and locally stored plant photos. Separately exported or backed-up files remain wherever you saved or shared them and must be deleted separately.

9. Children and sensitive information
DachaMate is a general-purpose gardening and household record tool, not a service designed to collect children's information. Do not enter sensitive personal information or information about another person unless necessary and lawful.

10. Changes and contact
This notice describes the app version identified above and may be revised when the app's data practices change. For questions or to report a privacy concern, use the DachaMate repository's issue tracker: https://github.com/ErTapanJatakia/DachaMate/issues. Do not include private records, backup files or personal data in a public issue.
""".trimIndent()

private val PRIVACY_RU = """
Обновлено: 12 декабря 2026 г.
Версия приложения: 1.0.0

1. Общая информация
DachaMate — автономное приложение для ведения записей о саде и дачном хозяйстве. Учётная запись не требуется; манифест приложения не запрашивает разрешение на доступ в Интернет. Рабочие записи предназначены для хранения на вашем устройстве Android.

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
Текущая версия приложения не содержит встроенной аналитики, рекламных SDK, входа в учётную запись, удалённой базы данных или функции сетевой отправки данных. Поскольку приложение не запрашивает разрешение на доступ в Интернет, оно не может отправлять записи в онлайн-службы через собственное сетевое соединение. Android, другие приложения для обмена файлами, выбранные места резервного хранения, системные службы и платформа распространения приложений работают независимо и имеют собственные правила конфиденциальности.

8. Срок хранения и удаление
Записи остаются в локальном хранилище, пока вы не удалите их доступными средствами приложения, не очистите данные DachaMate в настройках Android или не удалите приложение. Очистка данных или удаление приложения удаляет локальные записи и фотографии растений. Отдельно экспортированные и резервные файлы остаются в местах сохранения или отправки; их необходимо удалить отдельно.

9. Дети и чувствительная информация
DachaMate — универсальный инструмент для садовых и бытовых записей, не предназначенный для сбора данных детей. Не вводите чувствительные персональные данные или сведения о других людях без необходимости и законного основания.

10. Изменения и связь
Уведомление описывает указанную выше версию приложения и может обновляться при изменении практик обработки данных. По вопросам конфиденциальности используйте систему обращений в репозитории DachaMate: https://github.com/ErTapanJatakia/DachaMate/issues. Не публикуйте в открытом обращении личные записи, резервные копии или персональные данные.
""".trimIndent()

private val ACCESSIBILITY_EN = """
Last updated: 12 December 2026
App version covered: 1.0.0

Our commitment
DachaMate aims to make gardening and household record-keeping usable by as many people as possible. The Android app uses Jetpack Compose and provides labelled navigation, text-based controls and scrollable content. We are using WCAG 2.2 Level AA as a design and evaluation benchmark for relevant user-interface outcomes, alongside Android accessibility guidance.

Conformance status
DachaMate has not yet completed an independent, comprehensive accessibility audit. WCAG 2.2 AA conformance is therefore NOT claimed or certified. This statement describes the intended approach and known assessment status; it is not a declaration that every success criterion is met.

Scope and evaluation
The intended scope is the app's screens, dialogs, navigation, forms, status messages, garden planner, settings, backup/export flows and home-screen widget where applicable. Evaluation should include:
• TalkBack screen-reader names, roles, states, reading order and dynamic announcements.
• Keyboard and switch access, visible focus, logical focus order and operation without touch.
• Text and non-text contrast, meaningful use of colour, text resizing and display scaling.
• Touch target size and spacing, orientation, scrolling, reflow/clipping and content visibility.
• Form labels, validation, error identification, confirmation and recovery flows.
• Android accessibility checks and manual testing on supported Android versions and representative assistive technologies.

Known limitations and ongoing work
Automated checks alone cannot establish WCAG 2.2 AA conformance. Native Android components may not map one-to-one to web success criteria; criteria will be assessed for applicability and equivalent user outcomes documented. Some screens and custom interactions still require manual assistive-technology review. No independent audit report or certification is currently available.

Feedback and assistance
If you encounter an accessibility barrier, please report the affected screen, Android version, assistive technology and steps to reproduce through https://github.com/ErTapanJatakia/DachaMate/issues. Do not include personal or garden data. We will use reports to prioritise improvements. The issue tracker is public, so omit sensitive details.

Review
This statement will be updated as accessibility testing and remediation progress. Last reviewed for app version 1.0.0 on 12 December 2026.
""".trimIndent()

private val ACCESSIBILITY_RU = """
Обновлено: 12 декабря 2026 г.
Версия приложения: 1.0.0

Наш подход
DachaMate стремится сделать ведение садовых и бытовых записей доступным для максимально широкого круга пользователей. Приложение Android использует Jetpack Compose, содержит подписанную навигацию, текстовые элементы управления и прокручиваемые разделы. WCAG 2.2 уровня AA используется как ориентир при проектировании и оценке соответствующих аспектов интерфейса наряду с рекомендациями Android по доступности.

Статус соответствия
Независимый и всесторонний аудит доступности DachaMate ещё не завершён. Поэтому соответствие WCAG 2.2 AA НЕ заявляется и не сертифицировано. Это заявление описывает целевой подход и текущий статус оценки, а не подтверждает выполнение каждого критерия.

Область проверки
Планируемая проверка охватывает экраны, диалоги, навигацию, формы, сообщения о состоянии, планировщик сада, настройки, экспорт и резервное копирование, а также виджет главного экрана, где применимо. Проверка должна включать:
• Имена, роли и состояния элементов для TalkBack, порядок чтения и динамические объявления.
• Клавиатурное управление и переключатели, видимый фокус, логичный порядок перехода и работу без сенсорного ввода.
• Контраст текста и нетекстовых элементов, использование цвета, изменение размера текста и масштаба интерфейса.
• Размер и интервалы сенсорных целей, ориентацию, прокрутку, обрезание и видимость содержимого.
• Подписи полей, проверку ввода, обозначение ошибок, подтверждения и восстановление после ошибок.
• Средства проверки доступности Android и ручные испытания на поддерживаемых версиях Android с распространёнными вспомогательными технологиями.

Известные ограничения и дальнейшая работа
Автоматические проверки сами по себе не подтверждают соответствие WCAG 2.2 AA. Нативные компоненты Android не всегда напрямую соответствуют веб-критериям; применимость критериев и эквивалентные результаты для пользователя должны документироваться. Некоторые экраны и пользовательские взаимодействия ещё требуют ручной проверки со вспомогательными технологиями. Независимого аудиторского отчёта или сертификата на данный момент нет.

Обратная связь и помощь
Если вы столкнулись с барьером доступности, сообщите о проблемном экране, версии Android, используемой вспомогательной технологии и шагах воспроизведения через https://github.com/ErTapanJatakia/DachaMate/issues. Не прикладывайте персональные данные или записи о саде. Обращения будут использоваться для определения приоритетов улучшений. Система обращений общедоступна — не указывайте конфиденциальные сведения.

Пересмотр
Заявление будет обновляться по мере проведения проверок и устранения проблем. Последняя проверка заявления для версии 1.0.0: 12 декабря 2026 г.
""".trimIndent()

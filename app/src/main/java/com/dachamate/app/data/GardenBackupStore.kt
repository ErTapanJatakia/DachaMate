package com.dachamate.app.data

import android.content.Context
import android.content.SharedPreferences
import android.util.Base64
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
import java.nio.charset.StandardCharsets

/**
 * Portable, offline V1 backup for every persistent DachaMate data store.
 * The allowlist is explicit so unrelated Android preferences are never exported or overwritten.
 */
object GardenBackupRules {
    private val schemaOneStores = setOf(
        "dachamate_garden",
        "dachamate_settings",
        "dachamate_gardens",
        "dachamate_care_journal",
        "dachamate_zones",
        "dachamate_seed_bank",
        "dachamate_soil_profiles",
        "dachamate_harvest",
        "dachamate_property",
        "dachamate_household_assets",
        "dachamate_utility_readings",
        "dachamate_visits",
        "dachamate_tasks",
        "dachamate_finance",
        "dachamate_crop_rotation",
        "dachamate_seasonal_checklists",
    )
    private val schemaTwoStores = schemaOneStores + "dachamate_care_reminders"
    private val schemaThreeStores = schemaTwoStores + WaterSupplyStore.PREFERENCES_NAME
    private val schemaFourStores = schemaThreeStores + GreenhouseStore.PREFERENCES_NAME
    private val schemaFiveStores = schemaFourStores + IrrigationStore.PREFERENCES_NAME
    val currentPreferenceStores: List<String> = (schemaFiveStores + PreservationBatchStore.PREFERENCES_NAME + HouseholdMemberStore.PREFERENCES_NAME).toList()

    fun requiredStores(schemaVersion: Int): Set<String> = when (schemaVersion) {
        1 -> schemaOneStores
        2 -> schemaTwoStores
        3 -> schemaThreeStores
        4 -> schemaFourStores
        5 -> schemaFiveStores.toSet()
        6 -> (currentPreferenceStores - HouseholdMemberStore.PREFERENCES_NAME).toSet()
        7 -> currentPreferenceStores.toSet()
        else -> emptySet()
    }

    fun missingRequiredStores(schemaVersion: Int, supplied: Set<String>): Set<String> =
        requiredStores(schemaVersion) - supplied

    internal fun missingReferencedPhotos(referenced: Set<String>, available: Set<String>): Set<String> =
        referenced - available

    fun isSupportedBackup(format: String, schemaVersion: Int, applicationId: String): Boolean =
        format == "dachamate-backup" && schemaVersion in 1..7 && applicationId == "com.dachamate.app"

    fun isSafePhotoFileName(value: String): Boolean =
        PlantPhotoRules.normalizeFileName(value) == value &&
            value.isNotBlank() &&
            !value.endsWith(".restore-tmp") &&
            !value.endsWith(".restore-backup-tmp")

    fun canAddPhotoName(existingNames: Set<String>, candidate: String): Boolean =
        candidate !in existingNames
}

object GardenBackupStore {
    private const val FORMAT = "dachamate-backup"
    private const val SCHEMA_VERSION = 7
    private const val MAX_BACKUP_BYTES = 30L * 1024L * 1024L
    private const val PHOTO_DIRECTORY = "plant-photos"

    private val preferenceFiles = GardenBackupRules.currentPreferenceStores

    fun createBackup(context: Context): ByteArray {
        val root = JSONObject()
            .put("format", FORMAT)
            .put("schemaVersion", SCHEMA_VERSION)
            .put("applicationId", "com.dachamate.app")
            .put("createdAtEpochMillis", System.currentTimeMillis())

        val preferences = JSONObject()
        preferenceFiles.forEach { fileName ->
            val values = context.getSharedPreferences(fileName, Context.MODE_PRIVATE).all
            val encoded = JSONObject()
            values.toSortedMap().forEach { (key, value) ->
                if (value != null) encoded.put(key, encodePreference(value))
            }
            preferences.put(fileName, encoded)
        }
        root.put("preferences", preferences)

        val photos = JSONArray()
        val photoNames = mutableSetOf<String>()
        val directory = File(context.filesDir, PHOTO_DIRECTORY)
        if (directory.exists()) {
            require(directory.isDirectory) { "Photo storage is not a directory" }
            directory.listFiles()?.filter { it.isFile }?.sortedBy { it.name }?.forEach { file ->
                val safeName = PlantPhotoRules.normalizeFileName(file.name)
                if (GardenBackupRules.isSafePhotoFileName(safeName)) {
                    require(file.length() <= 10L * 1024L * 1024L) { "A plant photo exceeds the 10 MB limit" }
                    require(GardenBackupRules.canAddPhotoName(photoNames, safeName)) {
                        "Multiple plant photos resolve to the same backup filename"
                    }
                    photos.put(
                        JSONObject()
                            .put("name", safeName)
                            .put("data", Base64.encodeToString(file.readBytes(), Base64.NO_WRAP)),
                    )
                    photoNames += safeName
                }
            }
        }
        val referencedPhotos = referencedPhotoNames(
            context.getSharedPreferences("dachamate_garden", Context.MODE_PRIVATE).getString("plants_json", "[]"),
        ) + referencedAssetPhotoNames(
            context.getSharedPreferences("dachamate_household_assets", Context.MODE_PRIVATE).getString("assets", "[]"),
        )
        require(GardenBackupRules.missingReferencedPhotos(referencedPhotos, photoNames).isEmpty()) {
            "One or more plant photos are missing from private storage; backup was not created"
        }
        root.put("plantPhotos", photos)

        val result = root.toString().toByteArray(StandardCharsets.UTF_8)
        require(result.size.toLong() <= MAX_BACKUP_BYTES) { "Backup exceeds the 30 MB limit" }
        return result
    }

    fun restoreBackup(context: Context, input: InputStream): Int {
        val bytes = input.use { stream ->
            val output = ByteArrayOutputStream()
            val buffer = ByteArray(8192)
            var total = 0L
            while (true) {
                val count = stream.read(buffer)
                if (count < 0) break
                total += count
                require(total <= MAX_BACKUP_BYTES) { "Backup exceeds the 30 MB limit" }
                output.write(buffer, 0, count)
            }
            output.toByteArray()
        }
        return restoreBackup(context, bytes)
    }

    fun restoreBackup(context: Context, bytes: ByteArray): Int {
        require(bytes.isNotEmpty() && bytes.size.toLong() <= MAX_BACKUP_BYTES) { "Invalid backup size" }
        val root = try {
            JSONObject(String(bytes, StandardCharsets.UTF_8))
        } catch (failure: JSONException) {
            throw IllegalArgumentException("Backup is not valid JSON", failure)
        }
        require(GardenBackupRules.isSupportedBackup(
            root.optString("format"),
            root.optInt("schemaVersion", -1),
            root.optString("applicationId"),
        )) { "Unsupported or invalid DachaMate backup" }

        val schemaVersion = root.optInt("schemaVersion", -1)
        val preferencesJson = root.optJSONObject("preferences")
            ?: throw IllegalArgumentException("Backup is missing application data")
        val stagedPreferences = linkedMapOf<String, Map<String, Any>>()
        val keys = preferencesJson.keys()
        while (keys.hasNext()) {
            val fileName = keys.next()
            require(fileName in preferenceFiles) { "Backup contains an unknown preference store" }
            val valuesJson = preferencesJson.getJSONObject(fileName)
            val decoded = linkedMapOf<String, Any>()
            val valueKeys = valuesJson.keys()
            while (valueKeys.hasNext()) {
                val key = valueKeys.next()
                decoded[key] = decodePreference(valuesJson.getJSONObject(key))
            }
            stagedPreferences[fileName] = decoded
        }
        require(GardenBackupRules.missingRequiredStores(schemaVersion, stagedPreferences.keys).isEmpty()) {
            "Backup is incomplete and does not contain every data store required by its schema"
        }
        if (schemaVersion == 1 && "dachamate_care_reminders" !in stagedPreferences) {
            // Schema 1 backups predate care reminders. Restore them with an empty schedule.
            stagedPreferences["dachamate_care_reminders"] = emptyMap()
        }
        if (schemaVersion < 3 && WaterSupplyStore.PREFERENCES_NAME !in stagedPreferences) {
            // Schemas 1 and 2 predate water-source records. Preserve compatibility with an empty store.
            stagedPreferences[WaterSupplyStore.PREFERENCES_NAME] = emptyMap()
        }
        if (schemaVersion < 4 && GreenhouseStore.PREFERENCES_NAME !in stagedPreferences) {
            // Earlier schemas predate greenhouse structures and climate readings.
            stagedPreferences[GreenhouseStore.PREFERENCES_NAME] = emptyMap()
        }
        if (schemaVersion < 5 && IrrigationStore.PREFERENCES_NAME !in stagedPreferences) {
            // Earlier schemas predate irrigation systems and run history.
            stagedPreferences[IrrigationStore.PREFERENCES_NAME] = emptyMap()
        }

        if (schemaVersion < 6 && PreservationBatchStore.PREFERENCES_NAME !in stagedPreferences) {
            // Earlier schemas predate dated preservation batches.
            stagedPreferences[PreservationBatchStore.PREFERENCES_NAME] = emptyMap()
        }

        if (schemaVersion < 7 && HouseholdMemberStore.PREFERENCES_NAME !in stagedPreferences) {
            // Earlier backups predate local household profiles; do not retain profiles from a newer install.
            stagedPreferences[HouseholdMemberStore.PREFERENCES_NAME] = emptyMap()
        }

        val stagedPhotos = mutableListOf<Pair<String, ByteArray>>()
        val photos = root.optJSONArray("plantPhotos")
            ?: throw IllegalArgumentException("Backup is missing its plant photo collection")
        for (index in 0 until photos.length()) {
            val item = photos.getJSONObject(index)
            val name = PlantPhotoRules.normalizeFileName(item.optString("name"))
            require(GardenBackupRules.isSafePhotoFileName(name) && name == item.optString("name")) { "Backup contains an unsafe photo name" }
            val data = Base64.decode(item.getString("data"), Base64.DEFAULT)
            require(data.size <= 10 * 1024 * 1024) { "A restored plant photo exceeds the 10 MB limit" }
            require(stagedPhotos.none { it.first == name }) { "Backup contains duplicate photo names" }
            stagedPhotos += name to data
        }

        val referencedPhotos = referencedPhotoNames(
            stagedPreferences["dachamate_garden"]?.get("plants_json") as? String,
        ) + referencedAssetPhotoNames(
            stagedPreferences["dachamate_household_assets"]?.get("assets") as? String,
        )
        require(
            GardenBackupRules.missingReferencedPhotos(
                referencedPhotos,
                stagedPhotos.map { it.first }.toSet(),
            ).isEmpty(),
        ) {
            "Backup is missing one or more plant photos referenced by garden records"
        }

        // Validate all content before touching existing application data.
        val original: Map<String, Map<String, Any>> = stagedPreferences.keys.associateWith { name ->
            context.getSharedPreferences(name, Context.MODE_PRIVATE).all
                .mapNotNull { (key, value) -> value?.let { key to it } }
                .toMap()
        }
        val photoDirectory = File(context.filesDir, PHOTO_DIRECTORY)
        if (stagedPhotos.isNotEmpty()) {
            require((photoDirectory.exists() || photoDirectory.mkdirs()) && photoDirectory.isDirectory) {
                "Unable to prepare plant photo storage"
            }
        }
        try {
            replacePhotoFilesAtomically(
                photoDirectory,
                stagedPhotos,
                afterReplace = {
                    stagedPreferences.forEach { (name, values) ->
                        val prefs = context.getSharedPreferences(name, Context.MODE_PRIVATE)
                        val success = replacePreferences(prefs, values)
                        if (!success) throw IllegalStateException("Unable to restore preference store: $name")
                    }
                },
            )
        } catch (failure: Exception) {
            try {
                rollbackPreferenceStores(original) { name, oldValues ->
                    replacePreferences(context.getSharedPreferences(name, Context.MODE_PRIVATE), oldValues)
                }
            } catch (rollbackFailure: Exception) {
                failure.addSuppressed(rollbackFailure)
            }
            throw failure
        }

        return stagedPreferences.size + stagedPhotos.size
    }

    /**
     * Replaces same-name photos as well as adding new ones. Existing files are first
     * renamed to private rollback files; if any later replacement fails, earlier
     * replacements are rolled back in reverse order.
     */
    internal fun replacePhotoFilesAtomically(
        photoDirectory: File,
        stagedPhotos: List<Pair<String, ByteArray>>,
        renameFile: (File, File) -> Boolean = { source, destination -> source.renameTo(destination) },
        afterReplace: () -> Unit = {},
    ) {
        require(stagedPhotos.map { it.first }.toSet().size == stagedPhotos.size) {
            "Backup contains duplicate photo names"
        }
        if (stagedPhotos.isEmpty()) {
            afterReplace()
            return
        }
        require((photoDirectory.exists() || photoDirectory.mkdirs()) && photoDirectory.isDirectory) {
            "Unable to prepare plant photo storage"
        }
        val canonicalDirectory = photoDirectory.canonicalFile
        val staged = stagedPhotos.map { (name, data) ->
            require(GardenBackupRules.isSafePhotoFileName(name)) { "Unsafe photo name" }
            require(data.size <= 10 * 1024 * 1024) { "A restored plant photo exceeds the 10 MB limit" }
            val target = File(canonicalDirectory, name).canonicalFile
            require(target.parentFile == canonicalDirectory) { "Unsafe photo destination" }
            val temporary = File(canonicalDirectory, "$name.restore-tmp")
            val backup = File(canonicalDirectory, "$name.restore-backup-tmp")
            require(!temporary.exists()) { "A previous photo restore has an incomplete staging file" }
            require(!backup.exists()) { "A previous photo restore requires recovery" }
            Triple(target, temporary, backup)
        }
        val committed = mutableListOf<Triple<File, File, File>>()
        try {
            stagedPhotos.zip(staged).forEach { (photo, files) ->
                files.second.writeBytes(photo.second)
            }
            staged.forEach { (target, temporary, backup) ->
                if (target.exists()) {
                    require(target.isFile) { "Photo destination is not a regular file" }
                    require(target.renameTo(backup)) { "Unable to stage the existing plant photo" }
                }
                if (!renameFile(temporary, target)) {
                    val failure = IllegalStateException("Unable to restore a plant photo")
                    if (backup.exists() && !renameFile(backup, target)) {
                        failure.addSuppressed(
                            IllegalStateException("Unable to recover the original plant photo: " + target.name),
                        )
                    }
                    throw failure
                }
                committed += Triple(target, temporary, backup)
            }
            // Keep rollback copies until preference commits also succeed.
            afterReplace()
            committed.forEach { (_, _, backup) -> backup.delete() }
        } catch (failure: Exception) {
            committed.asReversed().forEach { (target, _, backup) ->
                target.delete()
                if (backup.exists() && !backup.renameTo(target)) {
                    failure.addSuppressed(IllegalStateException("Unable to roll back plant photo: " + target.name))
                }
            }
            throw failure
        } finally {
            staged.forEach { (_, temporary, _) -> temporary.delete() }
        }
    }

    /**
     * Attempts every preference rollback and surfaces any failed commit. A failed
     * recovery must never be silently presented as an ordinary restore failure.
     */
    internal fun rollbackPreferenceStores(
        original: Map<String, Map<String, Any>>,
        restoreStore: (String, Map<String, Any>) -> Boolean,
    ) {
        val failedStores = mutableListOf<String>()
        original.forEach { (name, values) ->
            if (!restoreStore(name, values)) failedStores += name
        }
        if (failedStores.isNotEmpty()) {
            throw IllegalStateException(
                "Unable to roll back preference stores: ${failedStores.sorted().joinToString()}",
            )
        }
    }

    private fun referencedAssetPhotoNames(rawAssets: String?): Set<String> {
        if (rawAssets.isNullOrBlank()) return emptySet()
        val assets = JSONArray(rawAssets)
        return buildSet {
            for (index in 0 until assets.length()) {
                val name = assets.getJSONObject(index).optString("photoFileName")
                if (name.isNotBlank()) {
                    require(GardenBackupRules.isSafePhotoFileName(name)) {
                        "Garden data contains an unsafe asset photo reference"
                    }
                    add(name)
                }
            }
        }
    }

    private fun referencedPhotoNames(rawPlants: String?): Set<String> {
        if (rawPlants.isNullOrBlank()) return emptySet()
        val plants = JSONArray(rawPlants)
        return buildSet {
            for (index in 0 until plants.length()) {
                val name = plants.getJSONObject(index).optString("photoFileName")
                if (name.isNotBlank()) {
                    require(GardenBackupRules.isSafePhotoFileName(name)) { "Garden data contains an unsafe photo reference" }
                    add(name)
                }
            }
        }
    }

    private fun encodePreference(value: Any): JSONObject = when (value) {
        is String -> JSONObject().put("type", "string").put("value", value)
        is Boolean -> JSONObject().put("type", "boolean").put("value", value)
        is Int -> JSONObject().put("type", "int").put("value", value)
        is Long -> JSONObject().put("type", "long").put("value", value)
        is Float -> JSONObject().put("type", "float").put("value", value.toDouble())
        is Set<*> -> {
            val values = JSONArray()
            value.filterIsInstance<String>().sorted().forEach(values::put)
            JSONObject().put("type", "string-set").put("value", values)
        }
        else -> throw IllegalArgumentException("Unsupported preference value type")
    }

    private fun decodePreference(value: JSONObject): Any = when (value.optString("type")) {
        "string" -> value.getString("value")
        "boolean" -> value.getBoolean("value")
        "int" -> value.getInt("value")
        "long" -> value.getLong("value")
        "float" -> value.getDouble("value").toFloat().also { require(it.isFinite()) }
        "string-set" -> {
            val values = value.getJSONArray("value")
            buildSet {
                for (index in 0 until values.length()) add(values.getString(index))
            }
        }
        else -> throw IllegalArgumentException("Backup contains an unsupported preference type")
    }

    private fun replacePreferences(preferences: SharedPreferences, values: Map<String, Any>): Boolean {
        val editor = preferences.edit().clear()
        values.forEach { (key, value) ->
            when (value) {
                is String -> editor.putString(key, value)
                is Boolean -> editor.putBoolean(key, value)
                is Int -> editor.putInt(key, value)
                is Long -> editor.putLong(key, value)
                is Float -> editor.putFloat(key, value)
                is Set<*> -> editor.putStringSet(key, value.filterIsInstance<String>().toSet())
                else -> throw IllegalArgumentException("Unsupported preference value type")
            }
        }
        return editor.commit()
    }
}

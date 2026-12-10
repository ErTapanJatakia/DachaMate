package com.dachamate.app.data

data class PlantProtectionGuide(
    val id: String,
    val category: String,
    val nameRu: String,
    val nameEn: String,
    val signsRu: String,
    val signsEn: String,
    val preventionRu: String,
    val preventionEn: String,
    val responseRu: String,
    val responseEn: String,
)

object PlantProtectionKnowledgeBase {
    private val entries = listOf(
        PlantProtectionGuide("aphids", "PEST", "Тля", "Aphids", "Колонии мелких насекомых на молодых побегах; листья скручиваются и становятся липкими.", "Clusters of small insects on young shoots; leaves curl and may become sticky.", "Регулярно осматривайте верхушки побегов; поддерживайте разнообразие полезных насекомых.", "Inspect shoot tips regularly and encourage beneficial insects.", "Смойте небольшие колонии струёй воды, удалите сильно поражённые верхушки и повторно осмотрите растение.", "Wash small colonies off with water, remove badly affected tips and re-check the plant."),
        PlantProtectionGuide("slugs", "PEST", "Слизни", "Slugs", "Неровные отверстия в листьях и слизистые следы, особенно после влажной ночи.", "Irregular holes in leaves and slime trails, especially after damp nights.", "Убирайте укрытия и растительные остатки, поливайте утром, осматривайте влажные места.", "Remove hiding places and debris, water in the morning and inspect damp areas.", "Собирайте вручную в сумерках, защищайте молодые растения физическими барьерами и уменьшайте избыточную влажность.", "Hand-pick at dusk, protect young plants with physical barriers and reduce excess moisture."),
        PlantProtectionGuide("cabbage-worms", "PEST", "Гусеницы капустных", "Cabbage caterpillars", "Объеденные листья, отверстия и экскременты; гусеницы могут прятаться снизу листа.", "Chewed leaves, holes and droppings; caterpillars may hide under leaves.", "Используйте сетку от насекомых и проверяйте нижнюю сторону листьев.", "Use insect mesh and inspect leaf undersides.", "Снимайте гусениц и кладки вручную; удаляйте сильно повреждённые листья.", "Remove caterpillars and egg clusters by hand; remove badly damaged leaves."),
        PlantProtectionGuide("spider-mites", "PEST", "Паутинный клещ", "Spider mites", "Мелкая светлая крапчатость, бронзовость листьев и тонкая паутина при сильном поражении.", "Fine pale stippling, bronzing and delicate webbing in heavier infestations.", "Избегайте пересушивания растений и регулярно проверяйте нижнюю сторону листьев.", "Avoid plant stress from drought and inspect leaf undersides regularly.", "Изолируйте сильно поражённые горшечные растения, смойте вредителей водой и повторяйте осмотр.", "Isolate heavily affected container plants, wash foliage with water and repeat inspections."),
        PlantProtectionGuide("powdery-mildew", "DISEASE", "Мучнистая роса", "Powdery mildew", "Белый мучнистый налёт на листьях и побегах.", "White powdery patches on leaves and shoots.", "Обеспечьте расстояние между растениями, движение воздуха и полив почвы, а не листьев.", "Provide spacing and airflow; water the soil rather than foliage.", "Удалите поражённые листья, не компостируйте больные остатки и избегайте загущения.", "Remove affected leaves, avoid composting diseased debris and reduce crowding."),
        PlantProtectionGuide("late-blight", "DISEASE", "Фитофтороз", "Late blight", "Быстро растущие тёмные пятна на листьях; во влажную погоду поражение может быстро распространяться.", "Fast-spreading dark leaf lesions; symptoms can advance quickly in wet weather.", "Не загущайте посадки, соблюдайте севооборот и избегайте намокания листвы.", "Avoid crowding, rotate crops and limit leaf wetness.", "Удалите поражённые части, не оставляйте заражённые остатки на грядке и проверьте соседние паслёновые.", "Remove affected parts, keep infected debris out of beds and inspect nearby nightshades."),
        PlantProtectionGuide("damping-off", "DISEASE", "Чёрная ножка рассады", "Damping-off", "Всходы темнеют у основания стебля, истончаются и падают.", "Seedlings darken and thin at the stem base, then collapse.", "Используйте чистые ёмкости и субстрат, не переувлажняйте и обеспечьте вентиляцию.", "Use clean trays and medium, avoid overwatering and provide ventilation.", "Удалите упавшие сеянцы вместе с прилегающим субстратом; дайте поверхности подсохнуть.", "Remove collapsed seedlings with nearby medium and allow the surface to dry."),
        PlantProtectionGuide("gray-mold", "DISEASE", "Серая гниль", "Gray mold", "Мягкие бурые участки и серый пушистый налёт на плодах, цветках или стеблях.", "Soft brown patches and gray fuzzy growth on fruit, flowers or stems.", "Убирайте отмершие части, обеспечьте проветривание и не оставляйте мокрые плоды.", "Remove dead material, improve airflow and avoid leaving wet fruit in place.", "Удалите поражённые части в сухую погоду и уменьшите влажность вокруг растения.", "Remove affected parts in dry weather and reduce humidity around the plant."),
        PlantProtectionGuide("whiteflies", "PEST", "Белокрылки", "Whiteflies", "При встряхивании растения взлетают мелкие белые насекомые; листья могут желтеть и становиться липкими.", "Tiny white insects fly up when foliage is disturbed; leaves may yellow and become sticky.", "Осматривайте нижнюю сторону листьев и используйте мелкоячеистую сетку в теплице.", "Inspect leaf undersides and use fine insect mesh in greenhouses.", "Изолируйте сильно поражённые растения, удалите наиболее заселённые листья и повторяйте осмотр.", "Isolate heavily affected plants, remove badly infested leaves and repeat inspections."),
        PlantProtectionGuide("cutworms", "PEST", "Совки и подгрызающие гусеницы", "Cutworms", "Молодые растения срезаны у поверхности почвы; рядом могут быть свернувшиеся гусеницы.", "Seedlings are severed near soil level; curled caterpillars may be found nearby.", "Удаляйте сорняки и растительные остатки, осматривайте почву вокруг молодых стеблей.", "Remove weeds and debris; inspect soil around young stems.", "Соберите обнаруженных гусениц вручную и установите защитные воротнички вокруг рассады.", "Hand-pick caterpillars and place protective collars around seedlings."),
        PlantProtectionGuide("bacterial-leaf-spot", "DISEASE", "Бактериальная пятнистость листьев", "Bacterial leaf spot", "Мелкие водянистые пятна с тёмной каймой; при влажности они могут сливаться.", "Small water-soaked spots with dark margins that may merge in humid conditions.", "Используйте чистый инструмент, не работайте с мокрыми растениями и соблюдайте севооборот.", "Use clean tools, avoid handling wet plants and rotate crops.", "Удалите сильно поражённые листья, продезинфицируйте инструмент и не сохраняйте заражённые остатки.", "Remove badly affected leaves, disinfect tools and do not retain infected debris."),
        PlantProtectionGuide("root-rot", "DISEASE", "Корневая гниль", "Root rot", "Увядание при влажной почве, потемневшие мягкие корни и замедленный рост.", "Wilting despite wet soil, dark soft roots and stunted growth.", "Обеспечьте дренаж, используйте чистый субстрат и не допускайте постоянного переувлажнения.", "Ensure drainage, use clean growing medium and avoid persistent waterlogging.", "Проверьте корни и дренаж; удалите погибшие части и скорректируйте полив.", "Inspect roots and drainage, remove dead tissue and correct watering."),

        PlantProtectionGuide("downy-mildew", "DISEASE", "Ложная мучнистая роса", "Downy mildew", "Жёлтые или бледные участки сверху листа и сероватый налёт снизу при влажности.", "Pale or yellow patches on upper leaf surfaces with downy growth underneath in humid conditions.", "Обеспечьте вентиляцию, избегайте полива по листьям и не загущайте посадки.", "Improve airflow, avoid overhead watering and reduce crowding.", "Удалите сильно поражённые листья, уменьшите влажность и наблюдайте за соседними растениями.", "Remove badly affected leaves, reduce humidity and monitor nearby plants."),
        PlantProtectionGuide("rust", "DISEASE", "Ржавчина", "Rust", "Оранжевые, жёлтые или коричневые порошащие пустулы на листьях.", "Orange, yellow or brown powdery pustules on leaves.", "Обеспечьте расстояние между растениями и удаляйте заражённые остатки.", "Provide spacing and remove infected debris.", "Удалите поражённые листья, не работайте с мокрой листвой и очистите инструмент.", "Remove affected leaves, avoid handling wet foliage and clean tools."),
        PlantProtectionGuide("flea-beetles", "PEST", "Крестоцветные блошки", "Flea beetles", "Многочисленные мелкие круглые отверстия в листьях молодых капустных культур.", "Numerous tiny round holes in leaves of young brassica crops.", "Используйте укрывную сетку сразу после высадки и удаляйте сорняки-хозяева.", "Use insect mesh soon after transplanting and remove host weeds.", "Защитите молодые растения сеткой и оцените повреждение новых листьев.", "Protect young plants with mesh and check new leaf growth."),
        PlantProtectionGuide("thrips", "PEST", "Трипсы", "Thrips", "Серебристые штрихи, мелкие чёрные точки и деформация молодых листьев или цветков.", "Silvery streaks, tiny dark specks and distorted young leaves or flowers.", "Регулярно осматривайте молодые листья и удаляйте сорняки рядом с посадками.", "Inspect young leaves regularly and remove nearby weeds.", "Изолируйте сильно поражённые контейнерные растения, смойте вредителей и повторите осмотр.", "Isolate heavily affected container plants, wash pests off and inspect again."),
    )

    fun all(languageTag: String): List<PlantProtectionGuide> =
        entries.sortedBy { if (languageTag == "en-IN") it.nameEn else it.nameRu }

    /** Searches names, symptoms, prevention and response notes in both bundled locales. */
    fun search(query: String, languageTag: String): List<PlantProtectionGuide> {
        val needle = query.trim()
        if (needle.isBlank()) return all(languageTag)
        val tokens = needle.lowercase()
            .split(Regex("[^\\p{L}\\p{N}]+"))
            .filter { it.length >= 2 }
            .distinct()
        return all(languageTag).mapNotNull { entry ->
            val fields = listOf(
                entry.id, entry.category, entry.nameRu, entry.nameEn,
                entry.signsRu, entry.signsEn,
                entry.preventionRu, entry.preventionEn,
                entry.responseRu, entry.responseEn,
            )
            val normalized = fields.map { it.lowercase() }
            val matches = if (tokens.isEmpty()) {
                normalized.any { it.contains(needle.lowercase()) }
            } else {
                tokens.all { token -> normalized.any { it.contains(token) } }
            }
            if (!matches) return@mapNotNull null
            val score = when {
                entry.id.equals(needle, ignoreCase = true) -> 0
                entry.nameEn.equals(needle, ignoreCase = true) || entry.nameRu.equals(needle, ignoreCase = true) -> 1
                entry.nameEn.startsWith(needle, ignoreCase = true) || entry.nameRu.startsWith(needle, ignoreCase = true) -> 2
                else -> 3
            }
            entry to score
        }.sortedWith(
            compareBy<Pair<PlantProtectionGuide, Int>> { it.second }
                .thenBy { if (languageTag == "en-IN") it.first.nameEn.lowercase() else it.first.nameRu.lowercase() }
        ).map { it.first }
    }
}

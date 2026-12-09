package com.dachamate.app.data

/** Curated, offline growing notes. Planting windows are indicative, not a local forecast. */
data class PlantGuide(
    val id: String,
    val nameRu: String,
    val nameEn: String,
    val seasonRu: String,
    val seasonEn: String,
    val lightRu: String,
    val lightEn: String,
    val soilRu: String,
    val soilEn: String,
    val waterRu: String,
    val waterEn: String,
    val companionsRu: String,
    val companionsEn: String,
    val avoidRu: String,
    val avoidEn: String,
    val adviceRu: String,
    val adviceEn: String,
)

object PlantKnowledgeBase {
    private val guides = listOf(
        PlantGuide("tomato", "Томат", "Tomato", "Посев на рассаду: конец зимы — весна; высадка после угрозы заморозков", "Start indoors in late winter to spring; transplant after frost risk", "Солнце, 6–8 часов в день", "Full sun, around 6–8 hours daily", "Плодородная, рыхлая, хорошо дренированная почва", "Fertile, loose, well-drained soil", "Регулярно и глубоко; избегайте постоянной сырости листьев", "Water deeply and consistently; keep foliage as dry as practical", "Базилик, морковь, салат", "Basil, carrot, lettuce", "Картофель рядом может повысить общие риски болезней", "Avoid planting close to potatoes where disease pressure is high", "Подвязывайте высокорослые сорта и удаляйте повреждённые листья.", "Stake tall varieties and remove damaged foliage."),
        PlantGuide("cucumber", "Огурец", "Cucumber", "Прямой посев после прогрева почвы; обычно поздняя весна", "Direct sow after soil warms, usually in late spring", "Солнце и защита от холодного ветра", "Full sun with shelter from cold winds", "Тёплая, богатая органикой, влажная, но дренированная", "Warm, organic-rich, moist but well-drained soil", "Частый равномерный полив, особенно при плодоношении", "Frequent, even watering, especially while fruiting", "Укроп, фасоль, салат", "Dill, beans, lettuce", "Шалфей и другие сильно пахнущие травы могут мешать уходу и сбору", "Keep aggressive herbs separate so they do not compete or obstruct care", "Собирайте плоды регулярно, чтобы поддерживать образование новых завязей.", "Harvest regularly to encourage continued fruiting."),
        PlantGuide("carrot", "Морковь", "Carrot", "Посев в открытый грунт весной; возможен повторный посев", "Direct sow in spring; succession sowing is possible", "Солнце или лёгкая полутень", "Full sun or light shade", "Глубокая, рыхлая, без свежего навоза и камней", "Deep, loose soil without fresh manure or stones", "Поддерживайте равномерную влажность при прорастании", "Keep moisture even during germination", "Лук, редис, салат", "Onion, radish, lettuce", "Укроп и другие зонтичные рядом могут усложнить севооборот", "Avoid repeatedly grouping with related umbellifer crops", "Прореживайте всходы, чтобы корнеплоды не теснили друг друга.", "Thin seedlings so roots have room to develop."),
        PlantGuide("potato", "Картофель", "Potato", "Посадка весной после прогрева почвы", "Plant in spring once soil begins to warm", "Солнечное место", "Sunny position", "Рыхлая, плодородная, хорошо дренированная", "Loose, fertile, well-drained soil", "Равномерная влажность; особенно важна при цветении и клубнеобразовании", "Even moisture, especially during flowering and tuber formation", "Фасоль, капуста, кукуруза", "Beans, cabbage, corn", "Томат, перец и баклажан — родственные паслёновые", "Tomato, pepper and eggplant are related nightshades", "Окучивайте кусты по мере роста и соблюдайте севооборот.", "Earth up as plants grow and rotate crop locations."),
        PlantGuide("lettuce", "Салат", "Lettuce", "Ранней весной и в прохладные периоды; повторный посев", "Early spring and other cool periods; succession sowing", "Солнце в прохладную погоду, полутень в жару", "Sun in cool weather; partial shade in heat", "Рыхлая, влагоёмкая, богатая органикой", "Loose, moisture-retentive, organic-rich soil", "Неглубокий регулярный полив", "Shallow, regular watering", "Морковь, редис, клубника", "Carrot, radish, strawberry", "Не допускайте сильного затенения быстрорастущими культурами", "Avoid heavy shade from taller, fast-growing crops", "Срезайте внешние листья или собирайте кочаны до стрелкования.", "Harvest outer leaves or heads before bolting."),
        PlantGuide("radish", "Редис", "Radish", "Ранней весной и в конце лета", "Early spring and late summer", "Солнце или лёгкая полутень", "Full sun or light shade", "Рыхлая, равномерно влажная", "Loose and evenly moist", "Регулярно; пересыхание делает корнеплоды жёсткими", "Regularly; dry soil can make roots tough", "Морковь, салат, горох", "Carrot, lettuce, peas", "Избегайте загущения и повторного выращивания на одном месте", "Avoid crowding and repeated planting in the same spot", "Сейте небольшими партиями с интервалами для непрерывного урожая.", "Sow small batches at intervals for a steady harvest."),
        PlantGuide("beetroot", "Свёкла", "Beetroot", "Весенний посев после прогрева почвы; возможен летний", "Sow in spring after soil warms; a summer sowing is possible", "Солнце или полутень", "Full sun or partial shade", "Умеренно плодородная, рыхлая, нейтральная", "Moderately fertile, loose, near-neutral soil", "Равномерная влажность без заболачивания", "Even moisture without waterlogging", "Лук, салат, капуста", "Onion, lettuce, cabbage", "Не загущайте посадки", "Avoid overcrowding", "Прореживайте пучковые всходы и используйте молодую зелень.", "Thin clustered seedlings and use young leaves."),
        PlantGuide("strawberry", "Клубника", "Strawberry", "Посадка весной или в конце лета — начале осени", "Plant in spring or late summer to early autumn", "Солнечное место", "Full sun", "Плодородная, дренированная, слабокислая", "Fertile, well-drained, slightly acidic", "Регулярно, не заливая сердечко растения", "Water regularly without soaking the crown", "Салат, шпинат, лук", "Lettuce, spinach, onion", "Избегайте соседства с культурами, имеющими общие почвенные болезни", "Avoid neighbours that share persistent soil-borne disease problems", "Удаляйте повреждённые листья и обновляйте старые посадки.", "Remove damaged leaves and renew ageing beds."),
        PlantGuide("basil", "Базилик", "Basil", "Посев в тепле; высадка после окончания заморозков", "Sow in warmth; transplant after frost risk has passed", "Солнце и тепло", "Warmth and full sun", "Лёгкая, плодородная, дренированная", "Light, fertile, well-drained", "Умеренно, после подсыхания верхнего слоя", "Moderately, when the surface begins to dry", "Томат, перец, салат", "Tomato, pepper, lettuce", "Не переносит холодную сырую почву", "Avoid cold, waterlogged soil", "Прищипывайте верхушки для ветвления и удаляйте цветоносы для листового урожая.", "Pinch tips for bushier growth; remove flower spikes for leaf production."),
        PlantGuide("dill", "Укроп", "Dill", "Прямой посев весной; повторяйте небольшими партиями", "Direct sow in spring; repeat in small batches", "Солнце или лёгкая полутень", "Full sun or light shade", "Лёгкая, умеренно плодородная", "Light, moderately fertile", "Умеренный полив", "Moderate watering", "Огурец, капуста, салат", "Cucumber, cabbage, lettuce", "Морковь и другие зонтичные лучше разделять при планировании севооборота", "Separate from carrots and related umbellifers when planning rotation", "Сейте на постоянное место: укроп плохо переносит пересадку.", "Sow in place; dill does not transplant well."),
        PlantGuide("onion", "Лук", "Onion", "Посадка севка весной; сроки зависят от сорта", "Plant sets in spring; timing varies by variety", "Солнце", "Full sun", "Рыхлая, дренированная, умеренно плодородная", "Loose, well-drained, moderately fertile", "Равномерно в период роста; сократите полив при созревании", "Even moisture during growth; reduce watering as bulbs mature", "Морковь, свёкла, клубника", "Carrot, beetroot, strawberry", "Фасоль и горох лучше размещать отдельно", "Keep beans and peas in a separate area", "Прекратите полив перед уборкой, когда листья начинают полегать.", "Reduce watering before harvest as tops begin to fall."),
        PlantGuide("cabbage", "Капуста", "Cabbage", "Рассада весной; поздние сорта можно высаживать позже", "Start seedlings in spring; later varieties can be planted later", "Солнце", "Full sun", "Плодородная, влагоёмкая, хорошо дренированная", "Fertile, moisture-retentive, well-drained", "Регулярный обильный полив без застоя", "Regular, generous watering without standing water", "Укроп, лук, свёкла", "Dill, onion, beetroot", "Другие крестоцветные увеличивают риск общих вредителей и болезней", "Other brassicas can increase shared pest and disease pressure", "Осматривайте нижнюю сторону листьев на наличие гусениц и кладок яиц.", "Inspect leaf undersides for caterpillars and egg clusters."),
    )

    fun all(languageTag: String): List<PlantGuide> = guides.sortedBy {
        if (languageTag == "en-IN") it.nameEn else it.nameRu
    }

    fun find(id: String): PlantGuide? = guides.firstOrNull { it.id == id }

    fun search(query: String, languageTag: String): List<PlantGuide> {
        val needle = query.trim()
        if (needle.isBlank()) return all(languageTag)
        return all(languageTag).filter { guide ->
            listOf(guide.nameRu, guide.nameEn, guide.seasonRu, guide.seasonEn)
                .any { it.contains(needle, ignoreCase = true) }
        }
    }
}

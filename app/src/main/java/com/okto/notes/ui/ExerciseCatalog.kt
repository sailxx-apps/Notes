package com.okto.notes.ui

/** Curated names are kept in pairs so search works in either language. */
internal data class CatalogExercise(val ru: String, val en: String, val metric: String = "strength", val group: String = "")
internal val exerciseCatalog: List<CatalogExercise> = buildList {
    val names = """
Жим штанги лёжа|Bench press
Жим штанги на наклонной скамье|Incline barbell press
Жим штанги на скамье с обратным наклоном|Decline barbell press
Жим штанги узким хватом|Close-grip bench press
Жим штанги широким хватом|Wide-grip bench press
Жим штанги с паузой|Paused bench press
Жим штанги с пола|Barbell floor press
Жим гантелей лёжа|Dumbbell bench press
Жим гантелей на наклонной скамье|Incline dumbbell press
Жим гантелей на скамье с обратным наклоном|Decline dumbbell press
Жим гантелей с пола|Dumbbell floor press
Жим одной гантели лёжа|Single-arm dumbbell press
Сведение гантелей лёжа|Dumbbell fly
Сведение гантелей на наклонной скамье|Incline dumbbell fly
Сведение рук в кроссовере|Cable crossover
Сведение рук в тренажёре|Pec deck fly
Жим в тренажёре для груди|Chest press machine
Жим в Смите лёжа|Smith machine bench press
Отжимания от пола|Push-up
Отжимания с широкой постановкой рук|Wide push-up
Отжимания узким хватом|Close-grip push-up
Алмазные отжимания|Diamond push-up
Отжимания с колен|Knee push-up
Отжимания с ногами на возвышении|Decline push-up
Отжимания от опоры|Incline push-up
Отжимания на брусьях|Dips
Отжимания на брусьях с акцентом на грудь|Chest dips
Пуловер с гантелью|Dumbbell pullover
Пуловер в кроссовере|Cable pullover
Подтягивания|Pull-up
Подтягивания обратным хватом|Chin-up
Подтягивания широким хватом|Wide-grip pull-up
Подтягивания нейтральным хватом|Neutral-grip pull-up
Подтягивания с резинкой|Band-assisted pull-up
Подтягивания в гравитроне|Assisted pull-up
Австралийские подтягивания|Inverted row
Тяга вертикального блока|Lat pulldown
Тяга вертикального блока обратным хватом|Reverse-grip lat pulldown
Тяга вертикального блока узким хватом|Close-grip lat pulldown
Тяга горизонтального блока|Seated cable row
Тяга горизонтального блока узким хватом|Close-grip cable row
Тяга горизонтального блока широким хватом|Wide-grip cable row
Тяга блока одной рукой|Single-arm cable row
Тяга штанги в наклоне|Bent-over barbell row
Тяга штанги обратным хватом|Reverse-grip barbell row
Тяга гантели в наклоне|Single-arm dumbbell row
Тяга гантелей в наклоне|Bent-over dumbbell row
Тяга гантелей с опорой на скамью|Chest-supported dumbbell row
Тяга Т-грифа|T-bar row
Тяга Т-грифа с упором грудью|Chest-supported T-bar row
Тяга в тренажёре для спины|Machine row
Тяга в Смите в наклоне|Smith machine row
Тяга верхнего блока прямыми руками|Straight-arm pulldown
Гиперэкстензия|Back extension
Обратная гиперэкстензия|Reverse hyperextension
Становая тяга|Deadlift
Становая тяга сумо|Sumo deadlift
Румынская тяга со штангой|Barbell Romanian deadlift
Румынская тяга с гантелями|Dumbbell Romanian deadlift
Румынская тяга на одной ноге|Single-leg Romanian deadlift
Тяга с трэп-грифом|Trap bar deadlift
Тяга штанги с плинтов|Block pull
Доброе утро со штангой|Barbell good morning
Шраги со штангой|Barbell shrug
Шраги с гантелями|Dumbbell shrug
Шраги в Смите|Smith machine shrug
Приседания со штангой|Barbell back squat
Фронтальные приседания|Front squat
Приседания с гантелью у груди|Goblet squat
Приседания с гантелями|Dumbbell squat
Приседания с собственным весом|Bodyweight squat
Приседания сумо|Sumo squat
Приседания с паузой|Paused squat
Приседания на ящик|Box squat
Приседания в Смите|Smith machine squat
Гакк-приседания|Hack squat
Жим ногами|Leg press
Жим ногами одной ногой|Single-leg press
Болгарские выпады|Bulgarian split squat
Выпады вперёд|Forward lunge
Выпады назад|Reverse lunge
Выпады в сторону|Lateral lunge
Выпады с гантелями|Dumbbell lunge
Ходьба выпадами|Walking lunge
Приседания в ножницах|Split squat
Зашагивания на платформу|Step-up
Приседания на одной ноге|Pistol squat
Разгибание ног в тренажёре|Leg extension
Разгибание одной ноги в тренажёре|Single-leg extension
Сгибание ног лёжа|Lying leg curl
Сгибание ног сидя|Seated leg curl
Сгибание одной ноги в тренажёре|Single-leg curl
Сгибание ног с фитболом|Swiss ball leg curl
Северное сгибание ног|Nordic hamstring curl
Ягодичный мост|Glute bridge
Ягодичный мост со штангой|Barbell glute bridge
Ягодичный мост на одной ноге|Single-leg glute bridge
Тяга штанги на ягодицы|Barbell hip thrust
Ягодичный мост в Смите|Smith machine hip thrust
Ягодичный мост в тренажёре|Machine hip thrust
Отведение ноги назад в кроссовере|Cable glute kickback
Отведение ноги назад с резинкой|Band glute kickback
Отведение ноги в сторону в кроссовере|Cable hip abduction
Отведение ног в тренажёре|Hip abduction machine
Приведение ног в тренажёре|Hip adduction machine
Подъём на носки стоя|Standing calf raise
Подъём на носки сидя|Seated calf raise
Подъём на носки в тренажёре|Machine calf raise
Подъём на носок одной ноги|Single-leg calf raise
Подъём носков стоя|Standing tibialis raise
Жим штанги стоя|Standing barbell overhead press
Жим штанги сидя|Seated barbell shoulder press
Жим гантелей сидя|Seated dumbbell shoulder press
Жим гантелей стоя|Standing dumbbell shoulder press
Жим Арнольда|Arnold press
Жим одной гантели над головой|Single-arm dumbbell press overhead
Жим плечами в тренажёре|Machine shoulder press
Жим плечами в Смите|Smith machine shoulder press
Жим штанги одной рукой в лэндмайне|Landmine press
Подъём гантелей в стороны|Dumbbell lateral raise
Подъём одной гантели в сторону|Single-arm lateral raise
Подъём рук в стороны в кроссовере|Cable lateral raise
Подъём рук в стороны в тренажёре|Machine lateral raise
Подъём гантелей перед собой|Dumbbell front raise
Подъём штанги перед собой|Barbell front raise
Разведение гантелей в наклоне|Bent-over rear delt fly
Разведение рук в обратной бабочке|Reverse pec deck
Разведение рук в кроссовере на заднюю дельту|Cable rear delt fly
Тяга каната к лицу|Face pull
Тяга штанги к подбородку|Barbell upright row
Тяга гантелей к подбородку|Dumbbell upright row
Сгибание рук со штангой|Barbell curl
Сгибание рук с EZ-грифом|EZ-bar curl
Сгибание рук с гантелями|Dumbbell curl
Попеременное сгибание рук с гантелями|Alternating dumbbell curl
Сгибание рук молотком|Hammer curl
Сгибание рук на наклонной скамье|Incline dumbbell curl
Концентрированное сгибание руки|Concentration curl
Сгибание рук на скамье Скотта|Preacher curl
Сгибание рук в кроссовере|Cable curl
Сгибание рук обратным хватом|Reverse curl
Сгибание рук в тренажёре|Machine biceps curl
Французский жим лёжа|Lying triceps extension
Французский жим с гантелями|Dumbbell triceps extension
Разгибание рук на верхнем блоке|Triceps pushdown
Разгибание рук с канатом|Rope triceps pushdown
Разгибание одной руки на блоке|Single-arm triceps pushdown
Разгибание рук из-за головы с гантелью|Overhead dumbbell triceps extension
Разгибание рук из-за головы на блоке|Overhead cable triceps extension
Разгибание руки с гантелью в наклоне|Dumbbell triceps kickback
Обратные отжимания от скамьи|Bench dips
Разгибание рук в тренажёре|Machine triceps extension
Сгибание запястий со штангой|Barbell wrist curl
Разгибание запястий со штангой|Reverse barbell wrist curl
Прогулка фермера|Farmer carry
Скручивания|Crunch
Обратные скручивания|Reverse crunch
Велосипедные скручивания|Bicycle crunch
Скручивания на блоке|Cable crunch
Скручивания на фитболе|Swiss ball crunch
Подъём корпуса|Sit-up
Подъём ног лёжа|Lying leg raise
Подъём ног в висе|Hanging leg raise
Подъём коленей в висе|Hanging knee raise
Подъём коленей в упоре|Captain's chair knee raise
Русские скручивания|Russian twist
Дровосек в кроссовере|Cable woodchop
Птица-собака|Bird dog
Мёртвый жук|Dead bug
Раскатывание ролика для пресса|Ab wheel rollout
Скручивания в тренажёре|Ab crunch machine
Повороты корпуса в тренажёре|Torso rotation machine
Касание пяток лёжа|Heel touches
Планка с касанием плеч|Plank shoulder taps
Скалолаз|Mountain climber
Бёрпи|Burpee
Прыжки на тумбу|Box jump
Прыжки с приседанием|Jump squat
Прыжки выпадами|Jump lunge
Выпрыгивания из полуприседа|Squat jump
Махи гирей|Kettlebell swing
Рывок гири|Kettlebell snatch
Взятие гири на грудь|Kettlebell clean
Турецкий подъём|Turkish get-up
Толкание саней|Sled push
Тяга саней|Sled pull
Шаги с резинкой в стороны|Lateral band walk
Отведение ноги лёжа на боку|Side-lying leg raise
Раскладушка с резинкой|Banded clamshell
Пожарный гидрант|Fire hydrant
Ослиные удары|Donkey kicks
Приседания у стены|Wall squat
Вращение плеча наружу с резинкой|Band external rotation
Вращение плеча внутрь с резинкой|Band internal rotation
Растягивание резинки перед собой|Band pull-apart
Сведение лопаток в висе|Scapular pull-up
Отжимания лопатками|Scapular push-up
""".trimIndent().lines()
    names.forEach { line -> val parts = line.split('|'); add(CatalogExercise(parts[0], parts[1])) }
    val timed = """
Планка|Plank
Боковая планка|Side plank
Обратная планка|Reverse plank
Планка на прямых руках|High plank
Планка на одной ноге|Single-leg plank
Стульчик у стены|Wall sit
Скакалка|Jump rope
Берпи на время|Timed burpees
Вис на перекладине|Dead hang
Растяжка сгибателей бедра|Hip flexor stretch
Растяжка задней поверхности бедра|Hamstring stretch
Растяжка квадрицепса|Quadriceps stretch
Растяжка икр|Calf stretch
Растяжка груди|Chest stretch
Поза ребёнка|Child's pose
Поза голубя|Pigeon pose
""".trimIndent().lines()
    timed.forEach { line -> val parts = line.split('|'); add(CatalogExercise(parts[0], parts[1], "time")) }
    val distance = """
Бег|Running
Бег на дорожке|Treadmill running
Ходьба|Walking
Ходьба на дорожке|Treadmill walking
Велосипед|Cycling
Велотренажёр|Stationary bike
Гребной тренажёр|Rowing machine
Эллиптический тренажёр|Elliptical
Плавание|Swimming
""".trimIndent().lines()
    distance.forEach { line -> val parts = line.split('|'); add(CatalogExercise(parts[0], parts[1], "distance")) }

    val more = """
Сгибание рук на бицепс с резинкой|Resistance band biceps curl
Сгибание рук на бицепс на нижнем блоке|Low cable biceps curl
Сгибание рук с гантелями хватом молот|Dumbbell hammer curl
Сгибание рук на бицепс с верхнего блока|High cable biceps curl
Жим Свенда|Svend press
Отжимания с узкой опорой|Close-grip incline push-up
Тяга резинки к поясу сидя|Seated resistance band row
Тяга гантели к поясу с опорой|Supported single-arm dumbbell row
Приседание с гирей у груди|Kettlebell goblet squat
Ягодичный мост с резинкой|Banded glute bridge
Разведение рук с резинкой стоя|Standing band lateral raise
Разгибание рук на трицепс с резинкой|Resistance band triceps extension
Скручивания с поднятыми ногами|Legs-raised crunch
Касание плеч в упоре лёжа|Shoulder taps
""".trimIndent().lines()
    more.forEach { line -> val parts = line.split('|'); add(CatalogExercise(parts[0], parts[1])) }

    // Appended to preserve the indices of existing exercise photographs.
    val additions = """
chest|Бабочка обычным хватом|Pec deck fly standard grip
chest|Бабочка обратным хватом|Reverse-grip pec deck fly
chest|Сведение одной руки в кроссовере|Single-arm cable chest fly
chest|Сведение рук в кроссовере снизу вверх|Low-to-high cable fly
chest|Сведение рук в кроссовере сверху вниз|High-to-low cable fly
chest|Жим гантелей нейтральным хватом|Neutral-grip dumbbell press
chest|Жим штанги в Смите на наклонной скамье|Incline Smith machine bench press
back|Тяга верхнего блока нейтральным хватом|Neutral-grip lat pulldown
back|Тяга верхнего блока обратным хватом|Reverse-grip lat pulldown
back|Тяга верхнего блока одной рукой|Single-arm lat pulldown
back|Тяга горизонтального блока широким хватом|Wide-grip seated cable row
back|Тяга горизонтального блока обратным хватом|Reverse-grip seated cable row
back|Тяга штанги в наклоне обратным хватом|Reverse-grip barbell row
back|Тяга Т-грифа с упором грудью|Chest-supported T-bar row
back|Тяга гантелей на наклонной скамье|Incline bench dumbbell row
legs|Болгарские выпады с гантелями|Dumbbell Bulgarian split squat
legs|Болгарские выпады в Смите|Smith machine Bulgarian split squat
legs|Приседания со штангой на груди|Barbell front squat
legs|Приседания сумо с гантелью|Dumbbell sumo squat
legs|Румынская тяга с гантелями на одной ноге|Single-leg dumbbell Romanian deadlift
legs|Жим ногами одной ногой|Single-leg press
legs|Разгибание ног по одной|Single-leg extension
legs|Сгибание ног по одной|Single-leg curl
legs|Ягодичный мост в Смите|Smith machine glute bridge
legs|Подъём на носки в тренажёре сидя|Seated machine calf raise
shoulders|Жим гантелей сидя нейтральным хватом|Neutral-grip seated dumbbell shoulder press
shoulders|Жим одной гантели сидя|Single-arm seated dumbbell shoulder press
shoulders|Разведение гантелей в стороны сидя|Seated dumbbell lateral raise
shoulders|Разведение одной руки на нижнем блоке|Single-arm cable lateral raise
shoulders|Обратная бабочка в тренажёре|Reverse pec deck fly
shoulders|Тяга каната к лицу сидя|Seated cable face pull
biceps|Сгибание рук со штангой обратным хватом|Reverse-grip barbell curl
biceps|Сгибание рук с EZ-штангой на скамье Скотта|EZ-bar preacher curl
biceps|Сгибание одной руки с гантелью на скамье Скотта|Single-arm dumbbell preacher curl
biceps|Сгибание рук с гантелями на наклонной скамье|Incline dumbbell curl
biceps|Сгибание рук с канатом на нижнем блоке|Cable rope hammer curl
triceps|Разгибание рук с канатом на блоке|Cable rope triceps pushdown
triceps|Разгибание одной руки на верхнем блоке|Single-arm cable triceps pushdown
triceps|Разгибание рук с гантелью из-за головы сидя|Seated overhead dumbbell triceps extension
triceps|Французский жим с EZ-штангой лёжа|EZ-bar lying triceps extension
triceps|Разгибание руки с гантелью в наклоне|Dumbbell triceps kickback
core|Скручивания на верхнем блоке с канатом|Cable rope crunch
core|Подъём коленей в висе|Hanging knee raise
core|Подъём ног на брусьях|Captain's chair leg raise
core|Русские повороты с гантелью|Dumbbell Russian twist
core|Боковые наклоны с гантелью|Dumbbell side bend
biceps|Молотки сидя|Seated dumbbell hammer curl
chest|Разведение рук в бабочке|Pec deck chest fly
""".trimIndent().lines()
    additions.forEach { line -> val parts = line.split('|'); add(CatalogExercise(parts[1], parts[2], group = parts[0])) }

}

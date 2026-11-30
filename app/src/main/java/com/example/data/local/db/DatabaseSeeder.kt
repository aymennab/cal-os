package com.example.data.local.db

import com.example.data.local.entity.CustomEquipmentEntity
import com.example.data.local.entity.ExerciseEntity
import com.example.data.local.entity.ExerciseVariationEntity
import com.example.data.local.entity.ProgramVersionEntity
import com.example.data.local.entity.SkillProgressionEntity
import com.example.data.local.entity.SkillStageEntity
import com.example.data.local.entity.TrainingProgramEntity
import com.example.data.local.entity.WeeklyScheduleSlotEntity
import com.example.data.local.entity.WorkoutTemplateEntity
import com.example.data.local.entity.WorkoutTemplateExerciseEntity
import com.example.domain.model.AppDayOfWeek
import com.example.domain.model.DifficultyLevel
import com.example.domain.model.ExerciseType
import com.example.domain.model.MovementPattern
import com.example.domain.model.MuscleCategory
import com.example.domain.model.ScheduleSlotType
import com.example.domain.model.VariationType
import com.example.domain.model.WorkoutSectionType
import com.example.domain.util.DateUtil
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

@JsonClass(generateAdapter = true)
data class ProgramSnapshotPayload(
  val program: TrainingProgramEntity,
  val workouts: List<WorkoutTemplateEntity>,
  val exercises: List<WorkoutTemplateExerciseEntity>,
  val scheduleSlots: List<WeeklyScheduleSlotEntity>
)

object DatabaseSeeder {

  private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
  private val snapshotAdapter = moshi.adapter(ProgramSnapshotPayload::class.java)

  fun defaultEquipment(): List<CustomEquipmentEntity> = listOf(
    CustomEquipmentEntity("eq_pullup_bar", "PULL_UP_BAR", "Pull-up Bar", "عقلة / بار سحب", isAvailable = true, isBuiltIn = true),
    CustomEquipmentEntity("eq_parallel_bars", "PARALLEL_BARS", "Parallel Bars", "متوازي", isAvailable = false, isBuiltIn = true),
    CustomEquipmentEntity("eq_dip_station", "DIP_STATION", "Dip Station", "محطة غطس", isAvailable = false, isBuiltIn = true),
    CustomEquipmentEntity("eq_resistance_bands", "RESISTANCE_BANDS", "Resistance Bands", "حبال مقاومة", isAvailable = true, isBuiltIn = true),
    CustomEquipmentEntity("eq_gym_equipment", "GYM_EQUIPMENT", "Gym / Rings / Bench", "أدوات نادي / حلقات / بنش", isAvailable = false, isBuiltIn = true),
    CustomEquipmentEntity("eq_none", "NONE", "No Equipment (Bodyweight)", "بدون أدوات (وزن الجسم)", isAvailable = true, isBuiltIn = true)
  )

  fun defaultExercises(): List<ExerciseEntity> = listOf(
    ex(
      id = "ex_pull_ups",
      nameEn = "Pull-ups",
      nameAr = "عقلة (سحب علوي)",
      primary = MuscleCategory.BACK,
      secondary = "BICEPS,FOREARMS,CORE",
      equipment = "PULL_UP_BAR",
      difficulty = DifficultyLevel.INTERMEDIATE,
      pattern = MovementPattern.VERTICAL_PULL,
      type = ExerciseType.REPS,
      instEn = "Grip the bar slightly wider than shoulder-width with palms facing away. Depress shoulders before pulling chest toward the bar, then lower with control to full elbow extension.",
      instAr = "أمسك البار بقبضة أوسع قليلاً من الكتفين مع توجيه راحتي اليد للأمام. اسحب الكتفين للأسفل ثم ارفع الصدر باتجاه البار، وانزل بتحكم حتى فرد المرفقين بالكامل.",
      mistakesEn = "Kipping with momentum, shrugging shoulders toward ears, cutting bottom range short.",
      mistakesAr = "استخدام الاندفاع بالرجلين، رفع الكتفين نحو الأذنين، عدم النزول الكامل في الأسفل.",
      safetyEn = "Avoid forcing reps with sharp elbow or shoulder pain. Warm up scapular depression first.",
      safetyAr = "تجنب إكمال التكرارات عند الشعور بألم حاد في المرفق أو الكتف. ابدأ بإحماء لوحي الكتف.",
      alt = "ex_chin_ups,ex_australian_rows",
      easier = "ex_negative_pull_ups,ex_australian_rows",
      harder = "ex_archer_pull_ups"
    ),
    ex(
      id = "ex_chin_ups",
      nameEn = "Chin-ups",
      nameAr = "عقلة بقبضة معكوسة",
      primary = MuscleCategory.BICEPS,
      secondary = "BACK,FOREARMS",
      equipment = "PULL_UP_BAR",
      difficulty = DifficultyLevel.INTERMEDIATE,
      pattern = MovementPattern.VERTICAL_PULL,
      type = ExerciseType.REPS,
      instEn = "Hold the bar shoulder-width apart with palms facing you. Engage lats and biceps to pull chin cleanly above the bar without craning your neck.",
      instAr = "أمسك البار بعرض الكتفين مع توجيه راحتي اليد نحوك. فعّل عضلات الظهر والبايسبس لرفع الذقن فوق البار دون ثني الرقبة للأعلى.",
      mistakesEn = "Flaring elbows far forward, swinging legs, half-extension at the bottom.",
      mistakesAr = "فتح المرفقين بشكل مبالغ، تأرجح الساقين، عدم مد الذراعين بالكامل.",
      safetyEn = "Control the eccentric descent to protect bicep tendons and forearms.",
      safetyAr = "تحكم في مرحلة النزول لحماية أوتار البايسبس والساعدين.",
      alt = "ex_pull_ups",
      easier = "ex_australian_rows,ex_negative_pull_ups",
      harder = "ex_pull_ups"
    ),
    ex(
      id = "ex_australian_rows",
      nameEn = "Australian Rows",
      nameAr = "سحب أفقي (رو أسترالي)",
      primary = MuscleCategory.BACK,
      secondary = "BICEPS,SHOULDERS,CORE",
      equipment = "PULL_UP_BAR,PARALLEL_BARS",
      difficulty = DifficultyLevel.BEGINNER,
      pattern = MovementPattern.HORIZONTAL_PULL,
      type = ExerciseType.REPS,
      instEn = "Set a low bar around hip to waist height. Hang underneath with a rigid straight body line, pull your sternum to the bar, pause briefly, and lower smoothly.",
      instAr = "اضبط باراً منخفضاً بارتفاع الخصر تقريباً. استلقِ تحته بجسم مستقيم ومشدود، اسحب الصدر نحو البار، توقف لحظة ثم انزل بسلاسة.",
      mistakesEn = "Sagging hips, shrugging neck, pulling toward the throat instead of chest.",
      mistakesAr = "هبوط الحوض، شد الرقبة للأعلى، السحب نحو الحلق بدلاً من الصدر.",
      safetyEn = "Check bar stability before leaning your full weight back.",
      safetyAr = "تأكد من ثبات البار قبل إسناد وزن جسمك الكامل عليه.",
      alt = "ex_pull_ups",
      easier = "ex_scapular_pulls",
      harder = "ex_pull_ups"
    ),
    ex(
      id = "ex_negative_pull_ups",
      nameEn = "Negative Pull-ups",
      nameAr = "سحب سلبي (نزول بطيء)",
      primary = MuscleCategory.BACK,
      secondary = "BICEPS,FOREARMS",
      equipment = "PULL_UP_BAR",
      difficulty = DifficultyLevel.BEGINNER,
      pattern = MovementPattern.VERTICAL_PULL,
      type = ExerciseType.REPS,
      instEn = "Step onto a box to start at the top position with chest near the bar. Hold briefly, then lower steadily for 3 to 5 seconds until arms are straight.",
      instAr = "استخدم منصة للبدء من أعلى نقطة والبار قرب الصدر. اثبت لحظة ثم انزل ببطء وثبات لمدة ٣ إلى ٥ ثوانٍ حتى استقامة الذراعين.",
      mistakesEn = "Dropping too quickly through the middle range, kicking off uncontrollably.",
      mistakesAr = "السقوط السريع في منتصف الحركة، القفز بقوة زائدة.",
      safetyEn = "Stop the set when you can no longer control a 2-second descent.",
      safetyAr = "أنهِ المجموعة عندما تعجز عن التحكم في النزول لمدة ثانيتين على الأقل.",
      alt = "ex_australian_rows",
      easier = "ex_scapular_pulls",
      harder = "ex_pull_ups"
    ),
    ex(
      id = "ex_archer_pull_ups",
      nameEn = "Archer Pull-ups",
      nameAr = "سحب آرتشر (جانبي)",
      primary = MuscleCategory.BACK,
      secondary = "BICEPS,FOREARMS,CORE",
      equipment = "PULL_UP_BAR",
      difficulty = DifficultyLevel.ADVANCED,
      pattern = MovementPattern.VERTICAL_PULL,
      type = ExerciseType.REPS,
      instEn = "Use a wide grip. Pull toward one hand while keeping the opposite arm straight for assistance, alternating sides cleanly.",
      instAr = "استخدم قبضة واسعة. اسحب الجسم باتجاه يد واحدة مع إبقاء الذراع الأخرى مستقيمة للمساعدة، مع التبديل بين الجانبين.",
      mistakesEn = "Bending the assisting arm excessively, twisting the torso.",
      mistakesAr = "ثني الذراع المساعدة كثيراً، التواء الجذع.",
      safetyEn = "Requires solid strict pull-up strength before attempting.",
      safetyAr = "يتطلب إتقان العقلة الصارمة أولاً قبل تجربته.",
      alt = "ex_pull_ups",
      easier = "ex_pull_ups",
      harder = ""
    ),
    ex(
      id = "ex_scapular_pulls",
      nameEn = "Scapular Pulls",
      nameAr = "سحب لوحي الكتف",
      primary = MuscleCategory.BACK,
      secondary = "SHOULDERS,FOREARMS",
      equipment = "PULL_UP_BAR",
      difficulty = DifficultyLevel.BEGINNER,
      pattern = MovementPattern.VERTICAL_PULL,
      type = ExerciseType.REPS,
      instEn = "Hang from the bar with straight elbows. Without bending your arms, pull your shoulder blades down and slightly together, pause, and release.",
      instAr = "تعلق بالبار بذراعين مستقيمتين. دون ثني المرفقين، اسحب لوحي الكتف للأسفل وللخلف، اثبت لحظة ثم استرخِ بتحكم.",
      mistakesEn = "Bending elbows to fake range, swinging the lower body.",
      mistakesAr = "ثني المرفقين، تأرجح الجزء السفلي من الجسم.",
      safetyEn = "Great warm-up drill; keep motion crisp and pain-free.",
      safetyAr = "ممتاز للإحماء؛ حافظ على حركة سلسة وخالية من الألم.",
      alt = "ex_ytw_raises",
      easier = "",
      harder = "ex_australian_rows"
    ),
    ex(
      id = "ex_ytw_raises",
      nameEn = "Y-T-W Raises",
      nameAr = "رفعات الكتف Y-T-W",
      primary = MuscleCategory.SHOULDERS,
      secondary = "BACK",
      equipment = "NONE",
      difficulty = DifficultyLevel.BEGINNER,
      pattern = MovementPattern.MOBILITY_FLOW,
      type = ExerciseType.REPS,
      instEn = "Lie prone on the floor or hinge forward at the hips. Lift arms sequentially into Y, T, and W shapes by squeezing mid-back and rear delts.",
      instAr = "استلقِ على البطن أو انحنِ للأمام من الورك. ارفع الذراعين بالتتابع على شكل حروف Y و T و W مع عصر عضلات منتصف الظهر والكتف الخلفي.",
      mistakesEn = "Over-arching the lower back, rushing through reps with neck tension.",
      mistakesAr = "تقوس أسفل الظهر بشكل مبالغ، الاستعجال مع شد الرقبة.",
      safetyEn = "Keep thumbs pointing upward and movements slow.",
      safetyAr = "وجّه الإبهام للأعلى واجعل الحركة بطيئة ومضبوطة.",
      alt = "ex_scapular_pulls",
      easier = "",
      harder = "ex_australian_rows"
    ),
    ex(
      id = "ex_push_ups",
      nameEn = "Push-ups",
      nameAr = "تمرين الضغط",
      primary = MuscleCategory.CHEST,
      secondary = "TRICEPS,SHOULDERS,CORE",
      equipment = "NONE",
      difficulty = DifficultyLevel.BEGINNER,
      pattern = MovementPattern.HORIZONTAL_PUSH,
      type = ExerciseType.REPS,
      instEn = "Place hands slightly wider than shoulders. Brace core and glutes in a straight plank, lower chest near the floor with elbows angled ~45 degrees, and press up.",
      instAr = "ضع اليدين أوسع قليلاً من الكتفين. شد الجذع والأرداف في خط مستقيم، انزل بالصدر قرب الأرض مع مرفقين بزاوية ٤٥ درجة تقريباً، ثم ادفع للأعلى.",
      mistakesEn = "Flaring elbows out to 90 degrees, sagging lower back, partial depth.",
      mistakesAr = "فتح المرفقين بزاوية ٩٠ درجة، هبوط أسفل الظهر، نزول غير كامل.",
      safetyEn = "Elevate hands on a stable bench if wrist discomfort or form breakdown occurs.",
      safetyAr = "ارفع اليدين على سطح ثابت إذا شعرت بألم في المعصم أو فقدان الاستقامة.",
      alt = "ex_close_grip_push_ups",
      easier = "ex_incline_push_ups",
      harder = "ex_pseudo_planche_push_ups"
    ),
    ex(
      id = "ex_incline_push_ups",
      nameEn = "Incline Push-ups",
      nameAr = "ضغط مائل للأعلى",
      primary = MuscleCategory.CHEST,
      secondary = "TRICEPS,SHOULDERS,CORE",
      equipment = "NONE",
      difficulty = DifficultyLevel.BEGINNER,
      pattern = MovementPattern.HORIZONTAL_PUSH,
      type = ExerciseType.REPS,
      instEn = "Place hands on an elevated sturdy surface such as a bench or rail. Keep a straight body line and lower chest to the edge before pressing back.",
      instAr = "ضع اليدين على سطح مرتفع وثابت مثل مقعد أو حاجز. حافظ على استقامة الجسم وانزل بالصدر نحو الحافة ثم ادفع.",
      mistakesEn = "Pushing hips back, bending the neck forward.",
      mistakesAr = "دفع الورك للخلف، ثني الرقبة للأمام.",
      safetyEn = "Verify the elevated surface will not slide.",
      safetyAr = "تأكد من عدم انزلاق السطح المرتفع.",
      alt = "ex_push_ups",
      easier = "",
      harder = "ex_push_ups"
    ),
    ex(
      id = "ex_close_grip_push_ups",
      nameEn = "Close-grip Push-ups",
      nameAr = "ضغط بقبضة ضيقة",
      primary = MuscleCategory.TRICEPS,
      secondary = "CHEST,SHOULDERS,CORE",
      equipment = "NONE",
      difficulty = DifficultyLevel.INTERMEDIATE,
      pattern = MovementPattern.HORIZONTAL_PUSH,
      type = ExerciseType.REPS,
      instEn = "Position hands directly beneath shoulders or slightly narrower. Keep elbows tucked close to your ribs during descent and lock out strongly.",
      instAr = "ضع اليدين أسفل الكتفين مباشرة أو أضيق قليلاً. أبقِ المرفقين قريبين من الجذع أثناء النزول ثم ادفع للأعلى بقوة.",
      mistakesEn = "Allowing elbows to wing outward, sagging hips.",
      mistakesAr = "انحراف المرفقين للخارج، هبوط الورك.",
      safetyEn = "If wrists feel pinched, turn fingers slightly outward.",
      safetyAr = "إذا شعرت بضغط على المعصم، أدر الأصابع للخارج قليلاً.",
      alt = "ex_push_ups,ex_assisted_dips",
      easier = "ex_push_ups",
      harder = "ex_dips"
    ),
    ex(
      id = "ex_pike_push_ups",
      nameEn = "Pike Push-ups",
      nameAr = "ضغط بايك (للكتف)",
      primary = MuscleCategory.SHOULDERS,
      secondary = "TRICEPS,CORE",
      equipment = "NONE",
      difficulty = DifficultyLevel.INTERMEDIATE,
      pattern = MovementPattern.VERTICAL_PUSH,
      type = ExerciseType.REPS,
      instEn = "Form an inverted V with hips high. Shift weight slightly forward as you lower the crown of your head in front of your hands (forming a triangle), then press back.",
      instAr = "شكّل حرف V مقلوب برفع الحوض للأعلى. انقل الوزن قليلاً للأمام أثناء نزول أعلى الرأس أمام اليدين على شكل مثلث، ثم ادفع للعودة.",
      mistakesEn = "Dropping head straight between hands instead of forward, flaring elbows wide.",
      mistakesAr = "إنزال الرأس بين اليدين مباشرة بدلاً من أمامهما، فتح المرفقين للخارج.",
      safetyEn = "Stop before neck compression; control every inch near the floor.",
      safetyAr = "توقف قبل الضغط على الرقبة وتحكم في النزول قرب الأرض.",
      alt = "ex_push_ups",
      easier = "ex_incline_push_ups",
      harder = "ex_wall_handstand_hold"
    ),
    ex(
      id = "ex_pseudo_planche_push_ups",
      nameEn = "Pseudo-Planche Push-ups",
      nameAr = "ضغط شبه بلانش",
      primary = MuscleCategory.SHOULDERS,
      secondary = "CHEST,TRICEPS,CORE,FOREARMS",
      equipment = "NONE",
      difficulty = DifficultyLevel.ADVANCED,
      pattern = MovementPattern.HORIZONTAL_PUSH,
      type = ExerciseType.REPS,
      instEn = "Turn hands slightly outward, lean shoulders past your wrists in a protracted plank, and press while maintaining the forward lean.",
      instAr = "وجّه الأصابع قليلاً للخارج، قدّم الكتفين للأمام أمام المعصمين مع إطالة لوح الكتف، ثم نفّذ الضغط مع الحفاظ على الميل الأمامي.",
      mistakesEn = "Losing forward lean at the bottom, sagging lower back.",
      mistakesAr = "فقدان الميل الأمامي في الأسفل، تقوس أسفل الظهر.",
      safetyEn = "Warm up wrists thoroughly before loading deep wrist extension.",
      safetyAr = "أحمِ المعصمين جيداً قبل تحميلهما بهذا الميل الأمامي.",
      alt = "ex_pike_push_ups",
      easier = "ex_push_ups",
      harder = ""
    ),
    ex(
      id = "ex_dips",
      nameEn = "Parallel Bar Dips",
      nameAr = "غطس على المتوازي",
      primary = MuscleCategory.TRICEPS,
      secondary = "CHEST,SHOULDERS",
      equipment = "PARALLEL_BARS,DIP_STATION",
      difficulty = DifficultyLevel.INTERMEDIATE,
      pattern = MovementPattern.VERTICAL_PUSH,
      type = ExerciseType.REPS,
      instEn = "Support yourself with locked arms and depressed shoulders. Lower until upper arms are roughly parallel to the floor, then press back to full lockout.",
      instAr = "اسند جسمك بذراعين ممدودتين وكتفين منخفضين. انزل حتى يوازي العضد الأرض تقريباً، ثم ادفع للعودة إلى الاستقامة الكاملة.",
      mistakesEn = "Rolling shoulders forward at the bottom, excessive swinging.",
      mistakesAr = "تدوير الكتفين للأمام في الأسفل، التأرجح الزائد.",
      safetyEn = "Do not drop deeper than shoulder mobility comfortably allows.",
      safetyAr = "لا تنزل أعمق مما تسمح به مرونة كتفيك براحة.",
      alt = "ex_close_grip_push_ups",
      easier = "ex_assisted_dips",
      harder = ""
    ),
    ex(
      id = "ex_assisted_dips",
      nameEn = "Assisted Dips",
      nameAr = "غطس بمساعدة",
      primary = MuscleCategory.TRICEPS,
      secondary = "CHEST,SHOULDERS",
      equipment = "PARALLEL_BARS,DIP_STATION,RESISTANCE_BANDS",
      difficulty = DifficultyLevel.BEGINNER,
      pattern = MovementPattern.VERTICAL_PUSH,
      type = ExerciseType.ASSISTED,
      instEn = "Use a resistance band under knees/feet or light toe support on the ground to reduce load while maintaining strict shoulder position and controlled depth.",
      instAr = "استخدم حبل مقاومة تحت الركبتين أو القدمين أو دعماً خفيفاً بالأصابع لتقليل الحمل مع الحفاظ على ثبات الكتفين والعمق المضبوط.",
      mistakesEn = "Shrugging shoulders up toward ears, bouncing off the bottom.",
      mistakesAr = "رفع الكتفين نحو الأذنين، الارتداد السريع من الأسفل.",
      safetyEn = "Secure resistance band carefully so it cannot slip off the bars.",
      safetyAr = "ثبّت حبل المقاومة جيداً حتى لا ينزلق عن البار.",
      alt = "ex_close_grip_push_ups",
      easier = "ex_incline_push_ups",
      harder = "ex_dips"
    ),
    ex(
      id = "ex_bodyweight_squats",
      nameEn = "Bodyweight Squats",
      nameAr = "سكوات بوزن الجسم",
      primary = MuscleCategory.QUADRICEPS,
      secondary = "GLUTES,HAMSTRINGS,CORE",
      equipment = "NONE",
      difficulty = DifficultyLevel.BEGINNER,
      pattern = MovementPattern.SQUAT,
      type = ExerciseType.REPS,
      instEn = "Stand shoulder-width apart. Sit hips back and down with knees tracking over toes, keep chest tall and heels flat, and drive back up.",
      instAr = "قف بعرض الكتفين. انزل بالحوض للخلف والأسفل مع تتبع الركبتين لاتجاه الأصابع وثبات الكعبين على الأرض، ثم ادفع للوقوف.",
      mistakesEn = "Knees caving inward, heels lifting, rounding lower back.",
      mistakesAr = "انحراف الركبتين للداخل، ارتفاع الكعبين، تقوس أسفل الظهر.",
      safetyEn = "Adjust stance width to match hip anatomy cleanly.",
      safetyAr = "اضبط اتساع الوقفة بما يناسب حركة مفصل الورك.",
      alt = "ex_split_squats",
      easier = "",
      harder = "ex_split_squats,ex_cossack_squats"
    ),
    ex(
      id = "ex_reverse_lunges",
      nameEn = "Reverse Lunges",
      nameAr = "لانجز خلفي (طعن خلفي)",
      primary = MuscleCategory.QUADRICEPS,
      secondary = "GLUTES,HAMSTRINGS",
      equipment = "NONE",
      difficulty = DifficultyLevel.BEGINNER,
      pattern = MovementPattern.SQUAT,
      type = ExerciseType.REPS,
      instEn = "Step one foot backward cleanly, lower the back knee toward the floor while keeping the front shin stable, and drive through the front heel to stand.",
      instAr = "ارجع بقدم واحدة للخلف، أنزل الركبة الخلفية نحو الأرض مع ثبات الساق الأمامية، ثم ادفع بكعب القدم الأمامية للوقوف.",
      mistakesEn = "Front knee collapsing inward, slamming back knee onto the floor.",
      mistakesAr = "انحراف الركبة الأمامية للداخل، ارتطام الركبة الخلفية بالأرض.",
      safetyEn = "Use a mat or controlled tempo to protect the rear knee.",
      safetyAr = "استخدم بساطاً أو وتيرة بطيئة لحماية الركبة الخلفية.",
      alt = "ex_split_squats",
      easier = "ex_bodyweight_squats",
      harder = "ex_split_squats"
    ),
    ex(
      id = "ex_split_squats",
      nameEn = "Split Squats",
      nameAr = "سكوات متباعد (سبليت سكوات)",
      primary = MuscleCategory.QUADRICEPS,
      secondary = "GLUTES,HAMSTRINGS",
      equipment = "NONE",
      difficulty = DifficultyLevel.INTERMEDIATE,
      pattern = MovementPattern.SQUAT,
      type = ExerciseType.REPS,
      instEn = "Start in a staggered stance. Lower straight down until the back knee hovers above the floor, keeping torso upright, then drive straight back up.",
      instAr = "ابدأ بوقفة متباعدة للأمام والخلف. انزل عمودياً حتى تقترب الركبة الخلفية من الأرض مع إبقاء الجذع منتصباً ثم اصعد.",
      mistakesEn = "Tightrope stance causing poor balance, leaning forward excessively.",
      mistakesAr = "وضع القدمين على خط واحد مما يضعف التوازن، الميل المفرط للأمام.",
      safetyEn = "Keep feet hip-width apart laterally for stable balance.",
      safetyAr = "حافظ على تباعد عرضي للقدمين لتأمين التوازن.",
      alt = "ex_reverse_lunges",
      easier = "ex_bodyweight_squats",
      harder = "ex_cossack_squats"
    ),
    ex(
      id = "ex_cossack_squats",
      nameEn = "Cossack Squats",
      nameAr = "سكوات كوزاك (جانبي عميق)",
      primary = MuscleCategory.QUADRICEPS,
      secondary = "GLUTES,HAMSTRINGS,MOBILITY",
      equipment = "NONE",
      difficulty = DifficultyLevel.INTERMEDIATE,
      pattern = MovementPattern.SQUAT,
      type = ExerciseType.REPS,
      instEn = "Take a wide stance. Shift hips toward one leg, bending deeply while the opposite leg stays straight with toes pointing upward. Alternate smoothly.",
      instAr = "قف بوقفة واسعة جداً. انقل الحوض باتجاه ساق واحدة مع ثنيها بعمق وإبقاء الساق الأخرى ممدودة وأصابعها للأعلى، ثم بدّل الجانب.",
      mistakesEn = "Lifting the working heel, collapsing the knee inward.",
      mistakesAr = "رفع كعب القدم العاملة، سقوط الركبة للداخل.",
      safetyEn = "Work within your current hip mobility; hold a support if needed.",
      safetyAr = "تدرّب ضمن حدود مرونة الورك الحالية ويمكنك الاستناد بدعامة عند الحاجة.",
      alt = "ex_split_squats",
      easier = "ex_bodyweight_squats",
      harder = ""
    ),
    ex(
      id = "ex_single_leg_rdl",
      nameEn = "Single-leg Romanian Deadlift",
      nameAr = "رفعة رومانية بساق واحدة",
      primary = MuscleCategory.HAMSTRINGS,
      secondary = "GLUTES,CORE",
      equipment = "NONE",
      difficulty = DifficultyLevel.INTERMEDIATE,
      pattern = MovementPattern.HINGE,
      type = ExerciseType.REPS,
      instEn = "Stand on one leg with a soft knee bend. Hinge at the hips, extending the free leg behind you while keeping hips square, then squeeze glutes to return.",
      instAr = "قف على ساق واحدة مع ثني خفيف بالركبة. انحنِ من الورك مع مد الساق الحرة للخلف وإبقاء الحوض متوازياً، ثم ارجع بعصر الأرداف.",
      mistakesEn = "Opening the hip sideways, rounding the upper/lower back.",
      mistakesAr = "فتح الحوض للجانب، تقوس الظهر.",
      safetyEn = "Lightly touch a wall for balance if ankle wobble distracts from hip hinge.",
      safetyAr = "يمكن لمس الجدار بخفة للتوازن إذا لزم الأمر.",
      alt = "ex_hamstring_walkouts",
      easier = "ex_glute_bridge",
      harder = ""
    ),
    ex(
      id = "ex_glute_bridge",
      nameEn = "Glute Bridge",
      nameAr = "جسر الأرداف",
      primary = MuscleCategory.GLUTES,
      secondary = "HAMSTRINGS,CORE",
      equipment = "NONE",
      difficulty = DifficultyLevel.BEGINNER,
      pattern = MovementPattern.HINGE,
      type = ExerciseType.REPS,
      instEn = "Lie on your back with knees bent and feet flat. Drive through heels to lift hips until torso and thighs align, squeezing glutes at the top.",
      instAr = "استلقِ على الظهر مع ثني الركبتين وثبات القدمين. ادفع بالكعبين لرفع الحوض حتى يستقيم الجذع مع الفخذين مع عصر الأرداف في الأعلى.",
      mistakesEn = "Hyperextending the lower back instead of extending hips.",
      mistakesAr = "تقويس أسفل الظهر بدلاً من تفعيل الأرداف.",
      safetyEn = "Keep ribs tucked slightly down to avoid lumbar strain.",
      safetyAr = "حافظ على ثبات الأضلاع لتجنب إجهاد أسفل الظهر.",
      alt = "ex_single_leg_glute_bridge",
      easier = "",
      harder = "ex_single_leg_glute_bridge"
    ),
    ex(
      id = "ex_single_leg_glute_bridge",
      nameEn = "Single-leg Glute Bridge",
      nameAr = "جسر الأرداف بساق واحدة",
      primary = MuscleCategory.GLUTES,
      secondary = "HAMSTRINGS,CORE",
      equipment = "NONE",
      difficulty = DifficultyLevel.INTERMEDIATE,
      pattern = MovementPattern.HINGE,
      type = ExerciseType.REPS,
      instEn = "Lie supine with one foot planted and the opposite leg raised or tucked. Drive through the planted heel to extend hips cleanly without twisting.",
      instAr = "استلقِ على الظهر مع تثبيت قدم واحدة ورفع الأخرى. ادفع بكعب القدم المثبتة لرفع الحوض باستقامة دون ميلان جانبي.",
      mistakesEn = "Dropping one side of the pelvis, pushing off toes.",
      mistakesAr = "هبوط أحد جانبي الحوض، الدفع بأطراف الأصابع.",
      safetyEn = "Stop if hamstrings cramp; reset foot closer to glutes.",
      safetyAr = "قرّب القدم قليلاً إذا شعرت بشد زائد في العضلة الخلفية.",
      alt = "ex_glute_bridge",
      easier = "ex_glute_bridge",
      harder = "ex_hamstring_walkouts"
    ),
    ex(
      id = "ex_hamstring_walkouts",
      nameEn = "Hamstring Walkouts",
      nameAr = "مشي الكعبين للعضلة الخلفية",
      primary = MuscleCategory.HAMSTRINGS,
      secondary = "GLUTES,CORE",
      equipment = "NONE",
      difficulty = DifficultyLevel.INTERMEDIATE,
      pattern = MovementPattern.HINGE,
      type = ExerciseType.REPS,
      instEn = "Start in a glute bridge. Take small controlled steps outward with your heels while keeping hips elevated, then walk back in.",
      instAr = "ابدأ بوضعية جسر الأرداف. تحرك بخطوات صغيرة بالكعبين للأمام مع إبقاء الحوض مرفوعاً، ثم ارجع بخطوات للخلف بتحكم.",
      mistakesEn = "Letting hips drop to the floor, taking steps too large too soon.",
      mistakesAr = "سقوط الحوض نحو الأرض، أخذ خطوات واسعة جداً بسرعة.",
      safetyEn = "Keep core braced and pause if cramping begins.",
      safetyAr = "حافظ على شد البطن وتوقف إذا بدأ تشنج العضلة الخلفية.",
      alt = "ex_single_leg_rdl",
      easier = "ex_glute_bridge",
      harder = ""
    ),
    ex(
      id = "ex_calf_raises",
      nameEn = "Calf Raises",
      nameAr = "رفع عضلة السمانة",
      primary = MuscleCategory.CALVES,
      secondary = "",
      equipment = "NONE",
      difficulty = DifficultyLevel.BEGINNER,
      pattern = MovementPattern.ISOLATION,
      type = ExerciseType.REPS,
      instEn = "Stand tall on flat ground or a step edge. Rise onto the balls of your feet, pause 1 second at full height, and lower slowly.",
      instAr = "قف باستقامة على الأرض أو حافة درجة. ارتفع على مشط القدم، اثبت ثانية في الأعلى، ثم انزل ببطء.",
      mistakesEn = "Bouncing rapidly using Achilles momentum.",
      mistakesAr = "الارتداد السريع دون توقف في الأعلى أو الأسفل.",
      safetyEn = "Hold a wall lightly if performing on an elevated step.",
      safetyAr = "استند بخفة إلى الجدار عند التمرين على حافة مرتفعة.",
      alt = "ex_tibialis_raises",
      easier = "",
      harder = ""
    ),
    ex(
      id = "ex_tibialis_raises",
      nameEn = "Tibialis Raises",
      nameAr = "رفع الظنبوب (أمام الساق)",
      primary = MuscleCategory.CALVES,
      secondary = "QUADRICEPS",
      equipment = "NONE",
      difficulty = DifficultyLevel.BEGINNER,
      pattern = MovementPattern.ISOLATION,
      type = ExerciseType.REPS,
      instEn = "Lean your back against a wall with feet stepped forward. Keep legs straight and pull toes as high toward your shins as possible, then lower.",
      instAr = "أسند ظهرك إلى الجدار مع تقديم القدمين للأمام. أبقِ الساقين مستقيمتين وارفع أصابع القدمين للأعلى قدر الإمكان ثم أنزلها بتحكم.",
      mistakesEn = "Bending knees, standing too close to the wall for meaningful range.",
      mistakesAr = "ثني الركبتين، الوقوف قريباً جداً من الجدار.",
      safetyEn = "Adjust foot distance from the wall to match ankle comfort.",
      safetyAr = "عدّل مسافة القدمين عن الجدار بما يناسب راحة الكاحل.",
      alt = "ex_calf_raises",
      easier = "",
      harder = ""
    ),
    ex(
      id = "ex_hollow_body_hold",
      nameEn = "Hollow Body Hold",
      nameAr = "ثبات الجسم المجوف (هولو هولد)",
      primary = MuscleCategory.CORE,
      secondary = "SHOULDERS",
      equipment = "NONE",
      difficulty = DifficultyLevel.INTERMEDIATE,
      pattern = MovementPattern.CORE_STABILITY,
      type = ExerciseType.DURATION,
      instEn = "Lie supine, press lower back firmly into the floor, lift shoulder blades and legs slightly off the ground, and hold tension smoothly.",
      instAr = "استلقِ على الظهر وألصق أسفل الظهر بالأرض تماماً، ارفع لوحي الكتف والساقين قليلاً عن الأرض واثبت مع تنفس منتظم.",
      mistakesEn = "Allowing lower back to arch off the floor.",
      mistakesAr = "تقوس أسفل الظهر وابتعاده عن الأرض.",
      safetyEn = "Tuck one or both knees closer if lower back lifts off the mat.",
      safetyAr = "اثنِ إحدى الركبتين أو كلتيهما إذا ارتفع أسفل الظهر عن الأرض.",
      alt = "ex_plank_hold",
      easier = "ex_plank_hold",
      harder = "ex_l_sit_hold"
    ),
    ex(
      id = "ex_plank_hold",
      nameEn = "Forearm Plank",
      nameAr = "بلانك على الساعدين",
      primary = MuscleCategory.CORE,
      secondary = "SHOULDERS,GLUTES",
      equipment = "NONE",
      difficulty = DifficultyLevel.BEGINNER,
      pattern = MovementPattern.CORE_STABILITY,
      type = ExerciseType.DURATION,
      instEn = "Stack elbows under shoulders, brace abs and glutes, and maintain a straight neutral line from head to heels.",
      instAr = "ضع المرفقين أسفل الكتفين، شد البطن والأرداف، وحافظ على خط مستقيم من الرأس حتى الكعبين.",
      mistakesEn = "Hips sagging or piking high.",
      mistakesAr = "هبوط الحوض أو رفعه أكثر من اللازم.",
      safetyEn = "End the hold if lower back discomfort appears.",
      safetyAr = "أنهِ الثبات إذا شعرت بضغط في أسفل الظهر.",
      alt = "ex_hollow_body_hold",
      easier = "",
      harder = "ex_hollow_body_hold"
    ),
    ex(
      id = "ex_l_sit_hold",
      nameEn = "L-sit (Tuck / Full)",
      nameAr = "ثبات L-sit",
      primary = MuscleCategory.CALISTHENICS_SKILLS,
      secondary = "CORE,TRICEPS,QUADRICEPS",
      equipment = "PARALLEL_BARS,NONE",
      difficulty = DifficultyLevel.ADVANCED,
      pattern = MovementPattern.STATIC_HOLD,
      type = ExerciseType.DURATION,
      instEn = "Press hands firmly into floor or parallettes, depress shoulders strongly, and lift hips and legs forward while keeping elbows locked.",
      instAr = "ادفع اليدين بقوة على الأرض أو المتوازي القصير، اخفض الكتفين للأسفل، وارفع الحوض والساقين للأمام مع فرد المرفقين.",
      mistakesEn = "Shrugging shoulders, bending elbows, leaning back too far.",
      mistakesAr = "ارتفاع الكتفين، ثني المرفقين، الميل المفرط للخلف.",
      safetyEn = "Start with tucked knees or single-leg extensions to build compression safely.",
      safetyAr = "ابدأ بثني الركبتين أو مد ساق واحدة لتطوير القوة بأمان.",
      alt = "ex_hollow_body_hold",
      easier = "ex_hollow_body_hold",
      harder = ""
    ),
    ex(
      id = "ex_wall_handstand_hold",
      nameEn = "Wall Handstand Hold",
      nameAr = "ثبات الوقوف على اليدين عند الجدار",
      primary = MuscleCategory.CALISTHENICS_SKILLS,
      secondary = "SHOULDERS,TRICEPS,CORE",
      equipment = "NONE",
      difficulty = DifficultyLevel.INTERMEDIATE,
      pattern = MovementPattern.STATIC_HOLD,
      type = ExerciseType.DURATION,
      instEn = "Walk feet up the wall (chest-to-wall or back-to-wall), stack wrists, shoulders, and hips vertically, push tall through shoulders, and grip floor with fingertips.",
      instAr = "اصعد بالقدمين على الجدار، حاذِ المعصمين والكتفين والحوض عمودياً، ادفع الأرض بقوة عبر الكتفين وتماسك بأطراف الأصابع.",
      mistakesEn = "Rib flaring / banana back, collapsing shoulders, holding breath.",
      mistakesAr = "تقوس الظهر بشكل الموزة، هبوط الكتفين، حبس النفس.",
      safetyEn = "Practice controlled cartwheel bailouts before kicking up freely.",
      safetyAr = "تدرّب على الخروج الآمن جانباً قبل محاولة الصعود الحر.",
      alt = "ex_pike_push_ups",
      easier = "ex_pike_push_ups",
      harder = ""
    ),
    ex(
      id = "ex_dead_hang",
      nameEn = "Dead Hang",
      nameAr = "تعلق حر بالبار",
      primary = MuscleCategory.FOREARMS,
      secondary = "BACK,SHOULDERS,MOBILITY",
      equipment = "PULL_UP_BAR",
      difficulty = DifficultyLevel.BEGINNER,
      pattern = MovementPattern.STATIC_HOLD,
      type = ExerciseType.DURATION,
      instEn = "Grip the pull-up bar with straight arms and breathe calmly to build grip endurance and decompress the upper body.",
      instAr = "أمسك البار بذراعين مستقيمتين وتنفس بهدوء لبناء قوة القبضة وإطالة الجزء العلوي.",
      mistakesEn = "Tensing neck, swinging legs.",
      mistakesAr = "شد الرقبة، تأرجح الساقين.",
      safetyEn = "Step down smoothly rather than dropping onto stiff knees.",
      safetyAr = "انزل بهدوء بدلاً من القفز على ركبتين متصلبتين.",
      alt = "ex_scapular_pulls",
      easier = "",
      harder = "ex_scapular_pulls"
    ),
    ex(
      id = "ex_wrist_prep_mobility",
      nameEn = "Wrist & Shoulder Mobility Flow",
      nameAr = "إحماء ومرونة المعصم والكتف",
      primary = MuscleCategory.MOBILITY,
      secondary = "FOREARMS,SHOULDERS",
      equipment = "NONE",
      difficulty = DifficultyLevel.BEGINNER,
      pattern = MovementPattern.MOBILITY_FLOW,
      type = ExerciseType.DURATION,
      instEn = "Perform gentle wrist rocks, finger pulses, and arm circles with controlled breathing to prepare joints before upper-body work.",
      instAr = "قم بحركات لطيفة للمعصم والأصابع ودوائر للكتف مع تنفس هادئ لتهيئة المفاصل قبل التمرين.",
      mistakesEn = "Forcing painful end-range wrist stretches.",
      mistakesAr = "الضغط القسري على مدى حركة مؤلم في المعصم.",
      safetyEn = "Mobility should feel warm and smooth, never sharp.",
      safetyAr = "يجب أن يكون الإحماء دافئاً وسلساً دون أي ألم حاد.",
      alt = "ex_hip_90_90_mobility",
      easier = "",
      harder = ""
    ),
    ex(
      id = "ex_hip_90_90_mobility",
      nameEn = "90/90 Hip & Ankle Mobility",
      nameAr = "مرونة الورك والكاحل ٩٠/٩٠",
      primary = MuscleCategory.MOBILITY,
      secondary = "GLUTES,CALVES",
      equipment = "NONE",
      difficulty = DifficultyLevel.BEGINNER,
      pattern = MovementPattern.MOBILITY_FLOW,
      type = ExerciseType.DURATION,
      instEn = "Sit tall and rotate knees smoothly between 90/90 positions, followed by gentle ankle knee-over-toe rocks.",
      instAr = "اجلس باستقامة وحوّل الركبتين بسلاسة بين وضعية ٩٠/٩٠، ثم نفّذ إطالة لطيفة لحركة الكاحل للأمام.",
      mistakesEn = "Rounding spine to force hip rotation.",
      mistakesAr = "تقويس العمود الفقري لإجبار الورك على الدوران.",
      safetyEn = "Keep movements comfortable and controlled.",
      safetyAr = "حافظ على حركة مريحة ومضبوطة.",
      alt = "ex_wrist_prep_mobility",
      easier = "",
      harder = ""
    )
  )

  fun defaultVariations(): List<ExerciseVariationEntity> = listOf(
    ExerciseVariationEntity("var_pullup_band", "ex_pull_ups", "Band-Assisted Pull-ups", "عقلة بحبل المقاومة", VariationType.ASSISTED.name, -1, "Loop band around bar to assist bottom pull.", "استخدم حبل مقاومة لتخفيف الحمل في البداية."),
    ExerciseVariationEntity("var_pullup_chest", "ex_pull_ups", "Chest-to-Bar Pull-ups", "عقلة حتى ملامسة الصدر", VariationType.HARDER.name, 1, "Pull higher until sternum touches bar.", "اسحب أعلى حتى يلامس الصدر البار."),
    ExerciseVariationEntity("var_pushup_knee", "ex_push_ups", "Incline / Elevated Push-ups", "ضغط على سطح مرتفع", VariationType.EASIER.name, -1, "Raise hands to reduce bodyweight percentage.", "ارفع اليدين لتقليل نسبة الوزن المحمولة."),
    ExerciseVariationEntity("var_pushup_decline", "ex_push_ups", "Decline Push-ups", "ضغط بأقدام مرتفعة", VariationType.HARDER.name, 1, "Elevate feet to shift load toward upper chest and shoulders.", "ارفع القدمين لزيادة الحمل على الكتف وأعلى الصدر."),
    ExerciseVariationEntity("var_lsit_tuck", "ex_l_sit_hold", "Tucked L-sit", "ثبات L-sit بركبتين مثنيتين", VariationType.EASIER.name, -1, "Keep knees tucked toward chest with straight arms.", "ثني الركبتين نحو الصدر مع استقامة الذراعين.")
  )

  fun defaultSkills(): Pair<List<SkillProgressionEntity>, List<SkillStageEntity>> {
    val skills = listOf(
      SkillProgressionEntity("skill_pullup", "Pull-up", "العقلة", "ex_pull_ups", 1, "Perform 8 clean strict pull-ups", "أداء ٨ تكرارات عقلة صارمة", "Focus on full dead-hang start and chest-to-bar finish."),
      SkillProgressionEntity("skill_chinup", "Chin-up", "العقلة بقبضة معكوسة", "ex_chin_ups", 1, "Perform 10 strict chin-ups", "أداء ١٠ تكرارات عقلة معكوسة", "Control 3-second lowering phase."),
      SkillProgressionEntity("skill_dips", "Dips", "الغطس المتوازي", "ex_dips", 0, "Perform 10 full-depth dips", "أداء ١٠ تكرارات غطس بعمق كامل", "Maintain depressed shoulders throughout."),
      SkillProgressionEntity("skill_lsit", "L-sit", "مهارة L-sit", "ex_l_sit_hold", 0, "Hold clean 15s full L-sit", "ثبات ١٥ ثانية L-sit كامل", "Build scapular depression and hip flexor compression."),
      SkillProgressionEntity("skill_handstand", "Handstand", "الوقوف على اليدين", "ex_wall_handstand_hold", 0, "Freestanding 20s straight line hold", "ثبات حر ٢٠ ثانية بخط مستقيم", "Prioritize shoulder alignment and fingertip balance."),
      SkillProgressionEntity("skill_pike_pushup", "Pike Push-up", "ضغط البايك", "ex_pike_push_ups", 1, "Perform 8 deep elevated pike push-ups", "أداء ٨ تكرارات بايك عميق", "Foundation for handstand push-up strength.")
    )

    val stages = listOf(
      // Pull-up
      SkillStageEntity("st_pu_1", "skill_pullup", 0, "Dead Hang & Scapular Pulls", "التعلق الحر وسحب اللوح", "Comfortably hang 30s without shoulder pain", "تعلق ٣٠ ثانية براحة دون ألم بالكتف", isCompleted = true),
      SkillStageEntity("st_pu_2", "skill_pullup", 1, "Australian Rows & Negatives", "الرو الأسترالي والنزول البطيء", "Control 5s eccentric negatives", "التحكم في النزول لمدة ٥ ثوانٍ"),
      SkillStageEntity("st_pu_3", "skill_pullup", 2, "Strict Pull-ups", "عقلة صارمة كاملة", "Full lockout bottom to chin over bar", "مد كامل بالأسفل وصعود كامل بالأعلى"),
      SkillStageEntity("st_pu_4", "skill_pullup", 3, "Chest-to-Bar / Archer Pull-ups", "سحب للصدر / آرتشر", "Solid base of 8+ strict pull-ups", "إتقان ٨+ تكرارات عقلة صارمة"),

      // Chin-up
      SkillStageEntity("st_cu_1", "skill_chinup", 0, "Supinated Hang & Rows", "التعلق المعكوس والسحب الأفقي", "Grip comfort in supinated wrist position", "راحة في قبضة المعصم المعكوسة", isCompleted = true),
      SkillStageEntity("st_cu_2", "skill_chinup", 1, "Eccentric Chin-ups", "نزول بطيء بقبضة معكوسة", "3–5s smooth descent", "نزول سلس لمدة ٣–٥ ثوانٍ"),
      SkillStageEntity("st_cu_3", "skill_chinup", 2, "Strict Chin-ups", "عقلة معكوسة صارمة", "No kipping or elbow pain", "دون تأرجح أو ألم بالمرفق"),

      // Dips
      SkillStageEntity("st_dp_1", "skill_dips", 0, "Parallel Support Hold", "ثبات الدعم على المتوازي", "Keep arms locked and shoulders depressed 30s", "ذراعان ممدودتان وكتفان منخفضان ٣٠ ثانية"),
      SkillStageEntity("st_dp_2", "skill_dips", 1, "Assisted Dips", "غطس بمساعدة الحبل", "Control bottom depth cleanly", "التحكم في العمق بالأسفل"),
      SkillStageEntity("st_dp_3", "skill_dips", 2, "Strict Parallel Dips", "غطس كامل بوزن الجسم", "90° elbow bend with steady torso", "زاوية ٩٠ درجة وثبات الجذع"),

      // L-sit
      SkillStageEntity("st_ls_1", "skill_lsit", 0, "Seated Compression & Support", "تمارين ضغط البطن والدعم", "Keep arms locked while pressing down", "الحفاظ على استقامة المرفقين أثناء الدفع"),
      SkillStageEntity("st_ls_2", "skill_lsit", 1, "Tucked L-sit", "L-sit بركبتين مثنيتين", "Hips pushed forward cleanly", "دفع الحوض للأمام بثبات"),
      SkillStageEntity("st_ls_3", "skill_lsit", 2, "One-Leg Extended L-sit", "L-sit بساق واحدة ممدودة", "Hold 10s+ tucked L-sit first", "إتقان الثبات المثني ١٠+ ثوانٍ أولاً"),
      SkillStageEntity("st_ls_4", "skill_lsit", 3, "Full L-sit", "L-sit كامل", "Straight legs and pointed toes", "ساقان مستقيمتان"),

      // Handstand
      SkillStageEntity("st_hs_1", "skill_handstand", 0, "Pike Hold & Wrist Prep", "ثبات البايك وإحماء المعصم", "Pain-free wrist extension load", "تحمل المعصم دون ألم"),
      SkillStageEntity("st_hs_2", "skill_handstand", 1, "Chest-to-Wall Handstand", "الوقوف أمام الجدار (الوجه للجدار)", "Hold 30s with hollow ribs", "ثبات ٣٠ ثانية مع شد الجذع"),
      SkillStageEntity("st_hs_3", "skill_handstand", 2, "Wall Toe-Pulls Balance", "توازن خفيف بعيداً عن الجدار", "Master safe bailout first", "إتقان الخروج الآمن أولاً"),
      SkillStageEntity("st_hs_4", "skill_handstand", 3, "Freestanding Handstand", "وقوف حر على اليدين", "Consistent fingertip micro-adjustments", "تعديل التوازن بأطراف الأصابع"),

      // Pike Push-up
      SkillStageEntity("st_pk_1", "skill_pike_pushup", 0, "Incline & Floor Push-ups", "ضغط مائل وأرضي", "12+ clean standard push-ups", "١٢+ تكرار ضغط قياسي سليم"),
      SkillStageEntity("st_pk_2", "skill_pike_pushup", 1, "Standard Pike Push-ups", "ضغط بايك قياسي", "Forward head triangle path", "مسار الرأس للأمام بشكل مثلث"),
      SkillStageEntity("st_pk_3", "skill_pike_pushup", 2, "Feet-Elevated Pike Push-ups", "ضغط بايك بأقدام مرتفعة", "Vertical torso alignment", "استقامة عمودية للجذع")
    )

    return skills to stages
  }

  data class DefaultProgramSeed(
    val program: TrainingProgramEntity,
    val workouts: List<WorkoutTemplateEntity>,
    val workoutExercises: List<WorkoutTemplateExerciseEntity>,
    val scheduleSlots: List<WeeklyScheduleSlotEntity>,
    val initialVersion: ProgramVersionEntity
  )

  fun defaultProgramSeed(todayEpochDay: Long = DateUtil.todayEpochDay()): DefaultProgramSeed {
    val programId = "prog_foundations_1"
    val program = TrainingProgramEntity(
      id = programId,
      name = "Foundations Upper/Lower / برنامج الأساسيات",
      description = "Editable 4-day calisthenics split with optional mid-week replacement and rest days.",
      startDateEpochDay = todayEpochDay,
      endDateEpochDay = null,
      isActive = true,
      notes = "All sets, reps, exercises, and weekdays are fully customizable.",
      currentVersionNumber = 1,
      trainingFocus = "Strength & Skill Foundations"
    )

    val upperAId = "wt_upper_a"
    val upperBId = "wt_upper_b"
    val lowerAId = "wt_lower_a"
    val lowerBId = "wt_lower_b"

    val workouts = listOf(
      WorkoutTemplateEntity(upperAId, programId, "Upper A", "Pull emphasis & scapular strength", 0, "Editable template", 45),
      WorkoutTemplateEntity(lowerAId, programId, "Lower A", "Squat, hinge & calf foundations", 1, "Editable template", 40),
      WorkoutTemplateEntity(upperBId, programId, "Upper B", "Push emphasis & dips", 2, "Editable template", 45),
      WorkoutTemplateEntity(lowerBId, programId, "Lower B", "Unilateral leg strength & tibialis", 3, "Editable template", 45)
    )

    val items = listOf(
      // Upper A: Warm-up + Pull-ups, Australian Rows, Chin-ups, Y-T-W Raises
      wte("wte_ua_w1", upperAId, "ex_wrist_prep_mobility", "Wrist & Shoulder Mobility Flow", WorkoutSectionType.WARMUP, 0, 1, 1, 1, 180, 30),
      wte("wte_ua_1", upperAId, "ex_pull_ups", "Pull-ups", WorkoutSectionType.MAIN, 1, 3, 5, 8, null, 120),
      wte("wte_ua_2", upperAId, "ex_australian_rows", "Australian Rows", WorkoutSectionType.MAIN, 2, 3, 8, 12, null, 90),
      wte("wte_ua_3", upperAId, "ex_chin_ups", "Chin-ups", WorkoutSectionType.MAIN, 3, 3, 5, 8, null, 120),
      wte("wte_ua_4", upperAId, "ex_ytw_raises", "Y-T-W Raises", WorkoutSectionType.MAIN, 4, 2, 10, 15, null, 60),
      wte("wte_ua_c1", upperAId, "ex_dead_hang", "Dead Hang", WorkoutSectionType.COOLDOWN, 5, 2, 1, 1, 30, 45),

      // Upper B: Warm-up + Push-ups, Pike Push-ups, Close-grip Push-ups, Assisted Dips
      wte("wte_ub_w1", upperBId, "ex_wrist_prep_mobility", "Wrist & Shoulder Mobility Flow", WorkoutSectionType.WARMUP, 0, 1, 1, 1, 180, 30),
      wte("wte_ub_1", upperBId, "ex_push_ups", "Push-ups", WorkoutSectionType.MAIN, 1, 3, 8, 15, null, 90),
      wte("wte_ub_2", upperBId, "ex_pike_push_ups", "Pike Push-ups", WorkoutSectionType.MAIN, 2, 3, 6, 10, null, 90),
      wte("wte_ub_3", upperBId, "ex_close_grip_push_ups", "Close-grip Push-ups", WorkoutSectionType.MAIN, 3, 3, 8, 12, null, 90),
      wte("wte_ub_4", upperBId, "ex_assisted_dips", "Assisted Dips", WorkoutSectionType.MAIN, 4, 3, 6, 10, null, 90, isAssisted = true),
      wte("wte_ub_c1", upperBId, "ex_plank_hold", "Forearm Plank", WorkoutSectionType.COOLDOWN, 5, 2, 1, 1, 40, 45),

      // Lower A: Bodyweight Squats, Reverse Lunges, Single-leg Romanian Deadlift, Glute Bridge, Calf Raises
      wte("wte_la_w1", lowerAId, "ex_hip_90_90_mobility", "90/90 Hip & Ankle Mobility", WorkoutSectionType.WARMUP, 0, 1, 1, 1, 180, 30),
      wte("wte_la_1", lowerAId, "ex_bodyweight_squats", "Bodyweight Squats", WorkoutSectionType.MAIN, 1, 3, 12, 20, null, 90),
      wte("wte_la_2", lowerAId, "ex_reverse_lunges", "Reverse Lunges", WorkoutSectionType.MAIN, 2, 3, 8, 12, null, 90),
      wte("wte_la_3", lowerAId, "ex_single_leg_rdl", "Single-leg Romanian Deadlift", WorkoutSectionType.MAIN, 3, 3, 8, 12, null, 75),
      wte("wte_la_4", lowerAId, "ex_glute_bridge", "Glute Bridge", WorkoutSectionType.MAIN, 4, 3, 12, 18, null, 60),
      wte("wte_la_5", lowerAId, "ex_calf_raises", "Calf Raises", WorkoutSectionType.MAIN, 5, 3, 15, 20, null, 60),

      // Lower B: Split Squats, Cossack Squats, Hamstring Walkouts, Single-leg Glute Bridge, Tibialis Raises
      wte("wte_lb_w1", lowerBId, "ex_hip_90_90_mobility", "90/90 Hip & Ankle Mobility", WorkoutSectionType.WARMUP, 0, 1, 1, 1, 180, 30),
      wte("wte_lb_1", lowerBId, "ex_split_squats", "Split Squats", WorkoutSectionType.MAIN, 1, 3, 8, 12, null, 90),
      wte("wte_lb_2", lowerBId, "ex_cossack_squats", "Cossack Squats", WorkoutSectionType.MAIN, 2, 3, 6, 10, null, 90),
      wte("wte_lb_3", lowerBId, "ex_hamstring_walkouts", "Hamstring Walkouts", WorkoutSectionType.MAIN, 3, 3, 6, 10, null, 75),
      wte("wte_lb_4", lowerBId, "ex_single_leg_glute_bridge", "Single-leg Glute Bridge", WorkoutSectionType.MAIN, 4, 3, 10, 15, null, 60),
      wte("wte_lb_5", lowerBId, "ex_tibialis_raises", "Tibialis Raises", WorkoutSectionType.MAIN, 5, 3, 15, 20, null, 60)
    )

    // Initial schedule:
    // Sunday: Upper A, Monday: Rest, Tuesday: Lower A, Wednesday: Optional replacement day,
    // Thursday: Upper B, Friday: Lower B, Saturday: Rest
    val slots = listOf(
      WeeklyScheduleSlotEntity("slot_sun", programId, AppDayOfWeek.SUNDAY.isoValue, ScheduleSlotType.WORKOUT.name, upperAId, ""),
      WeeklyScheduleSlotEntity("slot_mon", programId, AppDayOfWeek.MONDAY.isoValue, ScheduleSlotType.REST.name, null, "Recovery & walking"),
      WeeklyScheduleSlotEntity("slot_tue", programId, AppDayOfWeek.TUESDAY.isoValue, ScheduleSlotType.WORKOUT.name, lowerAId, ""),
      WeeklyScheduleSlotEntity("slot_wed", programId, AppDayOfWeek.WEDNESDAY.isoValue, ScheduleSlotType.OPTIONAL_REPLACEMENT.name, null, "Optional make-up or mobility day"),
      WeeklyScheduleSlotEntity("slot_thu", programId, AppDayOfWeek.THURSDAY.isoValue, ScheduleSlotType.WORKOUT.name, upperBId, ""),
      WeeklyScheduleSlotEntity("slot_fri", programId, AppDayOfWeek.FRIDAY.isoValue, ScheduleSlotType.WORKOUT.name, lowerBId, ""),
      WeeklyScheduleSlotEntity("slot_sat", programId, AppDayOfWeek.SATURDAY.isoValue, ScheduleSlotType.REST.name, null, "Rest day")
    )

    val snapshotJson = snapshotAdapter.toJson(
      ProgramSnapshotPayload(program, workouts, items, slots)
    )
    val initialVersion = ProgramVersionEntity(
      id = "pv_${programId}_v1",
      programId = programId,
      versionNumber = 1,
      snapshotJson = snapshotJson,
      changeSummary = "Initial Foundations Split created"
    )

    return DefaultProgramSeed(program, workouts, items, slots, initialVersion)
  }

  private fun ex(
    id: String,
    nameEn: String,
    nameAr: String,
    primary: MuscleCategory,
    secondary: String,
    equipment: String,
    difficulty: DifficultyLevel,
    pattern: MovementPattern,
    type: ExerciseType,
    instEn: String,
    instAr: String,
    mistakesEn: String,
    mistakesAr: String,
    safetyEn: String,
    safetyAr: String,
    alt: String = "",
    easier: String = "",
    harder: String = ""
  ) = ExerciseEntity(
    id = id,
    nameEn = nameEn,
    nameAr = nameAr,
    primaryMuscle = primary.name,
    secondaryMusclesCsv = secondary,
    equipmentCsv = equipment,
    difficulty = difficulty.name,
    movementCategory = pattern.name,
    exerciseType = type.name,
    instructionsEn = instEn,
    instructionsAr = instAr,
    commonMistakesEn = mistakesEn,
    commonMistakesAr = mistakesAr,
    safetyNotesEn = safetyEn,
    safetyNotesAr = safetyAr,
    alternativeIdsCsv = alt,
    easierIdsCsv = easier,
    harderIdsCsv = harder
  )

  private fun wte(
    id: String,
    templateId: String,
    exerciseId: String,
    nameSnapshot: String,
    section: WorkoutSectionType,
    order: Int,
    sets: Int,
    repsMin: Int,
    repsMax: Int,
    durationSec: Int?,
    restSec: Int,
    isAssisted: Boolean = false
  ) = WorkoutTemplateExerciseEntity(
    id = id,
    workoutTemplateId = templateId,
    exerciseId = exerciseId,
    exerciseNameSnapshot = nameSnapshot,
    sectionType = section.name,
    orderIndex = order,
    targetSets = sets,
    targetRepsMin = repsMin,
    targetRepsMax = repsMax,
    targetDurationSec = durationSec,
    restSeconds = restSec,
    isAssisted = isAssisted
  )
}

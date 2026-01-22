package com.hadi.youfit

import kotlin.random.Random

object OfflineWorkoutGenerator {

    data class LocalExercise(
        val name: String,
        val nameEn: String,
        val category: ExerciseCategory,
        val equipment: List<String>,
        val difficulty: Int, // 1: Beginner, 2: Intermediate, 3: Advanced
        val description: String,
        val videoUrl: String,
        val injuryWarnings: List<String>
    )

    enum class ExerciseCategory {
        CHEST, BACK, LEGS, SHOULDERS, ARMS, CORE, CARDIO
    }

    private val exerciseDatabase = listOf(
        // CHEST
        LocalExercise(
            "شنا سوئدی استاندارد", "Standard Push-ups", ExerciseCategory.CHEST, 
            listOf("فقط وزن بدن"), 1, 
            "دست‌ها کمی بیشتر از عرض شانه باز باشند. بدن را صاف نگه دارید.",
            "https://www.aparat.com/v/h858r6x",
            listOf("کمر را گود نکنید")
        ),
        LocalExercise(
            "پرس سینه با دمبل", "Dumbbell Bench Press", ExerciseCategory.CHEST, 
            listOf("دمبل/کتل‌بل"), 2, 
            "روی نیمکت دراز بکشید و دمبل‌ها را به سمت بالا پرس کنید.",
            "https://www.aparat.com/v/k21yza6",
            listOf("آرنج‌ها را بیش از حد پایین نیاورید")
        ),
        LocalExercise(
            "قفسه سینه با دمبل", "Dumbbell Fly", ExerciseCategory.CHEST, 
            listOf("دمبل/کتل‌بل"), 2, 
            "حرکت دورانی برای تمرکز بر عضلات سینه.",
            "https://www.youtube.com/watch?v=eGjt4lk6g34",
            listOf("وزنه سنگین نزنید تا به شانه آسیب نرسد")
        ),

        // BACK
        LocalExercise(
            "بارفیکس", "Pull-ups", ExerciseCategory.BACK, 
            listOf("فقط وزن بدن"), 3, 
            "حرکت پایه برای پهن کردن پشت و تقویت بازوها.",
            "https://www.youtube.com/watch?v=eGo4IYlbE5g",
            listOf("از تکان خوردن بیش از حد خودداری کنید")
        ),
        LocalExercise(
            "زیربغل دمبل تک خم", "One Arm Dumbbell Row", ExerciseCategory.BACK, 
            listOf("دمبل/کتل‌بل"), 2, 
            "خم شوید و دمبل را به سمت شکم بکشید.",
            "https://www.youtube.com/watch?v=dFzVvM_Y5L8",
            listOf("کمر را صاف نگه دارید")
        ),
        LocalExercise(
            "فیله کمر", "Supermans", ExerciseCategory.BACK, 
            listOf("فقط وزن بدن"), 1, 
            "روی شکم دراز بکشید و دست و پا را همزمان بلند کنید.",
            "https://www.youtube.com/watch?v=z6PJMT2y8GQ",
            listOf("حرکت را به آرامی انجام دهید")
        ),

        // LEGS
        LocalExercise(
            "اسکات با وزن بدن", "Bodyweight Squats", ExerciseCategory.LEGS, 
            listOf("فقط وزن بدن"), 1, 
            "بنشینید به طوری که ران‌ها موازی زمین شوند.",
            "https://www.aparat.com/v/h7oCF",
            listOf("زانوها از نوک انگشتان پا جلوتر نروند")
        ),
        LocalExercise(
            "لانژ", "Lunges", ExerciseCategory.LEGS, 
            listOf("فقط وزن بدن"), 1, 
            "یک قدم به جلو بردارید و زانو را خم کنید.",
            "https://www.youtube.com/watch?v=LL7m0H_3eTo",
            listOf("تعادل را با سفت کردن عضلات شکم حفظ کنید")
        ),
        LocalExercise(
            "دمبل استپ آپ", "Dumbbell Step Ups", ExerciseCategory.LEGS, 
            listOf("دمبل/کتل‌بل"), 2, 
            "روی یک سطح مرتفع با یک پا بالا بروید.",
            "https://www.youtube.com/watch?v=680AnH3yXfI",
            listOf("از زانو برای بالا کشیدن استفاده کنید نه پرتاب")
        ),

        // SHOULDERS
        LocalExercise(
            "پرس شانه با دمبل", "Dumbbell Shoulder Press", ExerciseCategory.SHOULDERS, 
            listOf("دمبل/کتل‌بل"), 2, 
            "نشسته یا ایستاده دمبل‌ها را به سمت بالا پرس کنید.",
            "https://www.youtube.com/watch?v=qEwKCR5JCog",
            listOf("کمر را صاف نگه دارید و قوس ندهید")
        ),
        LocalExercise(
            "نشر بغل با دمبل", "Dumbbell Lateral Raise", ExerciseCategory.SHOULDERS, 
            listOf("دمبل/کتل‌بل"), 2, 
            "دست‌ها را از طرفین تا ارتفاع شانه بالا بیاورید.",
            "https://www.youtube.com/watch?v=3VcKaXpzqRo",
            listOf("آرنج‌ها را کمی خم نگه دارید")
        ),

        // ARMS
        LocalExercise(
            "جلوبازو دمبل", "Dumbbell Bicep Curls", ExerciseCategory.ARMS, 
            listOf("دمبل/کتل‌بل"), 1, 
            "دمبل را با چرخش مچ به سمت شانه بیاورید.",
            "https://www.aparat.com/v/cib3p03",
            listOf("آرنج‌ها را به بدن بچسبانید")
        ),
        LocalExercise(
            "پشت بازو دیپ", "Bench Dips", ExerciseCategory.ARMS, 
            listOf("فقط وزن بدن"), 1, 
            "با استفاده از یک صندلی یا نیمکت پایین بروید.",
            "https://www.youtube.com/watch?v=0326dy_-CzM",
            listOf("شانه ها را بیش از حد تحت فشار قرار ندهید")
        ),

        // CORE
        LocalExercise(
            "پلانک", "Plank", ExerciseCategory.CORE, 
            listOf("فقط وزن بدن"), 1, 
            "روی ساعدها بمانید و بدن را کاملاً صاف نگه دارید.",
            "https://www.aparat.com/v/g1Yy3",
            listOf("بسن را بالا ندهید")
        ),
        LocalExercise(
            "کرانچ شکم", "Abdominal Crunches", ExerciseCategory.CORE, 
            listOf("فقط وزن بدن"), 1, 
            "تمرکز بر عضلات بالایی شکم.",
            "https://www.youtube.com/watch?v=Xyd_fa5zoEU",
            listOf("گردن را با دست نکشید")
        ),

        // CARDIO
        LocalExercise(
            "پروانه", "Jumping Jacks", ExerciseCategory.CARDIO, 
            listOf("فقط وزن بدن"), 1, 
            "حرکت هوازی عالی برای گرم کردن.",
            "https://www.youtube.com/watch?v=nGaXj3kkmrU",
            listOf("روی پنجه پا فرود بیایید")
        ),
        LocalExercise(
            "برپی", "Burpees", ExerciseCategory.CARDIO, 
            listOf("فقط وزن بدن"), 3, 
            "ترکیب شنا، اسکات و پرش. بسیار پرفشار.",
            "https://www.youtube.com/watch?v=dZgVxmf6jkA",
            listOf("اگر زانو درد دارید با احتیاط انجام دهید")
        )
    )

    fun generateOfflinePlan(stats: UserStats): WeeklyPlan {
        // 1. Determine Difficulty Level
        val userDifficulty = when (stats.experience) {
            "مبتدی (تازه شروع می‌کنم)" -> 1
            "متوسط (قبلاً تمرین کرده‌ام)" -> 2
            "پیشرفته (منظم تمرین می‌کنم)" -> 3
            else -> 1
        }

        // 2. Filter exercises by equipment
        val userEquipment = stats.equipment.toSet()
        val availableExercises = exerciseDatabase.filter { ex ->
            ex.equipment.all { it == "فقط وزن بدن" || userEquipment.contains(it) || userEquipment.contains("دستگاه‌های کامل باشگاه") }
        }

        // 3. Select reps/sets based on goal
        val (sets, reps) = when (stats.primaryGoal) {
            "کاهش وزن/چربی" -> Pair(3, "15-20")
            "افزایش عضله/قدرت" -> Pair(4, "8-12")
            "بهبود استقامت/قدرت هوازی" -> Pair(3, "20-25")
            else -> Pair(3, "12-15")
        }

        // 4. Generate Days
        val daysPerWeek = stats.daysPerWeek
        val weeks = mutableListOf<Week>()
        val days = mutableListOf<Day>()

        // For simplicity, we'll create a Full Body or Split routine based on daysPerWeek
        for (i in 1..daysPerWeek) {
            val dailyWorkouts = mutableListOf<Exercise>()
            
            // Pick a mix of categories
            val categoriesToPick = if (daysPerWeek <= 3) {
                 // Full Body: Pick 1 from each major group
                 listOf(ExerciseCategory.CHEST, ExerciseCategory.BACK, ExerciseCategory.LEGS, ExerciseCategory.SHOULDERS, ExerciseCategory.CORE, ExerciseCategory.CARDIO)
            } else {
                 // Split (Randomly pick 4-5 categories per day for variety)
                 ExerciseCategory.values().toList().shuffled().take(5)
            }

            categoriesToPick.forEach { cat ->
                val availableInCat = availableExercises.filter { it.category == cat }
                if (availableInCat.isNotEmpty()) {
                    // Try to find one at user difficulty, fallback to any
                    val picked = availableInCat.find { it.difficulty <= userDifficulty } ?: availableInCat.random()
                    dailyWorkouts.add(
                        Exercise(
                            name = picked.name,
                            nameEn = picked.nameEn,
                            description = picked.description,
                            videoUrl = picked.videoUrl,
                            sets = sets,
                            reps = reps,
                            restSeconds = if (stats.primaryGoal.contains("کاهش")) 45 else 60,
                            commonMistakes = listOf("انجام سریع حرکت"),
                            injuryWarnings = picked.injuryWarnings
                        )
                    )
                }
            }

            days.add(
                Day(
                    dayNumber = i,
                    dayName = "روز $i - تمرین اختصاصی",
                    workouts = dailyWorkouts
                )
            )
        }

        weeks.add(Week(weekNumber = 1, days = days))

        return WeeklyPlan(
            name = "برنامه تمرینی اختصاصی یو-فیت",
            description = "این برنامه بر اساس هدف (${stats.primaryGoal}) و تجهیزات شما در ${stats.location} طراحی شده است.",
            targetAudience = stats.name,
            weeks = weeks
        )
    }
}

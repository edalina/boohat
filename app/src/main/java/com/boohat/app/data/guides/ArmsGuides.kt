package com.boohat.app.data.guides

import com.boohat.app.data.ExerciseGuide

internal val armsGuides: Map<String, ExerciseGuide> = mapOf(
    "Bicep Curl (Barbell)" to guide(
        setUp = "Stand with your feet hip-width apart. Hold the bar with your palms facing forward and your hands about shoulder-width apart.",
        steps = listOf(
            "Keep your elbows close to your sides.",
            "Curl the bar up towards your shoulders.",
            "Squeeze for a moment at the top.",
            "Lower slowly until your arms are straight.",
        ),
        mistakes = listOf(
            "Swinging your body" to "Use less weight, or stand with your back to a wall.",
            "Elbows moving forward" to "Keep them beside your ribs.",
        ),
        breathing = "Out as you curl, in as you lower.",
    ),
    "Bicep Curl (Dumbbell)" to guide(
        setUp = "Stand with a dumbbell in each hand, arms at your sides and palms facing forward.",
        steps = listOf(
            "Keep your elbows close to your sides.",
            "Curl the dumbbells up towards your shoulders.",
            "Squeeze for a moment at the top.",
            "Lower slowly until your arms are straight.",
        ),
        mistakes = listOf(
            "Swinging the weights" to "Go lighter and keep your body still.",
            "Only going halfway down" to "Straighten your arms every rep.",
        ),
        breathing = "Out as you curl, in as you lower.",
    ),
    "Hammer Curl" to guide(
        setUp = "Stand with a dumbbell in each hand, arms at your sides and palms facing each other.",
        steps = listOf(
            "Keep your elbows close to your sides.",
            "Curl the dumbbells up, with your thumbs pointing up the whole time.",
            "Pause for a moment at the top.",
            "Lower slowly until your arms are straight.",
        ),
        mistakes = listOf(
            "Palms turning up" to "Keep them facing each other from start to finish.",
            "Leaning back" to "Tighten your midsection and use less weight.",
        ),
        breathing = "Out as you curl, in as you lower.",
    ),
    "Preacher Curl" to guide(
        setUp = "Adjust the seat so your armpits rest at the top of the pad. Lay your upper arms on it and take the bar with your palms up.",
        steps = listOf(
            "Start with your arms almost straight.",
            "Curl the bar up without lifting your elbows.",
            "Stop before your forearms are fully upright.",
            "Lower slowly.",
        ),
        mistakes = listOf(
            "Dropping into the bottom" to "Lower for two seconds and keep a slight bend.",
            "Lifting off the seat" to "Use less weight and stay down.",
        ),
        breathing = "Out as you curl, in as you lower.",
    ),
    "Tricep Pushdown (Cable)" to guide(
        setUp = "Set a cable high with a short bar. Stand close, hold the bar with your palms down and tuck your elbows into your sides.",
        steps = listOf(
            "Lean slightly forward and keep your shoulders down.",
            "Push the bar down until your arms are straight.",
            "Squeeze for a moment.",
            "Let the bar rise until your forearms are just above level.",
        ),
        mistakes = listOf(
            "Elbows drifting forward" to "Pin them to your sides.",
            "Leaning your body over the bar" to "Use less weight.",
        ),
        breathing = "Out as you push down, in as the bar rises.",
    ),
    "Skull Crusher" to guide(
        setUp = "Lie on a flat bench holding an EZ-bar or barbell over your shoulders with straight arms. Tilt your arms slightly back towards your head.",
        steps = listOf(
            "Keep your upper arms still.",
            "Bend your elbows and lower the bar towards your forehead, or just behind it.",
            "Pause for a moment.",
            "Straighten your arms to lift the bar back up.",
        ),
        mistakes = listOf(
            "Elbows spreading apart" to "Keep them about shoulder-width apart.",
            "Lowering too fast" to "Take two seconds, and have a spotter for heavy sets.",
        ),
        breathing = "In as you lower, out as you straighten your arms.",
    ),
    "Overhead Tricep Extension" to guide(
        setUp = "Stand or sit tall. Hold one dumbbell with both hands and lift it overhead with straight arms.",
        steps = listOf(
            "Tighten your midsection and keep your upper arms near your ears.",
            "Bend your elbows and lower the dumbbell behind your head.",
            "Stop when you feel a stretch in the backs of your arms.",
            "Straighten your arms to lift it back up.",
        ),
        mistakes = listOf(
            "Lower back arching" to "Keep your ribs down, or sit against a pad.",
            "Elbows flaring wide" to "Point them forward as much as is comfortable.",
        ),
        breathing = "In as you lower, out as you straighten your arms.",
    ),
    "EZ-Bar Curl" to guide(
        setUp = "Stand with your feet hip-width apart. Hold the angled parts of the EZ-bar with your palms facing up.",
        steps = listOf(
            "Keep your elbows close to your sides.",
            "Curl the bar up towards your shoulders.",
            "Squeeze for a moment at the top.",
            "Lower slowly until your arms are straight.",
        ),
        mistakes = listOf(
            "Swinging your hips" to "Use less weight and keep your body still.",
            "Wrists bending back" to "Keep them in line with your forearms.",
        ),
        breathing = "Out as you curl, in as you lower.",
    ),
    "Cable Curl" to guide(
        setUp = "Set a cable at the lowest setting with a short bar. Stand facing it, a small step back, with your palms up.",
        steps = listOf(
            "Keep your elbows close to your sides.",
            "Curl the bar up towards your shoulders.",
            "Squeeze for a moment at the top.",
            "Lower slowly until your arms are straight.",
        ),
        mistakes = listOf(
            "Leaning back" to "Stand tall and use less weight.",
            "Letting the cable pull you down" to "Control the way down for about two seconds.",
        ),
        breathing = "Out as you curl, in as you lower.",
    ),
    "Incline Curl (Dumbbell)" to guide(
        setUp = "Set a bench to about 55 degrees. Sit back with a dumbbell in each hand and let your arms hang straight down.",
        steps = listOf(
            "Keep your back and shoulders on the bench.",
            "Curl the dumbbells up without moving your elbows forward.",
            "Squeeze for a moment at the top.",
            "Lower slowly until your arms are straight.",
        ),
        mistakes = listOf(
            "Shoulders rolling forward" to "Keep them back against the pad.",
            "Going too heavy" to "Use less than you would standing up.",
        ),
        breathing = "Out as you curl, in as you lower.",
    ),
    "Concentration Curl" to guide(
        setUp = "Sit on a bench with your feet wide. Lean forward and rest the back of your upper arm against the inside of your thigh.",
        steps = listOf(
            "Start with your arm straight.",
            "Curl the dumbbell up towards your shoulder.",
            "Squeeze for a moment at the top.",
            "Lower slowly. Finish the set, then change sides.",
        ),
        mistakes = listOf(
            "Using your leg to push" to "Keep your thigh still.",
            "Rocking your body" to "Go lighter and move only your forearm.",
        ),
        breathing = "Out as you curl, in as you lower.",
    ),
    "Reverse Curl (EZ-Bar)" to guide(
        setUp = "Stand with your feet hip-width apart. Hold the bar with your palms facing down, about shoulder-width apart.",
        steps = listOf(
            "Keep your elbows close to your sides and your wrists straight.",
            "Curl the bar up to about chest height.",
            "Pause for a moment.",
            "Lower slowly until your arms are straight.",
        ),
        mistakes = listOf(
            "Wrists dropping" to "Keep your knuckles in line with your forearms.",
            "Going too heavy" to "Start with much less than your normal curl.",
        ),
        breathing = "Out as you curl, in as you lower.",
    ),
    "Wrist Curl" to guide(
        setUp = "Sit on a bench and rest your forearms on your thighs with your palms up. Your wrists should hang just past your knees.",
        steps = listOf(
            "Let your wrists bend back slowly.",
            "Curl your hands up as far as you can.",
            "Hold for a moment.",
            "Lower slowly.",
        ),
        mistakes = listOf(
            "Lifting your forearms" to "Keep them flat on your thighs.",
            "Using a big, fast swing" to "Use a light weight and move slowly.",
        ),
        breathing = "Out as you curl, in as you lower.",
    ),
    "Close-Grip Bench Press" to guide(
        setUp = "Lie on a flat bench with your eyes under the bar. Set safety bars or ask for a spotter, and take the bar about shoulder-width apart.",
        steps = listOf(
            "Squeeze your shoulder blades together.",
            "Lower the bar to your lower chest, with your elbows close to your sides.",
            "Pause for a moment.",
            "Press up until your arms are straight.",
        ),
        mistakes = listOf(
            "Hands too close together" to "Shoulder-width is enough and kinder to your wrists.",
            "Elbows flaring out" to "Keep them near your ribs.",
        ),
        breathing = "In on the way down, out as you press up.",
    ),
    "Rope Pushdown (Cable)" to guide(
        setUp = "Set a cable high with a rope. Stand close, hold the ends with your palms facing each other and tuck your elbows into your sides.",
        steps = listOf(
            "Lean slightly forward and keep your shoulders down.",
            "Push the rope down and pull the ends apart at the bottom.",
            "Squeeze for a moment with your arms straight.",
            "Let the rope rise until your forearms are just above level.",
        ),
        mistakes = listOf(
            "Elbows drifting forward" to "Pin them to your sides.",
            "Stopping before your arms are straight" to "Use less weight and finish each rep.",
        ),
        breathing = "Out as you push down, in as the rope rises.",
    ),
    "Tricep Kickback (Dumbbell)" to guide(
        setUp = "Hold a light dumbbell and lean forward with your other hand on a bench. Keep your back flat and lift your upper arm in line with your body.",
        steps = listOf(
            "Start with your elbow bent at about 90 degrees.",
            "Straighten your arm behind you without moving your upper arm.",
            "Squeeze for a moment.",
            "Bend your elbow slowly. Finish the set, then change sides.",
        ),
        mistakes = listOf(
            "Upper arm dropping" to "Keep it level with your body.",
            "Swinging the dumbbell" to "Go lighter and pause at the top.",
        ),
        breathing = "Out as you straighten your arm, in as you bend it.",
    ),
    "Tricep Dip (Bench)" to guide(
        setUp = "Sit on the edge of a sturdy bench with your hands beside your hips. Slide off the edge and put your feet out in front of you.",
        steps = listOf(
            "Keep your back close to the bench and your shoulders down.",
            "Bend your elbows and lower your hips towards the floor.",
            "Stop when your upper arms are about level with the floor.",
            "Push up until your arms are straight.",
        ),
        mistakes = listOf(
            "Going too low" to "Stop at level, sooner if your shoulders feel it.",
            "Drifting away from the bench" to "Keep your hips close to the edge.",
            "Too hard to control" to "Bend your knees and bring your feet closer.",
        ),
        breathing = "In on the way down, out as you push up.",
    ),
    "Diamond Push-up" to guide(
        setUp = "Start in a push-up position. Bring your hands together under your chest so your thumbs and first fingers make a diamond.",
        steps = listOf(
            "Tighten your midsection and glutes.",
            "Lower your chest towards your hands, with your elbows close to your sides.",
            "Stop just above your hands.",
            "Push up until your arms are straight.",
        ),
        mistakes = listOf(
            "Elbows flaring out" to "Point them back towards your feet.",
            "Sore wrists" to "Move your hands a little farther apart.",
            "Too hard to keep good form" to "Drop to your knees or put your hands on a bench.",
        ),
        breathing = "In on the way down, out as you push up.",
    ),
    "Overhead Tricep Extension (Cable)" to guide(
        setUp = "Attach a rope to a cable. Face away from the machine, hold the rope behind your head and step forward into a split stance, leaning slightly forward.",
        steps = listOf(
            "Tighten your midsection and point your elbows forward.",
            "Straighten your arms without moving your upper arms.",
            "Squeeze for a moment.",
            "Bend your elbows slowly until you feel a stretch.",
        ),
        mistakes = listOf(
            "Lower back arching" to "Keep your ribs down and use less weight.",
            "Upper arms swinging" to "Keep them still and move only your forearms.",
        ),
        breathing = "Out as you straighten your arms, in as you bend them.",
    ),
    "Preacher Curl (Machine)" to guide(
        setUp = "Adjust the seat so your upper arms rest flat on the pad and your elbows line up with the machine's pivot. Take the handles with your palms up.",
        steps = listOf(
            "Start with your arms almost straight.",
            "Curl the handles towards your shoulders.",
            "Squeeze for a moment.",
            "Lower slowly.",
        ),
        mistakes = listOf(
            "Elbows lifting off the pad" to "Use less weight and press them down.",
            "Letting the weight drop" to "Take about two seconds to lower.",
        ),
        breathing = "Out as you curl, in as you lower.",
    ),
    "Spider Curl" to guide(
        setUp = "Set a bench to about 45 degrees and lie with your chest on it. Let your arms hang straight down with a dumbbell in each hand, palms facing forward.",
        steps = listOf(
            "Keep your chest on the bench and your upper arms still.",
            "Curl the dumbbells up.",
            "Squeeze for a moment at the top.",
            "Lower slowly until your arms are straight.",
        ),
        mistakes = listOf(
            "Upper arms swinging" to "Keep them pointing at the floor.",
            "Going too heavy" to "Use less than you would standing up.",
        ),
        breathing = "Out as you curl, in as you lower.",
    ),
)

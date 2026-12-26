package com.boohat.app.data.guides

import com.boohat.app.data.ExerciseGuide

internal val coreGuides: Map<String, ExerciseGuide> = mapOf(
    "Crunch" to guide(
        setUp = "Lie on your back with your knees bent and your feet flat. Rest your fingertips lightly behind your head.",
        steps = listOf(
            "Tighten your stomach and press your lower back into the floor.",
            "Curl your shoulders up off the floor.",
            "Pause for a moment at the top.",
            "Lower slowly.",
        ),
        mistakes = listOf(
            "Pulling on your neck" to "Keep your elbows wide and your chin off your chest.",
            "Using a fast swing" to "Move slowly and only lift your shoulders.",
        ),
        breathing = "Out as you curl up, in as you lower.",
    ),
    "Cable Crunch" to guide(
        setUp = "Set a cable high with a rope and kneel facing it. Hold the ends of the rope beside your head.",
        steps = listOf(
            "Keep your hips still.",
            "Curl your ribs down towards your hips.",
            "Squeeze your stomach for a moment.",
            "Come back up slowly.",
        ),
        mistakes = listOf(
            "Sitting back onto your heels" to "Keep your hips where they are and bend your spine.",
            "Pulling with your arms" to "Hold the rope still beside your head.",
        ),
        breathing = "Out as you curl down, in as you come up.",
    ),
    "Hanging Leg Raise" to guide(
        setUp = "Hang from a bar with your hands about shoulder-width apart and your legs straight.",
        steps = listOf(
            "Pull your shoulders down and tighten your stomach.",
            "Raise your legs in front of you until they're about level.",
            "Tilt your hips up slightly at the top.",
            "Lower your legs slowly.",
        ),
        mistakes = listOf(
            "Swinging" to "Lower slowly and stop fully between reps.",
            "Too hard with straight legs" to "Bend your knees.",
        ),
        breathing = "Out as you raise, in as you lower.",
    ),
    "Russian Twist" to guide(
        setUp = "Sit on the floor with your knees bent. Lean back slightly with your chest up, and hold a weight in front of you.",
        steps = listOf(
            "Tighten your stomach and keep your back straight.",
            "Turn your shoulders to one side.",
            "Turn through the middle to the other side.",
            "Keep your hips and legs still.",
        ),
        mistakes = listOf(
            "Only moving your arms" to "Turn your chest with the weight.",
            "Back rounding" to "Sit up a little taller or use less weight.",
        ),
        breathing = "Out as you turn to each side, in as you pass the middle.",
    ),
    "Ab Wheel Rollout" to guide(
        setUp = "Kneel on something soft with the wheel under your shoulders. Hold the handles with straight arms.",
        steps = listOf(
            "Tighten your stomach and glutes.",
            "Roll forward slowly, keeping your back flat.",
            "Stop before your lower back starts to sag.",
            "Pull the wheel back towards your knees.",
        ),
        mistakes = listOf(
            "Lower back sagging" to "Don't roll out as far.",
            "Bending your arms" to "Keep them straight and pull with your stomach.",
        ),
        breathing = "In as you roll out, out as you come back.",
    ),
    "Hanging Knee Raise" to guide(
        setUp = "Hang from a bar with your hands about shoulder-width apart.",
        steps = listOf(
            "Pull your shoulders down and tighten your stomach.",
            "Bring your knees up towards your chest.",
            "Tilt your hips up slightly at the top.",
            "Lower your legs slowly.",
        ),
        mistakes = listOf(
            "Swinging" to "Stop fully between reps.",
            "Only lifting your thighs" to "Curl your hips up at the end.",
        ),
        breathing = "Out as you raise, in as you lower.",
    ),
    "Lying Leg Raise" to guide(
        setUp = "Lie on your back with your legs straight and your hands at your sides or under your hips.",
        steps = listOf(
            "Press your lower back into the floor.",
            "Raise your legs until they point up.",
            "Lower them slowly.",
            "Stop just above the floor, or sooner if your back starts to lift.",
        ),
        mistakes = listOf(
            "Lower back arching" to "Don't lower your legs as far, or bend your knees.",
            "Dropping your legs" to "Take about two seconds on the way down.",
        ),
        breathing = "Out as you raise, in as you lower.",
    ),
    "Decline Sit-up" to guide(
        setUp = "Hook your legs under the pads of a decline bench and lie back. Cross your arms over your chest.",
        steps = listOf(
            "Tighten your stomach.",
            "Curl your shoulders up first, then your back.",
            "Come up until your chest is near your thighs.",
            "Lower yourself slowly.",
        ),
        mistakes = listOf(
            "Throwing yourself up" to "Use a flatter bench and move slowly.",
            "Pulling on your neck" to "Keep your arms across your chest.",
        ),
        breathing = "Out as you come up, in as you lower.",
    ),
    "Bicycle Crunch" to guide(
        setUp = "Lie on your back with your fingertips behind your head. Lift your shoulders and feet off the floor.",
        steps = listOf(
            "Bring one knee in as you straighten the other leg.",
            "Turn your shoulders so your opposite elbow moves towards that knee.",
            "Switch sides smoothly.",
            "Keep your lower back on the floor.",
        ),
        mistakes = listOf(
            "Rushing" to "Slow down and pause on each side.",
            "Pulling on your neck" to "Turn from your ribs and keep your elbows wide.",
        ),
        breathing = "Out as you turn to each side, in as you switch.",
    ),
    "Cable Woodchop" to guide(
        setUp = "Set a cable high and stand side-on to it, with your feet wider than your shoulders. Hold the handle with both hands.",
        steps = listOf(
            "Keep your arms almost straight and tighten your stomach.",
            "Pull the handle down and across your body to the opposite hip.",
            "Turn your hips and shoulders together.",
            "Return slowly. Finish the set, then change sides.",
        ),
        mistakes = listOf(
            "Pulling with your arms" to "Keep them long and turn your body.",
            "Back foot stuck flat" to "Let that heel lift as you turn.",
        ),
        breathing = "Out as you pull across, in as you return.",
    ),
    "Pallof Press" to guide(
        setUp = "Set a cable at chest height and stand side-on to it. Hold the handle at your chest with both hands and step away until the cable is tight.",
        steps = listOf(
            "Stand tall with your knees slightly bent and your stomach tight.",
            "Press the handle straight out in front of you.",
            "Hold for a second or two without letting it turn you.",
            "Bring it back to your chest. Finish the set, then change sides.",
        ),
        mistakes = listOf(
            "Body turning towards the cable" to "Use less weight or step closer.",
            "Shoulders creeping up" to "Keep them down as you press.",
        ),
        breathing = "Out as you press, in as you bring it back.",
    ),
    "V-up" to guide(
        setUp = "Lie on your back with your legs straight and your arms stretched out past your head.",
        steps = listOf(
            "Tighten your stomach.",
            "Lift your legs and upper body together.",
            "Reach your hands towards your feet.",
            "Lower both slowly to the floor.",
        ),
        mistakes = listOf(
            "Swinging up" to "Move slowly and stay in control.",
            "Too hard with straight legs" to "Bend your knees as you come up.",
        ),
        breathing = "Out as you fold up, in as you lower.",
    ),
)

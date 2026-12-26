package com.boohat.app.data.guides

import com.boohat.app.data.ExerciseGuide

internal val backGuides: Map<String, ExerciseGuide> = mapOf(
    "Deadlift (Barbell)" to guide(
        setUp = "Stand with the bar over the middle of your feet, about hip-width apart. Bend down and take the bar just outside your legs, with your shins close to it.",
        steps = listOf(
            "Lift your chest, flatten your back and tighten your midsection.",
            "Pull the slack out of the bar, then push the floor away.",
            "Keep the bar close to your legs as you stand up tall.",
            "Push your hips back and lower the bar the same way.",
        ),
        mistakes = listOf(
            "Back rounding" to "Use less weight, and set your back before you pull.",
            "Bar drifting away from you" to "Keep it over the middle of your feet.",
            "Leaning back at the top" to "Just stand tall and squeeze your glutes.",
        ),
        breathing = "Big breath in before you lift, out once you're standing.",
    ),
    "Pull-up" to guide(
        setUp = "Hang from the bar with your palms facing away and your hands a little wider than your shoulders. Use a box if you can't reach it easily.",
        steps = listOf(
            "Start with your arms straight and pull your shoulders down.",
            "Drive your elbows towards your sides and pull your chest up.",
            "Go up until your chin is over the bar.",
            "Lower yourself slowly until your arms are straight.",
        ),
        mistakes = listOf(
            "Swinging or kicking" to "Cross your ankles and tighten your midsection.",
            "Only doing the top half" to "Come all the way down, or use a band for help.",
        ),
        breathing = "Out as you pull up, in on the way down.",
    ),
    "Chin-up" to guide(
        setUp = "Hang from the bar with your palms facing you and your hands about shoulder-width apart.",
        steps = listOf(
            "Start with your arms straight and pull your shoulders down.",
            "Pull your elbows down and in until your chin is over the bar.",
            "Pause for a moment at the top.",
            "Lower yourself slowly until your arms are straight.",
        ),
        mistakes = listOf(
            "Stretching your neck to reach the bar" to "Think about bringing your chest up instead.",
            "Dropping down fast" to "Take about two seconds to lower.",
        ),
        breathing = "Out as you pull up, in on the way down.",
    ),
    "Lat Pulldown" to guide(
        setUp = "Adjust the pad so it holds your thighs down. Take the bar a little wider than your shoulders with your palms facing away, then sit with your feet flat.",
        steps = listOf(
            "Start with your arms straight and your chest up. Lean back slightly.",
            "Pull your shoulders down, then drive your elbows towards your sides.",
            "Bring the bar to your upper chest and pause for a moment.",
            "Let the bar rise slowly until your arms are straight again.",
        ),
        mistakes = listOf(
            "Swinging back to move the weight" to "Use less weight and keep your body still.",
            "Pulling the bar behind your neck" to "Bring it down in front, to your upper chest.",
            "Letting the weight drop back" to "Take about two seconds on the way up.",
        ),
        breathing = "Out as you pull down, in as the bar rises.",
    ),
    "Bent-over Row (Barbell)" to guide(
        setUp = "Stand with your feet hip-width apart and take the bar just outside your legs. Bend at your hips until your back is well forward but flat, knees slightly bent.",
        steps = listOf(
            "Let the bar hang with straight arms and tighten your midsection.",
            "Pull the bar to your stomach, with your elbows close to your sides.",
            "Squeeze your shoulder blades together.",
            "Lower the bar until your arms are straight.",
        ),
        mistakes = listOf(
            "Standing up as you pull" to "Use less weight and hold the same angle.",
            "Back rounding" to "Lift your chest and bend your knees a little more.",
        ),
        breathing = "Out as you pull, in as you lower.",
    ),
    "One-arm Row (Dumbbell)" to guide(
        setUp = "Put one hand and the same-side knee on a bench. Keep your other foot on the floor and your back flat, and let the dumbbell hang.",
        steps = listOf(
            "Pull your shoulder back, then drive your elbow up towards your hip.",
            "Stop when the dumbbell is beside your ribs.",
            "Lower it slowly until your arm is straight.",
            "Finish the set, then change sides.",
        ),
        mistakes = listOf(
            "Twisting your body to lift" to "Keep both shoulders level with the floor.",
            "Pulling towards your shoulder" to "Aim the dumbbell at your hip.",
        ),
        breathing = "Out as you pull, in as you lower.",
    ),
    "Seated Cable Row" to guide(
        setUp = "Sit with your feet on the plates and your knees slightly bent. Take the handle and sit up tall with your arms straight.",
        steps = listOf(
            "Pull your shoulders back, then bring the handle to your stomach.",
            "Keep your elbows close to your sides.",
            "Squeeze your shoulder blades together for a moment.",
            "Let the handle go forward slowly until your arms are straight.",
        ),
        mistakes = listOf(
            "Rocking back and forth" to "Keep your body nearly still and use less weight.",
            "Shoulders creeping up" to "Pull them down before each rep.",
        ),
        breathing = "Out as you pull, in as you return.",
    ),
    "T-Bar Row" to guide(
        setUp = "Stand over the bar with your feet on either side. Bend at your hips with a flat back and slightly bent knees, and take the handles.",
        steps = listOf(
            "Lift the weight off the floor and tighten your midsection.",
            "Pull the handles towards your stomach.",
            "Squeeze your shoulder blades together.",
            "Lower until your arms are straight, without resting the weight.",
        ),
        mistakes = listOf(
            "Jerking the weight up" to "Use less weight and keep your back still.",
            "Back rounding" to "Push your hips back and lift your chest.",
        ),
        breathing = "Out as you pull, in as you lower.",
    ),
    "Face Pull" to guide(
        setUp = "Set a cable at about head height with a rope on it. Hold the ends with your thumbs towards you and step back until your arms are straight.",
        steps = listOf(
            "Stand tall with your midsection tight.",
            "Pull the rope towards your face, with your elbows high and wide.",
            "Pull the ends apart as they reach the sides of your head.",
            "Let your arms straighten slowly.",
        ),
        mistakes = listOf(
            "Going too heavy" to "Pick a weight you can hold for a second at your face.",
            "Leaning back" to "Put one foot in front and keep your ribs down.",
        ),
        breathing = "Out as you pull, in as you return.",
    ),
    "Pendlay Row (Barbell)" to guide(
        setUp = "Stand with the bar on the floor over the middle of your feet. Bend until your back is flat and about level with the floor, then take the bar wider than your legs.",
        steps = listOf(
            "Tighten your midsection with your arms straight.",
            "Pull the bar quickly to your lower chest.",
            "Lower it all the way to the floor.",
            "Reset your back before the next rep.",
        ),
        mistakes = listOf(
            "Lifting your chest as you pull" to "Keep your back level and use less weight.",
            "Bouncing the bar" to "Let it come to a full stop each time.",
        ),
        breathing = "In before each pull, out as you lower.",
    ),
    "Chest-Supported Row (Dumbbell)" to guide(
        setUp = "Set a bench to about 40 degrees and lie with your chest on it. Keep your feet on the floor and let the dumbbells hang.",
        steps = listOf(
            "Pull your shoulder blades back.",
            "Drive your elbows up and back until the dumbbells reach your sides.",
            "Squeeze for a moment.",
            "Lower until your arms are straight.",
        ),
        mistakes = listOf(
            "Chest lifting off the bench" to "Use less weight and stay on the pad.",
            "Shrugging" to "Keep your shoulders away from your ears.",
        ),
        breathing = "Out as you pull, in as you lower.",
    ),
    "Seated Row (Machine)" to guide(
        setUp = "Adjust the seat so the handles are level with your lower chest. Sit with your chest against the pad and your feet flat.",
        steps = listOf(
            "Take the handles with straight arms.",
            "Pull your elbows back past your sides.",
            "Squeeze your shoulder blades together for a moment.",
            "Let the handles go forward slowly.",
        ),
        mistakes = listOf(
            "Pushing off the pad" to "Keep your chest on it and use less weight.",
            "Cutting the stretch short" to "Let your arms straighten fully each time.",
        ),
        breathing = "Out as you pull, in as you return.",
    ),
    "Inverted Row" to guide(
        setUp = "Set a bar at about waist height and lie under it. Take it a little wider than your shoulders and keep your body straight, heels on the floor.",
        steps = listOf(
            "Tighten your midsection and glutes.",
            "Pull your chest up to the bar.",
            "Squeeze your shoulder blades together.",
            "Lower yourself until your arms are straight.",
        ),
        mistakes = listOf(
            "Hips sagging" to "Squeeze your glutes and keep one straight line.",
            "Too hard to reach the bar" to "Raise the bar or bend your knees.",
        ),
        breathing = "Out as you pull, in on the way down.",
    ),
    "Assisted Pull-up (Machine)" to guide(
        setUp = "Choose how much help you want: more weight on the stack makes it easier. Hold the handles, then kneel on the pad.",
        steps = listOf(
            "Start with your arms straight and pull your shoulders down.",
            "Drive your elbows down until your chin is at hand height.",
            "Pause for a moment at the top.",
            "Lower slowly until your arms are straight.",
        ),
        mistakes = listOf(
            "Using too much help" to "Take a little weight off once your sets feel easy.",
            "Bouncing off the pad" to "Move slowly and stay in control.",
        ),
        breathing = "Out as you pull up, in on the way down.",
    ),
    "Straight-Arm Pulldown (Cable)" to guide(
        setUp = "Set a cable high with a bar on it. Hold it with your arms nearly straight, step back and lean slightly forward from your hips.",
        steps = listOf(
            "Pull your shoulders down.",
            "Sweep the bar down in an arc until it reaches your thighs.",
            "Squeeze for a moment.",
            "Let it rise slowly to about head height.",
        ),
        mistakes = listOf(
            "Bending your elbows" to "Keep the same slight bend and use less weight.",
            "Using your body to push down" to "Hold the same lean throughout.",
        ),
        breathing = "Out as you pull down, in as the bar rises.",
    ),
    "Rack Pull (Barbell)" to guide(
        setUp = "Set the rack's safety bars so the bar sits around knee height. Stand with your feet hip-width apart and the bar against your legs.",
        steps = listOf(
            "Push your hips back, flatten your back and take the bar.",
            "Tighten your midsection and stand up, keeping the bar close.",
            "Squeeze your glutes at the top.",
            "Lower the bar back to the safety bars under control.",
        ),
        mistakes = listOf(
            "Leaning back at the top" to "Stop when you're standing tall.",
            "Loading far too heavy" to "Only use a weight you can lift with a flat back.",
        ),
        breathing = "Big breath in before you lift, out once you're standing.",
    ),
    "Back Extension" to guide(
        setUp = "Adjust the pad so it sits just below your hips. Hook your ankles under the rollers and cross your arms over your chest.",
        steps = listOf(
            "Start with your body in a straight line.",
            "Bend at your hips and lower your chest, keeping your back flat.",
            "Stop when you feel a stretch in the backs of your legs.",
            "Come back up until your body is straight again.",
        ),
        mistakes = listOf(
            "Arching too far at the top" to "Stop when your body is in line.",
            "Swinging up quickly" to "Take about two seconds each way.",
        ),
        breathing = "In on the way down, out as you come up.",
    ),
    "Close-Grip Lat Pulldown" to guide(
        setUp = "Attach a V-shaped handle and adjust the pad so it holds your thighs down. Hold the handle with your palms facing each other, then sit with your feet flat.",
        steps = listOf(
            "Start with your arms straight and your chest up. Lean back slightly.",
            "Pull your shoulders down, then drive your elbows towards your sides.",
            "Bring the handle to your upper chest and pause for a moment.",
            "Let it rise slowly until your arms are straight.",
        ),
        mistakes = listOf(
            "Swinging back to move the weight" to "Use less weight and keep your body still.",
            "Shoulders shrugging up" to "Pull them down before each rep.",
        ),
        breathing = "Out as you pull down, in as the handle rises.",
    ),
    "Trap Bar Deadlift" to guide(
        setUp = "Stand in the middle of the bar with your feet about hip-width apart. Bend your hips and knees, and take the handles at your sides.",
        steps = listOf(
            "Lift your chest, flatten your back and tighten your midsection.",
            "Push the floor away and stand up tall.",
            "Squeeze your glutes at the top.",
            "Bend your hips and knees to lower it the same way.",
        ),
        mistakes = listOf(
            "Back rounding" to "Use less weight, and set your back before you lift.",
            "Bar tipping forwards or backwards" to "Hold the middle of the handles.",
        ),
        breathing = "Big breath in before you lift, out once you're standing.",
    ),
    "Good Morning (Barbell)" to guide(
        setUp = "Set the rack's safety bars just below your lowest position. Rest a light bar on your upper back and stand with your feet about hip-width apart, knees slightly bent.",
        steps = listOf(
            "Tighten your midsection.",
            "Push your hips straight back and lean forward with a flat back.",
            "Stop when you feel a stretch in the backs of your legs.",
            "Squeeze your glutes and stand up.",
        ),
        mistakes = listOf(
            "Back rounding" to "Don't lean as far, and use less weight.",
            "Turning it into a squat" to "Move your hips back, not down.",
            "Starting too heavy" to "Practise with an empty bar first.",
        ),
        breathing = "In on the way down, out as you stand up.",
    ),
)

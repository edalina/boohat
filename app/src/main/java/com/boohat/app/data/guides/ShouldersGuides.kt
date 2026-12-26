package com.boohat.app.data.guides

import com.boohat.app.data.ExerciseGuide

internal val shouldersGuides: Map<String, ExerciseGuide> = mapOf(
    "Overhead Press (Barbell)" to guide(
        setUp = "Set the bar at upper-chest height in a rack. Take it just outside your shoulders, rest it on the front of your shoulders and step back.",
        steps = listOf(
            "Tighten your midsection and glutes.",
            "Press the bar straight up, moving your head back slightly to let it pass.",
            "Finish with your arms straight and the bar over the middle of your feet.",
            "Lower it to your shoulders under control.",
        ),
        mistakes = listOf(
            "Leaning back" to "Squeeze your glutes and use less weight.",
            "Bar travelling forward" to "Keep it close to your face on the way up.",
        ),
        breathing = "In before you press, out as you pass your head.",
    ),
    "Shoulder Press (Dumbbell)" to guide(
        setUp = "Sit on a bench with back support. Hold the dumbbells at shoulder height with your palms facing forward.",
        steps = listOf(
            "Sit tall with your back against the pad and your feet flat.",
            "Press the dumbbells up until your arms are straight.",
            "Lower them slowly to about ear height.",
            "Keep your wrists over your elbows throughout.",
        ),
        mistakes = listOf(
            "Lower back arching off the pad" to "Tighten your midsection and use less weight.",
            "Stopping halfway down" to "Lower until your hands are at least level with your ears.",
        ),
        breathing = "Out as you press, in as you lower.",
    ),
    "Lateral Raise (Dumbbell)" to guide(
        setUp = "Stand with your feet hip-width apart and light dumbbells at your sides. Bend your elbows slightly.",
        steps = listOf(
            "Raise your arms out to the sides.",
            "Stop when your hands are about shoulder height.",
            "Pause for a moment.",
            "Lower slowly to your sides.",
        ),
        mistakes = listOf(
            "Swinging the weights up" to "Go lighter and keep your body still.",
            "Shrugging" to "Keep your shoulders down and lead with your elbows.",
        ),
        breathing = "Out as you raise, in as you lower.",
    ),
    "Front Raise (Dumbbell)" to guide(
        setUp = "Stand with your feet hip-width apart and the dumbbells in front of your thighs, palms facing you.",
        steps = listOf(
            "Tighten your midsection.",
            "Raise your arms forward with a slight bend in your elbows.",
            "Stop at about shoulder height.",
            "Lower slowly.",
        ),
        mistakes = listOf(
            "Leaning back to lift" to "Use lighter dumbbells.",
            "Dropping your arms" to "Take about two seconds on the way down.",
        ),
        breathing = "Out as you raise, in as you lower.",
    ),
    "Rear Delt Fly" to guide(
        setUp = "Hold light dumbbells and bend at your hips until your back is nearly level with the floor. Keep your knees slightly bent and let your arms hang.",
        steps = listOf(
            "Keep your back flat and a slight bend in your elbows.",
            "Raise your arms out to the sides.",
            "Stop when they're about level with your back.",
            "Lower slowly.",
        ),
        mistakes = listOf(
            "Using your back to swing" to "Go lighter and keep your body still.",
            "Pulling your elbows towards your hips" to "Reach out wide instead.",
        ),
        breathing = "Out as you raise, in as you lower.",
    ),
    "Shrug (Dumbbell)" to guide(
        setUp = "Stand tall with a dumbbell in each hand, arms straight at your sides.",
        steps = listOf(
            "Lift your shoulders straight up towards your ears.",
            "Hold for a second at the top.",
            "Lower slowly until your shoulders are fully down.",
        ),
        mistakes = listOf(
            "Rolling your shoulders" to "Move straight up and down.",
            "Bending your elbows" to "Let your arms hang and only lift your shoulders.",
        ),
        breathing = "Out as you lift, in as you lower.",
    ),
    "Arnold Press" to guide(
        setUp = "Sit on a bench with back support. Hold the dumbbells in front of your shoulders with your palms facing you.",
        steps = listOf(
            "Open your elbows out to the sides as you begin to press.",
            "Turn your palms forward on the way up.",
            "Finish with your arms straight overhead.",
            "Reverse the turn as you lower.",
        ),
        mistakes = listOf(
            "Rushing the turn" to "Turn smoothly through the whole press.",
            "Lower back arching" to "Keep your back on the pad and use less weight.",
        ),
        breathing = "Out as you press, in as you lower.",
    ),
    "Shoulder Press (Machine)" to guide(
        setUp = "Adjust the seat so the handles are about shoulder height. Sit with your back against the pad and your feet flat.",
        steps = listOf(
            "Take the handles and tighten your midsection.",
            "Press up until your arms are almost straight.",
            "Lower slowly until your hands are level with your shoulders.",
        ),
        mistakes = listOf(
            "Seat too low or too high" to "Set the handles level with your shoulders before you start.",
            "Letting the weights slam" to "Stop just before the stack touches down.",
        ),
        breathing = "Out as you press, in as you lower.",
    ),
    "Landmine Press" to guide(
        setUp = "Put one end of a bar in a landmine holder or a safe corner. Stand facing it, holding the other end at your shoulder.",
        steps = listOf(
            "Lean slightly forward and tighten your midsection.",
            "Press the bar up and forward until your arm is straight.",
            "Let your shoulder reach forward at the top.",
            "Lower it slowly to your shoulder.",
        ),
        mistakes = listOf(
            "Twisting as you press" to "Keep your hips and shoulders facing forward.",
            "Leaning back" to "Keep your ribs down and use less weight.",
        ),
        breathing = "Out as you press, in as you lower.",
    ),
    "Pike Push-up" to guide(
        setUp = "Start in a push-up position. Walk your feet in and lift your hips high, so your body makes an upside-down V.",
        steps = listOf(
            "Place your hands a little wider than your shoulders.",
            "Bend your elbows and lower your head towards the floor, just in front of your hands.",
            "Stop just above the floor.",
            "Push back up until your arms are straight.",
        ),
        mistakes = listOf(
            "Hips dropping into a normal push-up" to "Keep them high the whole time.",
            "Elbows flaring wide" to "Point them back at an angle.",
        ),
        breathing = "In on the way down, out as you push up.",
    ),
    "Lateral Raise (Cable)" to guide(
        setUp = "Set a cable at the lowest setting. Stand side-on to it and take the handle with the hand that's farther away, so the cable crosses in front of you.",
        steps = listOf(
            "Stand tall and bend your elbow slightly.",
            "Raise your arm out to the side to about shoulder height.",
            "Pause for a moment.",
            "Lower slowly, then change sides after the set.",
        ),
        mistakes = listOf(
            "Leaning away to lift" to "Hold the frame for balance and use less weight.",
            "Raising too high" to "Stop at shoulder height.",
        ),
        breathing = "Out as you raise, in as you lower.",
    ),
    "Upright Row (Barbell)" to guide(
        setUp = "Stand tall and hold the bar in front of your thighs, with your hands about shoulder-width apart.",
        steps = listOf(
            "Pull the bar up close to your body, leading with your elbows.",
            "Stop when your elbows reach shoulder height.",
            "Pause for a moment.",
            "Lower slowly.",
        ),
        mistakes = listOf(
            "Pulling up to your chin" to "Stop at chest height. Higher can pinch your shoulders.",
            "Hands too close together" to "Keep them about shoulder-width apart.",
        ),
        breathing = "Out as you pull, in as you lower.",
    ),
    "Reverse Pec Deck" to guide(
        setUp = "Sit facing the pad with your chest against it. Set the seat so the handles are at shoulder height, and hold them with your arms nearly straight.",
        steps = listOf(
            "Keep your chest on the pad and your shoulders down.",
            "Open your arms out and back in a wide arc.",
            "Stop when they're in line with your shoulders.",
            "Return slowly.",
        ),
        mistakes = listOf(
            "Squeezing your arms too far back" to "Stop level with your shoulders.",
            "Bending your elbows to help" to "Keep the same slight bend and use less weight.",
        ),
        breathing = "Out as you open, in as you return.",
    ),
    "Shrug (Barbell)" to guide(
        setUp = "Stand tall and hold the bar in front of your thighs, with your hands just outside your legs.",
        steps = listOf(
            "Lift your shoulders straight up towards your ears.",
            "Hold for a second at the top.",
            "Lower slowly until your shoulders are fully down.",
        ),
        mistakes = listOf(
            "Bouncing with your knees" to "Keep your legs still and use less weight.",
            "Pushing your head forward" to "Look straight ahead and keep your neck long.",
        ),
        breathing = "Out as you lift, in as you lower.",
    ),
    "Push Press (Barbell)" to guide(
        setUp = "Rest the bar on the front of your shoulders with your hands just outside them. Stand with your feet about hip-width apart.",
        steps = listOf(
            "Tighten your midsection and keep your chest up.",
            "Dip a little by bending your knees.",
            "Straighten your legs fast and press the bar overhead.",
            "Lower it to your shoulders, bending your knees to soften the catch.",
        ),
        mistakes = listOf(
            "Dipping too low" to "Only bend your knees a little.",
            "Leaning forward in the dip" to "Keep your chest up and your heels down.",
        ),
        breathing = "In before you dip, out as the bar goes overhead.",
    ),
    "Lateral Raise (Machine)" to guide(
        setUp = "Adjust the seat so your shoulders line up with the machine's pivots. Sit tall with the pads against the outsides of your arms.",
        steps = listOf(
            "Keep your shoulders down and hold the handles lightly.",
            "Push your elbows out and up.",
            "Stop when your upper arms are about level.",
            "Lower slowly.",
        ),
        mistakes = listOf(
            "Lifting with your hands" to "Push the pads with your elbows instead.",
            "Shrugging" to "Use less weight and keep your neck long.",
        ),
        breathing = "Out as you raise, in as you lower.",
    ),
    "Rear Delt Fly (Cable)" to guide(
        setUp = "Set both pulleys at about shoulder height without handles. Take the left cable in your right hand and the right cable in your left, then step back.",
        steps = listOf(
            "Start with your arms crossed in front of you, elbows slightly bent.",
            "Open your arms out and back.",
            "Stop when they're in line with your shoulders.",
            "Return slowly.",
        ),
        mistakes = listOf(
            "Bending your elbows to pull" to "Keep the same slight bend and go lighter.",
            "Leaning back" to "Stand tall with your midsection tight.",
        ),
        breathing = "Out as you open, in as you return.",
    ),
)

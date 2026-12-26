package com.boohat.app.data.guides

import com.boohat.app.data.ExerciseGuide

internal val chestGuides: Map<String, ExerciseGuide> = mapOf(
    "Bench Press (Barbell)" to guide(
        setUp = "Set the rack's safety bars just below chest height, or ask someone to spot you. Lie with your eyes under the bar, feet flat, and hands a little wider than your shoulders.",
        steps = listOf(
            "Squeeze your shoulder blades together and keep them on the bench.",
            "Lift the bar out and hold it over your shoulders with straight arms.",
            "Lower it to the middle of your chest, with your elbows angled slightly in.",
            "Press it back up until it's over your shoulders again.",
        ),
        mistakes = listOf(
            "Bouncing the bar off your chest" to "Lower it under control and touch lightly.",
            "Elbows flared straight out" to "Tuck them to roughly halfway between your sides and your shoulders.",
            "Hips lifting off the bench" to "Keep your feet planted, and use less weight if you need to.",
        ),
        breathing = "In on the way down, out as you press up.",
    ),
    "Incline Bench Press (Barbell)" to guide(
        setUp = "Set the bench to about 30 degrees and the safety bars just below chest height. Sit back with your feet flat, and take the bar a little wider than your shoulders.",
        steps = listOf(
            "Squeeze your shoulder blades together against the bench.",
            "Lift the bar out and hold it over your shoulders.",
            "Lower it to your upper chest under control.",
            "Press it up until your arms are straight.",
        ),
        mistakes = listOf(
            "Bench set too steep" to "Keep it around 30 degrees, or your shoulders take over.",
            "Lowering the bar too far down your chest" to "Aim just below your collarbones.",
        ),
        breathing = "In on the way down, out as you press up.",
    ),
    "Bench Press (Dumbbell)" to guide(
        setUp = "Sit on a flat bench with the dumbbells on your thighs. Lie back and bring them to the sides of your chest, with your feet flat on the floor.",
        steps = listOf(
            "Squeeze your shoulder blades together.",
            "Press the dumbbells up until your arms are straight over your shoulders.",
            "Lower them to the sides of your chest, with your elbows angled slightly in.",
            "Pause for a moment, then press again.",
        ),
        mistakes = listOf(
            "Dumbbells drifting apart" to "Keep your wrists stacked over your elbows.",
            "Dropping quickly into the bottom" to "Take about two seconds to lower them.",
        ),
        breathing = "In on the way down, out as you press up.",
    ),
    "Incline Bench Press (Dumbbell)" to guide(
        setUp = "Set the bench to about 30 degrees. Sit with the dumbbells on your thighs, then lean back and bring them up to your shoulders.",
        steps = listOf(
            "Squeeze your shoulder blades together against the bench.",
            "Press the dumbbells up until they're over your shoulders.",
            "Lower them slowly to the sides of your upper chest.",
            "Pause for a moment, then press again.",
        ),
        mistakes = listOf(
            "Lower back arching hard" to "Keep your hips on the seat and your feet flat.",
            "Wrists bending back" to "Hold the handles straight above your forearms.",
        ),
        breathing = "In on the way down, out as you press up.",
    ),
    "Chest Fly (Dumbbell)" to guide(
        setUp = "Lie on a flat bench with light dumbbells held over your chest, palms facing each other. Keep your feet flat and a slight bend in your elbows.",
        steps = listOf(
            "Squeeze your shoulder blades together.",
            "Open your arms out to the sides in a wide arc.",
            "Stop when you feel a stretch, with your hands about level with your chest.",
            "Bring your arms back together along the same arc, as if hugging a barrel.",
        ),
        mistakes = listOf(
            "Going too heavy" to "Pick a weight you can control all the way down.",
            "Turning it into a press" to "Keep the same slight elbow bend from start to finish.",
        ),
        breathing = "In as you open, out as you close.",
    ),
    "Cable Crossover" to guide(
        setUp = "Set both pulleys high and take a handle in each hand. Step forward into a small split stance and lean slightly from your hips.",
        steps = listOf(
            "Start with your arms open and your elbows slightly bent.",
            "Sweep your hands down and together in front of your hips.",
            "Squeeze your chest for a moment.",
            "Let your arms open slowly until you feel a stretch.",
        ),
        mistakes = listOf(
            "Pushing with your arms" to "Keep your elbows at the same slight bend throughout.",
            "Rocking your body" to "Use less weight and keep your stance steady.",
        ),
        breathing = "Out as you bring your hands together, in as you open.",
    ),
    "Chest Press (Machine)" to guide(
        setUp = "Adjust the seat so the handles are level with the middle of your chest. Sit with your back against the pad and your feet flat.",
        steps = listOf(
            "Take the handles and pull your shoulder blades back.",
            "Press forward until your arms are almost straight.",
            "Come back slowly until your hands are near your chest.",
        ),
        mistakes = listOf(
            "Shoulders rolling forward" to "Keep them back against the pad as you press.",
            "Letting the weights slam" to "Stop just before the stack touches down.",
        ),
        breathing = "Out as you press, in as you come back.",
    ),
    "Push-up" to guide(
        setUp = "Place your hands on the floor a little wider than your shoulders. Step your feet back until your body is straight from head to heels.",
        steps = listOf(
            "Tighten your midsection and glutes.",
            "Bend your elbows and lower your chest towards the floor. Keep your elbows angled back, not straight out to the sides.",
            "Stop just above the floor, or as low as you can with a straight body.",
            "Push the floor away until your arms are straight.",
        ),
        mistakes = listOf(
            "Hips sagging or sticking up" to "Squeeze your glutes and keep your body in one line.",
            "Too hard to keep good form" to "Put your hands on a bench or drop to your knees.",
        ),
        breathing = "In on the way down, out as you push up.",
    ),
    "Dip" to guide(
        setUp = "Take hold of the parallel bars and lift yourself up with straight arms. Bend your knees if your feet would touch the floor.",
        steps = listOf(
            "Lean your chest slightly forward and keep your shoulders down.",
            "Bend your elbows and lower yourself under control.",
            "Stop when your upper arms are about level with the floor.",
            "Push down on the bars until your arms are straight.",
        ),
        mistakes = listOf(
            "Going so low that your shoulders ache" to "Stop when your upper arms are level.",
            "Shoulders shrugging up to your ears" to "Push them down before every rep.",
            "Too hard to control" to "Use an assisted dip machine or a band.",
        ),
        breathing = "In on the way down, out as you push up.",
    ),
    "Decline Bench Press (Barbell)" to guide(
        setUp = "Hook your legs under the pads before you lie back. Have someone spot you or use safety bars, and take the bar a little wider than your shoulders.",
        steps = listOf(
            "Squeeze your shoulder blades together.",
            "Lift the bar out and hold it over your shoulders.",
            "Lower it to your lower chest under control.",
            "Press it back up until your arms are straight.",
        ),
        mistakes = listOf(
            "Lowering the bar towards your neck" to "Aim for the bottom of your chest.",
            "Pressing alone without safety bars" to "Ask for a spotter: this one is hard to get out of.",
        ),
        breathing = "In on the way down, out as you press up.",
    ),
    "Smith Machine Bench Press" to guide(
        setUp = "Place a flat bench so the bar comes down to the middle of your chest. Set the safety stops just below that height.",
        steps = listOf(
            "Take the bar a little wider than your shoulders and turn it to unlock.",
            "Lower it to the middle of your chest under control.",
            "Press it up until your arms are straight.",
            "Turn the bar to lock it when you finish the set.",
        ),
        mistakes = listOf(
            "Bench in the wrong place" to "Test the path with an empty bar and move the bench if needed.",
            "Forgetting the safety stops" to "Set them before you add any weight.",
        ),
        breathing = "In on the way down, out as you press up.",
    ),
    "Floor Press (Dumbbell)" to guide(
        setUp = "Lie on the floor with your knees bent and your feet flat. Bring the dumbbells to the sides of your chest, with your upper arms on the floor.",
        steps = listOf(
            "Tighten your midsection and pull your shoulder blades together.",
            "Press the dumbbells up until your arms are straight.",
            "Lower them slowly until your upper arms rest on the floor.",
            "Pause for a moment, then press again.",
        ),
        mistakes = listOf(
            "Elbows hitting the floor hard" to "Slow down before your arms touch.",
            "Forearms tipping in or out" to "Keep your wrists over your elbows.",
        ),
        breathing = "In on the way down, out as you press up.",
    ),
    "Incline Chest Fly (Dumbbell)" to guide(
        setUp = "Set the bench to about 30 degrees. Lie back with light dumbbells over your upper chest, palms facing each other.",
        steps = listOf(
            "Squeeze your shoulder blades together and bend your elbows slightly.",
            "Open your arms out to the sides in a wide arc.",
            "Stop when you feel a stretch across your chest.",
            "Bring your arms back together along the same arc.",
        ),
        mistakes = listOf(
            "Lowering too far" to "Stop when your hands are about level with your chest.",
            "Bending your elbows more and more" to "Use less weight and keep the bend the same.",
        ),
        breathing = "In as you open, out as you close.",
    ),
    "Cable Fly" to guide(
        setUp = "Set both pulleys at chest height and take a handle in each hand. Step forward so the cables are tight, with one foot in front.",
        steps = listOf(
            "Start with your arms open and your elbows slightly bent.",
            "Bring your hands together in front of your chest.",
            "Squeeze for a moment.",
            "Open your arms slowly until you feel a stretch.",
        ),
        mistakes = listOf(
            "Shoulders rolling forward" to "Keep your chest up and your shoulder blades back.",
            "Letting the cables yank your arms back" to "Take about two seconds to open.",
        ),
        breathing = "Out as you bring your hands together, in as you open.",
    ),
    "Pec Deck (Machine)" to guide(
        setUp = "Adjust the seat so the handles are at chest height. Sit with your back flat against the pad and your feet on the floor.",
        steps = listOf(
            "Take the handles with a slight bend in your elbows.",
            "Bring your hands together in front of your chest.",
            "Squeeze for a moment.",
            "Open slowly until you feel a gentle stretch.",
        ),
        mistakes = listOf(
            "Back coming off the pad" to "Use less weight and keep your chest up.",
            "Opening too far" to "Set the machine so your hands stop about level with your chest.",
        ),
        breathing = "Out as you close, in as you open.",
    ),
    "Decline Push-up" to guide(
        setUp = "Put your feet on a bench or box and your hands on the floor, a little wider than your shoulders. Keep your body straight from head to heels.",
        steps = listOf(
            "Tighten your midsection and glutes.",
            "Bend your elbows and lower your chest towards the floor.",
            "Stop just above the floor, or as low as you can with a straight body.",
            "Push the floor away until your arms are straight.",
        ),
        mistakes = listOf(
            "Hips sagging" to "Squeeze your glutes and keep your body in one line.",
            "Too hard to control" to "Use a lower step, or do normal push-ups.",
        ),
        breathing = "In on the way down, out as you push up.",
    ),
    "Pullover (Dumbbell)" to guide(
        setUp = "Lie on a flat bench with your head near the end. Hold one dumbbell with both hands under its top weight, over your chest with your arms nearly straight.",
        steps = listOf(
            "Tighten your midsection and keep your ribs down.",
            "Lower the dumbbell back behind your head in an arc.",
            "Stop when you feel a stretch, with your arms about level with your body.",
            "Pull it back over your chest along the same arc.",
        ),
        mistakes = listOf(
            "Bending your elbows more and more" to "Keep the same slight bend from start to finish.",
            "Lower back arching" to "Don't reach as far back, and use less weight.",
        ),
        breathing = "In as you lower, out as you pull it back over.",
    ),
)

package com.boohat.app.data.guides

import com.boohat.app.data.ExerciseGuide

internal val legsGuides: Map<String, ExerciseGuide> = mapOf(
    "Back Squat (Barbell)" to guide(
        setUp = "Set the rack's safety bars just below your lowest position. Rest the bar on your upper back, not your neck. Stand with your feet about shoulder-width apart and your toes slightly out.",
        steps = listOf(
            "Breathe in and tighten your midsection.",
            "Bend your hips and knees together, and lower under control.",
            "Go down until your thighs are about level, or as low as you can with a steady back.",
            "Push through your whole foot to stand up.",
        ),
        mistakes = listOf(
            "Heels lifting" to "Keep your weight over the middle of your foot.",
            "Knees falling inward" to "Push them out in line with your toes.",
            "Back rounding at the bottom" to "Use less weight and don't go as low.",
        ),
        breathing = "In before you go down, out as you pass the hardest part on the way up.",
    ),
    "Front Squat (Barbell)" to guide(
        setUp = "Set the rack's safety bars just below your lowest position. Rest the bar on the front of your shoulders with your elbows high, and stand with your feet about shoulder-width apart.",
        steps = listOf(
            "Breathe in and tighten your midsection.",
            "Bend your knees and sit straight down, keeping your chest up.",
            "Go down until your thighs are about level, or as low as you can stay upright.",
            "Push through your whole foot to stand up.",
        ),
        mistakes = listOf(
            "Elbows dropping" to "Keep them pointing forward so the bar can't roll.",
            "Heels lifting" to "Go less deep, or put small plates under your heels.",
        ),
        breathing = "In before you go down, out as you pass the hardest part on the way up.",
    ),
    "Goblet Squat" to guide(
        setUp = "Hold one dumbbell upright against your chest with both hands. Stand with your feet about shoulder-width apart and your toes slightly out.",
        steps = listOf(
            "Tighten your midsection and keep your chest up.",
            "Sit down between your hips, with your elbows inside your knees.",
            "Go down until your thighs are about level, or lower if you can stay upright.",
            "Push through your whole foot to stand up.",
        ),
        mistakes = listOf(
            "Dumbbell drifting away" to "Keep it touching your chest.",
            "Knees falling inward" to "Push them out in line with your toes.",
        ),
        breathing = "In on the way down, out as you stand up.",
    ),
    "Leg Press" to guide(
        setUp = "Sit with your back and hips flat against the pads. Put your feet about shoulder-width apart in the middle of the platform.",
        steps = listOf(
            "Push the platform up and release the safety handles.",
            "Bend your knees and lower the platform under control.",
            "Stop before your hips start to lift off the seat.",
            "Push back up until your legs are almost straight.",
        ),
        mistakes = listOf(
            "Locking your knees hard" to "Keep a slight bend at the top.",
            "Lower back curling off the pad" to "Don't go as deep.",
        ),
        breathing = "In as you lower, out as you push.",
    ),
    "Romanian Deadlift" to guide(
        setUp = "Stand tall holding the bar in front of your thighs, with your feet hip-width apart and your knees slightly bent.",
        steps = listOf(
            "Push your hips straight back and let the bar slide down your legs.",
            "Keep your back flat and your knees at the same slight bend.",
            "Stop when you feel a stretch in the backs of your legs, usually around mid-shin.",
            "Squeeze your glutes and stand up.",
        ),
        mistakes = listOf(
            "Turning it into a squat" to "Move your hips back, not down.",
            "Back rounding to reach lower" to "Stop at the stretch, however high that is.",
        ),
        breathing = "In on the way down, out as you stand up.",
    ),
    "Walking Lunge (Dumbbell)" to guide(
        setUp = "Stand tall with a dumbbell in each hand and a clear path in front of you.",
        steps = listOf(
            "Take a long step forward.",
            "Lower your back knee until it's just above the floor.",
            "Push through your front foot to stand up.",
            "Step straight into the next lunge with your other leg.",
        ),
        mistakes = listOf(
            "Front knee falling inward" to "Keep it in line with your toes.",
            "Steps too short" to "Step far enough that your front heel stays down.",
        ),
        breathing = "In as you lower, out as you stand up.",
    ),
    "Bulgarian Split Squat" to guide(
        setUp = "Stand about a long step in front of a bench. Rest the top of your back foot on it.",
        steps = listOf(
            "Tighten your midsection and keep most of your weight on your front foot.",
            "Lower straight down until your front thigh is about level.",
            "Push through your front foot to stand up.",
            "Finish the set, then change legs.",
        ),
        mistakes = listOf(
            "Front heel lifting" to "Move your front foot a little farther forward.",
            "Losing your balance" to "Practise without weight first, or hold something steady.",
        ),
        breathing = "In on the way down, out as you stand up.",
    ),
    "Leg Extension" to guide(
        setUp = "Adjust the seat so your knees line up with the machine's pivot. The roller should rest just above your feet.",
        steps = listOf(
            "Sit back and hold the handles.",
            "Straighten your legs until they're almost level.",
            "Squeeze your thighs for a moment.",
            "Lower slowly.",
        ),
        mistakes = listOf(
            "Kicking the weight up" to "Use less weight and lift smoothly.",
            "Hips lifting off the seat" to "Hold the handles and stay down.",
        ),
        breathing = "Out as you lift, in as you lower.",
    ),
    "Leg Curl" to guide(
        setUp = "Lie face down with your knees just past the edge of the pad. The roller should rest just above your heels.",
        steps = listOf(
            "Hold the handles and keep your hips on the pad.",
            "Curl your heels towards your glutes.",
            "Squeeze for a moment.",
            "Lower slowly until your legs are almost straight.",
        ),
        mistakes = listOf(
            "Hips lifting off the pad" to "Use less weight and press them down.",
            "Letting the weight drop" to "Take about two seconds to lower.",
        ),
        breathing = "Out as you curl, in as you lower.",
    ),
    "Hip Thrust" to guide(
        setUp = "Sit on the floor with your upper back against a bench. Roll a padded bar over your hips and plant your feet about shoulder-width apart.",
        steps = listOf(
            "Tuck your chin and tighten your midsection.",
            "Push through your heels and lift your hips until your body is level from shoulders to knees.",
            "Squeeze your glutes for a moment.",
            "Lower your hips under control.",
        ),
        mistakes = listOf(
            "Arching your lower back at the top" to "Keep your ribs down and finish with your glutes.",
            "Feet too close or too far" to "Your shins should be upright at the top.",
        ),
        breathing = "In before you lift, out at the top.",
    ),
    "Calf Raise" to guide(
        setUp = "Stand with the balls of your feet on a step and your heels hanging off. Hold something steady for balance, with a dumbbell if you want more weight.",
        steps = listOf(
            "Lower your heels until you feel a stretch.",
            "Push up onto your toes as high as you can.",
            "Hold for a second at the top.",
            "Lower slowly.",
        ),
        mistakes = listOf(
            "Bouncing" to "Pause at the top and the bottom.",
            "Rolling onto the outside of your feet" to "Push through your big toes.",
        ),
        breathing = "Out as you rise, in as you lower.",
    ),
    "Seated Calf Raise" to guide(
        setUp = "Sit with the balls of your feet on the platform and the pad resting just above your knees. Release the safety lever.",
        steps = listOf(
            "Lower your heels until you feel a stretch.",
            "Push up onto your toes as high as you can.",
            "Hold for a second at the top.",
            "Lower slowly.",
        ),
        mistakes = listOf(
            "Short, quick reps" to "Use less weight and go all the way up and down.",
            "Pulling with your arms" to "Rest your hands lightly on the pad.",
        ),
        breathing = "Out as you rise, in as you lower.",
    ),
    "Hack Squat (Machine)" to guide(
        setUp = "Stand with your back flat against the pad and your shoulders under the shoulder pads. Put your feet about shoulder-width apart on the platform.",
        steps = listOf(
            "Push up and release the safety handles.",
            "Bend your knees and lower under control.",
            "Go down until your thighs are about level with the platform, or as low as your hips stay on the pad.",
            "Push through your whole foot to come back up.",
        ),
        mistakes = listOf(
            "Heels lifting" to "Move your feet a little higher on the platform.",
            "Hips coming off the pad" to "Don't go as deep.",
        ),
        breathing = "In on the way down, out as you push up.",
    ),
    "Smith Machine Squat" to guide(
        setUp = "Set the safety stops just below your lowest position. Rest the bar on your upper back and put your feet slightly in front of it, about shoulder-width apart.",
        steps = listOf(
            "Turn the bar to unlock it and tighten your midsection.",
            "Bend your hips and knees, and lower under control.",
            "Go down until your thighs are about level.",
            "Push through your whole foot to stand up. Lock the bar after the set.",
        ),
        mistakes = listOf(
            "Feet too far forward" to "Move them back if your hips slide out from under the bar.",
            "Bar resting on your neck" to "Set it lower, on the muscles of your upper back.",
        ),
        breathing = "In on the way down, out as you stand up.",
    ),
    "Sumo Deadlift (Barbell)" to guide(
        setUp = "Stand with your feet wide, toes pointing out and the bar over the middle of your feet. Take the bar with your hands inside your legs.",
        steps = listOf(
            "Push your knees out, flatten your back and lift your chest.",
            "Tighten your midsection and push the floor apart with your feet.",
            "Stand up tall with the bar close to your legs.",
            "Lower it the same way.",
        ),
        mistakes = listOf(
            "Knees falling inward" to "Push them out in line with your toes.",
            "Hips shooting up first" to "Lift your chest and hips together.",
        ),
        breathing = "Big breath in before you lift, out once you're standing.",
    ),
    "Stiff-Leg Deadlift" to guide(
        setUp = "Stand tall holding the bar in front of your thighs, feet hip-width apart. Keep your legs almost straight, but don't lock your knees.",
        steps = listOf(
            "Bend at your hips and lower the bar close to your legs.",
            "Keep your back flat all the way down.",
            "Stop when you feel a strong stretch in the backs of your legs.",
            "Squeeze your glutes and stand up.",
        ),
        mistakes = listOf(
            "Back rounding to go lower" to "Stop at the stretch and use less weight.",
            "Bar swinging away" to "Keep it close to your legs.",
        ),
        breathing = "In on the way down, out as you stand up.",
    ),
    "Seated Leg Curl (Machine)" to guide(
        setUp = "Adjust the seat so your knees line up with the machine's pivot. Rest your lower legs on the roller and lower the thigh pad until it's snug.",
        steps = listOf(
            "Sit back and hold the handles.",
            "Pull your heels down and under you.",
            "Squeeze for a moment.",
            "Let your legs rise slowly until they're almost straight.",
        ),
        mistakes = listOf(
            "Thighs lifting" to "Tighten the thigh pad and use less weight.",
            "Letting the weight pull you back fast" to "Take about two seconds to return.",
        ),
        breathing = "Out as you curl, in as you return.",
    ),
    "Nordic Curl" to guide(
        setUp = "Kneel on something soft and have someone hold your ankles, or hook them under a fixed pad.",
        steps = listOf(
            "Keep your body straight from knees to head.",
            "Lean forward as slowly as you can.",
            "Catch yourself with your hands when you can't hold it any longer.",
            "Push off the floor lightly and pull yourself back up.",
        ),
        mistakes = listOf(
            "Bending at your hips" to "Squeeze your glutes and keep one straight line.",
            "Too hard to control" to "Use a band, or only lower partway.",
        ),
        breathing = "In as you lower, out as you come up.",
    ),
    "Reverse Lunge (Dumbbell)" to guide(
        setUp = "Stand tall with a dumbbell in each hand and your feet hip-width apart.",
        steps = listOf(
            "Take a long step back with one foot.",
            "Lower your back knee until it's just above the floor.",
            "Push through your front foot to come back to standing.",
            "Do all your reps, or switch legs each time.",
        ),
        mistakes = listOf(
            "Pushing off your back foot" to "Keep your weight on your front foot.",
            "Leaning far forward" to "Keep your chest up and tighten your midsection.",
        ),
        breathing = "In as you lower, out as you stand up.",
    ),
    "Step-up (Dumbbell)" to guide(
        setUp = "Stand in front of a sturdy box or bench that's about knee height or lower. Hold a dumbbell in each hand.",
        steps = listOf(
            "Put your whole foot on the box.",
            "Lean slightly forward and push through that foot to stand up on it.",
            "Bring your other foot up beside it.",
            "Step back down slowly with the same leg.",
        ),
        mistakes = listOf(
            "Pushing off the floor with your back foot" to "Let your front leg do the work.",
            "Box too high" to "Your hip shouldn't be lower than your knee at the start.",
        ),
        breathing = "Out as you step up, in as you step down.",
    ),
    "Glute Bridge" to guide(
        setUp = "Lie on your back with your knees bent, your feet flat and hip-width apart, and your arms at your sides.",
        steps = listOf(
            "Tighten your midsection.",
            "Push through your heels and lift your hips until your body is straight from shoulders to knees.",
            "Squeeze your glutes for a moment.",
            "Lower slowly.",
        ),
        mistakes = listOf(
            "Arching your lower back" to "Keep your ribs down and lift with your glutes.",
            "Feeling it mostly in the backs of your thighs" to "Bring your feet a little closer.",
        ),
        breathing = "Out as you lift, in as you lower.",
    ),
    "Glute Kickback (Cable)" to guide(
        setUp = "Set a cable at the lowest setting and attach the strap to your ankle. Face the machine, hold the frame and lean slightly forward.",
        steps = listOf(
            "Tighten your midsection and bend your standing knee slightly.",
            "Push your leg straight back.",
            "Squeeze your glute for a moment.",
            "Return slowly. Finish the set, then change legs.",
        ),
        mistakes = listOf(
            "Arching your back to go higher" to "Stop when your back starts to move.",
            "Swinging your leg" to "Use less weight and pause at the top.",
        ),
        breathing = "Out as you push back, in as you return.",
    ),
    "Hip Abduction (Machine)" to guide(
        setUp = "Sit with your back against the pad and the outsides of your knees against the leg pads. Hold the handles.",
        steps = listOf(
            "Push your knees apart as far as is comfortable.",
            "Hold for a moment.",
            "Bring them back together slowly.",
        ),
        mistakes = listOf(
            "Letting the weights slam" to "Stop just before the stack touches down.",
            "Rocking to get more weight moving" to "Use less weight and sit still.",
        ),
        breathing = "Out as you open, in as you close.",
    ),
    "Bodyweight Squat" to guide(
        setUp = "Stand with your feet about shoulder-width apart and your toes slightly out.",
        steps = listOf(
            "Tighten your midsection and reach your arms forward for balance.",
            "Bend your hips and knees together, and lower under control.",
            "Go down until your thighs are about level, or as low as is comfortable.",
            "Push through your whole foot to stand up.",
        ),
        mistakes = listOf(
            "Heels lifting" to "Keep your weight over the middle of your foot.",
            "Knees falling inward" to "Push them out in line with your toes.",
        ),
        breathing = "In on the way down, out as you stand up.",
    ),
    "Box Squat (Barbell)" to guide(
        setUp = "Put a sturdy box behind you in the rack, about knee height, and set the safety bars. Rest the bar on your upper back and stand with your feet a little wider than your shoulders.",
        steps = listOf(
            "Breathe in and tighten your midsection.",
            "Push your hips back and lower until you sit on the box.",
            "Pause for a moment and stay tight.",
            "Push through your whole foot to stand up.",
        ),
        mistakes = listOf(
            "Dropping onto the box" to "Lower slowly and touch it gently.",
            "Relaxing or rocking on the box" to "Keep your midsection tight and your back flat.",
        ),
        breathing = "In before you go down, out as you stand up.",
    ),
    "Single-Leg Romanian Deadlift (Dumbbell)" to guide(
        setUp = "Stand on one leg with that knee slightly bent. Hold the dumbbells in front of your thighs.",
        steps = listOf(
            "Push your hips back and lean forward, letting your free leg rise behind you.",
            "Keep your back flat and your hips level.",
            "Stop when you feel a stretch in the back of your standing leg.",
            "Squeeze your glutes to stand up. Finish the set, then change legs.",
        ),
        mistakes = listOf(
            "Hips opening to the side" to "Point your back foot's toes at the floor.",
            "Losing your balance" to "Hold something steady with one hand.",
        ),
        breathing = "In as you lean forward, out as you stand up.",
    ),
    "Kettlebell Swing" to guide(
        setUp = "Put the kettlebell a little in front of you. Stand with your feet about shoulder-width apart, push your hips back and take the handle with both hands.",
        steps = listOf(
            "Swing the kettlebell back between your legs with a flat back.",
            "Snap your hips forward to stand up tall.",
            "Let the kettlebell float to about chest height with your arms relaxed.",
            "Let it fall, and push your hips back to catch the next rep.",
        ),
        mistakes = listOf(
            "Lifting with your arms" to "Let your hips do the work.",
            "Squatting instead of hinging" to "Push your hips back and bend your knees only a little.",
            "Back rounding" to "Use a lighter kettlebell and keep your chest up.",
        ),
        breathing = "In as it swings back, a sharp breath out as you stand.",
    ),
    "Cable Pull-Through" to guide(
        setUp = "Set a cable at the lowest setting with a rope. Face away, hold the rope between your legs and step forward until the cable is tight.",
        steps = listOf(
            "Push your hips back and let your hands go back between your legs.",
            "Keep your back flat and your knees slightly bent.",
            "Squeeze your glutes to stand up tall.",
            "Push your hips back again slowly.",
        ),
        mistakes = listOf(
            "Pulling with your arms" to "Keep them straight and let your hips move the weight.",
            "Leaning back at the top" to "Stop when you're standing tall.",
        ),
        breathing = "In as you bend, out as you stand up.",
    ),
    "Leg Press Calf Raise" to guide(
        setUp = "Sit in the leg press with the balls of your feet on the bottom edge of the platform. Push it up until your legs are almost straight, and keep the safety stops in place.",
        steps = listOf(
            "Let your toes come back towards you until you feel a stretch.",
            "Push the platform away with the balls of your feet.",
            "Hold for a second at the top.",
            "Return slowly.",
        ),
        mistakes = listOf(
            "Feet slipping" to "Wear shoes that grip and keep the balls of your feet well on the platform.",
            "Locking your knees hard" to "Keep a slight bend.",
        ),
        breathing = "Out as you push, in as you return.",
    ),
    "Hip Adduction (Machine)" to guide(
        setUp = "Sit with your back against the pad and the insides of your knees against the leg pads. Start with your legs only as wide as is comfortable.",
        steps = listOf(
            "Hold the handles and sit tall.",
            "Squeeze your knees together.",
            "Hold for a moment.",
            "Open slowly.",
        ),
        mistakes = listOf(
            "Starting too wide" to "Set the machine so you feel only a gentle stretch.",
            "Letting the weights slam" to "Take about two seconds to open.",
        ),
        breathing = "Out as you squeeze, in as you open.",
    ),
)

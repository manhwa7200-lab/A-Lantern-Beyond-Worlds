## Chapter 1 - opening: night in the bedroom, then the morning plan.

label ch01_intro:
    scene black
    "{i}Chapter 1 - Operation: Feel Alive Again{/i}"

    scene bg bedroom with fade
    "Tuesday night. 11:40 PM."
    "Sara is 37, and lies in a bed built for two."
    "The other half of it is cold. It has been for a long time."

    show sara sad
    with dissolve
    sara "Eleven years of marriage, and my husband's idea of romance is lending me his phone charger."
    "From the other side of the bed: a snore. It has a rhythm section."
    sara "...Okay. That's it. Enough."

    "Her phone buzzes, lighting up the ceiling."
    daughter "{i}Mom did you eat?? Also don't forget Dad's birthday card. Love you!!{/i}"
    show sara blush
    sara "My daughter is eighteen and she runs my life better than I do."
    sara "Tomorrow I am doing something about this. Something. Anything."

    jump ch01_morning

label ch01_morning:
    scene bg doorstep with fade
    show sara neutral at center
    with dissolve
    "Wednesday morning."
    sara "Hair: done. Cardigan: flattering. Plan: terrifying."
    jump ch01_choose

label ch01_choose:
    show sara neutral at center
    menu:
        "Who does Sara try her luck with?"

        "The neighbor, Mark" if not tried_mark:
            jump ch01_mark

        "The postman, Leo" if not tried_leo:
            jump ch01_leo

        "Someone from her past... Daniel" if tried_mark and tried_leo:
            jump ch01_daniel

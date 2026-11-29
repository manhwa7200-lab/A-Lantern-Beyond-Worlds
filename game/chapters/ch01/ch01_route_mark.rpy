## Route: the neighbor. Fails, and Mark ends up with his wife.

label ch01_mark:
    $ tried_mark = True
    scene bg yard with fade
    show sara smile at left
    show mark at right
    with dissolve

    "Mark from next door. Fit, forty-something, holding a very sad watering can."
    sara "Morning, Mark. You look... tense."
    mark "Sara! Perfect timing. Can I ask a woman's opinion?"
    show sara blush
    sara "Anything."
    "She leans on the fence in what she hopes is a mysterious pose."
    mark "Our anniversary is Friday. Elena says she wants 'nothing'. Does 'nothing' mean nothing?"
    "The pose collapses."

    menu:
        "How does Sara answer?"

        "Flirt: 'Maybe she wants a man who just knows...'":
            show sara smile
            sara "Maybe she wants a man who notices things. Without being told."
            show mark at right
            mark "That's it! Paying attention! You're a genius!"
            "He heard 'pay attention to your wife.' Not the hint she meant."

        "Give honest advice: 'Plan something, don't ask.'":
            show sara neutral
            sara "Don't ask her. Plan something small, and just do it."
            mark "Dinner. Candles. Her favorite song. Sara, you're an angel."
            "At least somebody got something out of this."

    elena "{i}(from the house){/i} Mark! Why is there a ladder in the bedroom?!"
    mark "Coming, love! I have a plan!"
    hide mark with moveoutright
    show sara sad
    sara "Another man, fixed. And me? Still extremely alone."
    $ fails += 1
    jump ch01_morning_return

label ch01_morning_return:
    scene bg doorstep with fade
    jump ch01_choose

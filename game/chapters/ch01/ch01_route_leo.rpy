## Route: the postman. Fails, and Leo ends up with his girlfriend.

label ch01_leo:
    $ tried_leo = True
    scene bg doorstep with fade
    show sara smile at left
    show leo at right
    with dissolve

    "Leo the postman. Twenty-eight, always on time, and sweating more than the weather allows."
    sara "Special delivery for me, Leo?"
    leo "N-no, ma'am. I mean, yes. I mean... I have a small speech. Can I practice on you?"
    show sara blush
    sara "A speech. For me?"
    leo "For Mia. My girlfriend. I'm proposing tonight!"
    "The cardigan wilts a little."

    menu:
        "How does Sara react?"

        "Pretend it was never a flirt":
            show sara smile
            sara "Oh! Of course! Go on, I'm listening."
            leo "'Mia, you are the best address I ever found.'"
            sara "...That is terrible. Keep going. I love it."

        "Fix his speech":
            show sara neutral
            sara "Cut the address joke. Say what you actually feel."
            leo "'Mia, I want every day with you.'"
            "Sara has to look away. That was good."

    leo "Thank you, Sara! Mia is going to cry! I'm going to cry!"
    hide leo with moveoutright
    show sara sad
    sara "Once again I solve a man's problem and get nothing but a sunburn."
    $ fails += 1
    jump ch01_morning_return

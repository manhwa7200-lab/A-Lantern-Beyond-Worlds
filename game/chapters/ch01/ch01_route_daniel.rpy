## Route: Daniel (old flame). The ONLY route where Sara can actually cheat.
## Setting cheated = True is what will change every chapter after this one.

label ch01_daniel:
    scene bg cafe with fade
    show sara blush at left
    show daniel at right
    with dissolve

    "A familiar voice. A familiar smile. A very unfamiliar flutter in her chest."
    daniel "Sara? Sara from college?"
    sara "Daniel! I... what are you doing in town?"
    daniel "Visiting for a week. And I think the universe just did me a favor."
    "He looks at her like she's the only person in the room. It has been a very long time since someone did that."
    daniel "I never forgot you, you know."
    sara "{i}(Eleven years. Eleven years of phone chargers.){/i}"

    menu:
        "What does Sara do?"

        "Tell him this is a mistake":
            show sara sad
            sara "Daniel... I can't. I'm married."
            daniel "I know. I just had to say it once."
            "He smiles, a little sad, and lets her go."
            jump ch01_end_loyal

        "Take his hand":
            $ cheated = True
            show sara smile
            sara "...Just for a little while."
            "Neither of them says anything. Then the light changes."
            jump ch01_end_cheat

label ch01_end_loyal:
    scene black with fade
    "Sara walks home. Alone, but still married. For now."
    "{b}Prototype ends here.{/b}"
    "(In the full game this path continues as the 'failed' timeline.)"
    return

label ch01_end_cheat:
    scene black with fade
    "The door closes. The cafe goes quiet."
    "The next morning, Sara looks in the mirror, and nothing looks different. Everything is different."
    "{b}Prototype ends here.{/b}"
    "(The flag 'cheated' is now True. In the full game every later chapter reads it.)"
    return

## Basic game settings. The GUI, screens and menus come from the Ren'Py
## template that the build script copies in (see tools/ci/assemble_project.sh).

define config.name = _("Desperate Cheats")
define gui.show_name = True
define config.version = "0.1.0"
define gui.about = _("Prototype build. Placeholder art.")
define build.name = "DesperateCheats"

define config.has_sound = True
define config.has_music = True
define config.has_voice = False

define config.enter_transition = dissolve
define config.exit_transition = dissolve
define config.after_load_transition = None
define config.end_game_transition = None

define config.window = "auto"
define config.window_show_transition = Dissolve(.2)
define config.window_hide_transition = Dissolve(.2)

default preferences.text_cps = 0
default preferences.afm_time = 15

define config.save_directory = "DesperateCheats-1"

init python:
    build.classify('**~', None)
    build.classify('**.bak', None)
    build.classify('**/.**', None)
    build.classify('**/#**', None)
    build.classify('**/thumbs.db', None)
    build.classify('**/.gitkeep', None)

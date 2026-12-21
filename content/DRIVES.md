# Drive scripts ("Drive along" / "Kør med" / "Kör med" / "Ajotilanteet" / "Mitfahren")

A drive is a short trip seen from the driver's seat, drawn in code (`ui/drive/DriveRenderer.kt`). It stops where something happens and asks questions that already exist in the country's bank. No video and no pictures: a drive is a script.

One file per drive: `content/<cc>/drives/<nn>_<name>.md`. `tools/build_content.py <cc>` reads them all, checks them and writes them into `bank.json` under `"drives"`.

## Header

```
# comment lines start with #
ID: town                            unique per country; the app id becomes <cc>-drive-<ID>
T: Ind gennem byen || Into town     title, one part per language of the country, in the order of country.json
D: ... || ...                       one-line description, same languages
W: day | dusk | snow | night | rain | fog   light and weather (night: dark sky, headlights, lit windows; rain: streaks,
                                    wipers, spray; fog: grey haze that hides things beyond about 95 m)
L: 1180                             length in metres
```

## Events

Every event is `@<s> ...`, where `s` is the distance in metres from the start. Sideways positions `x` are in metres from the centre line: positive = right. Our lane centre is `+1.6` in town, `+1.75` on a country road, `+5.4` in the right lane of a two-lane motorway and `+4.8` in the outer lane of a two-lane town street (`road town lanes=2`, inner lane `+1.6`).

| Event | Meaning |
|---|---|
| `road town\|rural\|motorway [lanes=1\|2] [centre=dashed\|solid\|none] [cycle=yes] [merge=yes]` | The road from here on. A road at `@0` is required. `cycle=yes`: a cycle track beside the pavement (town). `merge=yes` (motorway): an acceleration lane on our right, which narrows away over the last 70 m before the next `road`. |
| `curve <degrees> <length>` | The road turns (positive = right) evenly over `length` metres. |
| `speed <kmh>` | Our speed from here on. The car slows down in time for a lower speed ahead. |
| `stop <seconds>` | Our car stops here for that long (the driver's position; the front bumper is 2.3 m further). |
| `steer <x> [len=30]` | Move sideways to `x` over `len` metres (`len=0` = jump). |
| `cut <toS>` | Fade and jump ahead to `toS` (to skip a boring stretch). |
| `sign left\|right CODE[,CODE] [x=]` | A sign post. Codes are this country's sign codes (`files/signs/<cc>/<CODE>.png`); several codes are stacked. |
| `crossing` | A zebra crossing. |
| `junction both\|left\|right [give=us\|them\|stop\|none] [tram=yes]` | A side road (or two). `give=us`: shark's teeth on our road; `them`: on the side road; `stop`: a stop line on our road. `tram=yes`: a double tram track along the side road (trams from the right run at `s+1.7`, from the left at `s-1.7`). |
| `lights [left\|right] trigger=<s> <state>@<sec> ...` | Traffic lights with a stop line here. States: `red`, `red_amber`, `green`, `amber`, `off`; times are seconds after our car passes `trigger` (negative = before; the first phase is the state until then). A junction within 15 m after the lights also gets a second signal on its far side. |
| `rail trigger=<s> down=<sec> up=<sec> [nobarriers]` | A level crossing: lights flash and barriers come down `down` s after we pass `trigger`, and go up `up` s after (they take 4 s to move). |
| `beam high\|low` | Night only (`W: night`): main or dipped beam from here on. Main beam lights about 210 m, dipped beam about 85 m; a town street is lit anyway (about 150 m). |
| `works to=<s> side=right\|left [taper=20]` | Road works from here to `to`: cones narrow the road on that side over `taper` m (and open it again over half that), a closed area behind them and a red-and-white board with a flashing lamp. Our car must `steer` round it; the checks fail if it drives into the closed area. |
| `tunnel to=<s>` | A tunnel from here to `to`: a portal in a hill, tiled walls, a lit ceiling, an SOS panel every 150 m. Rain and snow stop inside. Put tunnel signs on the wall with `x=` (for example `x=10.5` on a motorway). |
| `tramway to=<s> x=<x>` | Tram rails and an overhead wire along the road at `x`, from here to `to`. |
| `roundabout [r=10] [arms=both\|left\|right\|none]` | A roundabout centred here, island radius `r`, ring 7 m wide; the give-way line is at `s-(r+7)`. Our car cannot turn, so a roundabout is an approach scene: it must sit inside a `cut` with cut start `<= s-r-1` and cut end `>= s+r+7`. Circulating cars drive anticlockwise on radius about `r+3.5` (a path of points). |
| `ask <qid> [<qid> ...]` | A stop: the drive pauses here and asks these questions, ids without the country prefix (`rw-01`, `sign-E55`). |

### Actors

```
@<trigger> <kind> [colour=N] [blink=left|right] [face=back|front|left|right] [always] : x,s | <n>s x,s | <n>s~ x,s | wait <n>s
```

- Kinds: `car van bus truck tractor ambulance bike pedestrian child ball moose deer reindeer train tram`.
- Flags: `reflector` (a pedestrian's reflector: a bright dot in our headlights, seen much farther than the person), `beacon` (a flashing amber roof light, for works vehicles and snowploughs).
- Long vehicles (bus, truck, tram) are drawn with their side wall, so a lorry beside us or a tram at a stop is seen along its whole length.
- The actor starts at the first `x,s` when our car passes `trigger`. With `always`, it already stands there before that (parked cars, someone waiting).
- Each step moves it to the next point in `n` seconds, `~` = eases in and out (brake lights in the second half), `wait` = stands still (brakes held).
- An actor without steps is parked: no brake lights. Indicators (`blink`) are lit while it waits, and for 4.5 s after it moves off; at a stop they are always drawn lit, so they show in the still frame.
- Facing follows the direction of movement; `face` sets it while standing still.

## Checks

`build_content.py` refuses: unknown sign codes or question ids, positions outside `[0, L]`, an `ask` inside a `cut`, a drive without a road at `@0` or without any `ask`, and duplicate ids.

`build_content.py` also refuses a `roundabout` that is not skipped by a `cut` as above, and `beam` in a drive that is not `W: night`.

`BundledDrivesTest` (unit test) then drives every drive in 0.05 s steps and fails if our car touches any actor, crosses a stop line on red or red+amber, drives within 4 m of a rail while a barrier is not up, or drives into road works. It also checks that every stop is reached, in order. It writes `composeApp/build/drive-report.txt`: for each stop, the time, our speed, every actor in view (with its distance `z`), the lights and the barriers. Use the report to time a scene. The test reads `bank.json` straight from disk, so Gradle cannot see a content-only change: run it with `--rerun`.

```bash
python3 -I tools/build_content.py dk
./gradlew :composeApp:testDebugUnitTest --tests "*BundledDrivesTest*" --rerun
```

Faster while staging: `python3 -I tools/drive_sim.py dk [id]` runs the same timeline and checks in Python (no Gradle) and prints the same per-stop report; it exits 1 on a problem. It is a copy, so the unit test stays the judge.

To see the still frames without a phone: `DriveFramesPreview` (in `iosTest`) draws every stop of a drive into PNG files with the real renderer, on a booted iOS simulator, without starting the app. It does nothing unless `DRIVE_ROOT` (the repo) and `DRIVE_OUT` (a folder) are set; `DRIVE_ONLY` limits it to drive ids containing that text, `DRIVE_TIMES` adds frames at extra seconds (comma-separated).

```bash
./gradlew :composeApp:linkDebugTestIosSimulatorArm64
SIMCTL_CHILD_DRIVE_ROOT=$PWD SIMCTL_CHILD_DRIVE_OUT=/some/folder SIMCTL_CHILD_DRIVE_ONLY=dk-drive-city \
  xcrun simctl spawn booted composeApp/build/bin/iosSimulatorArm64/debugTest/test.kexe --ktest_filter='*DriveFramesPreview*'
```

## Staging tips

- From the driver's seat you see about ±0.54·z metres to the side at distance z. In town, the house fronts stand 8.7 m out (with a cycle track), so a car in a side street can only be seen once it is closer than about 9 m to our road.
- Put the `ask` where the thing to judge is 20–30 m ahead: farther and it is too small on a phone, nearer and it is out of view.
- Stop before a level crossing about 8 m from the barrier, or the train fills the windscreen.
- Questions must match the scene exactly (a T-junction question needs `junction right`, not `both`).
- To ask while standing still: `@s stop 1`, `@s+0.3 ask ...`, `@s+0.6 stop N`. A cue only freezes the film; the stop is what holds the car.
- A side street is hidden by the house fronts until it is close: ask about a crossing tram or car when it is in the opening (about 15 m ahead), not when it is still behind the corner.
- At night, people without a reflector are seen late on dipped beam; that is the point of the scene, but check that the one with a reflector shows.

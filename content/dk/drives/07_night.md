# A country road at night: main beam and dipped beam, being dazzled, a cyclist with lights, a pedestrian in dark
# clothes next to one with a reflector, wild animals, being overtaken, and a lit town street at the end.
ID: night
T: Kørsel i mørke || Driving in the dark
D: En landevej om natten: fjernlys og nærlys, modkørende, en cyklist og fodgængere i lyset. || A country road at night: main and dipped beam, oncoming traffic, a cyclist and pedestrians in the lights.
W: night
L: 1960

@0 road rural
@0 speed 70
@0 beam high

# 1. An empty dark road: main beam on.
@60 ask li-03

# 2. An oncoming car: dip in good time, switch back once it has passed.
@200 car colour=3 face=front : -1.75,627 | 40s -1.75,-253
@353 ask li-04
@356 beam low
@386 ask li-50
@406 beam high

# 3. An oncoming lorry dazzles us.
@520 beam low
@430 truck colour=1 face=front : -1.75,744 | 45s -1.75,-156
@560 ask li-06
@600 beam high

# 4. A cyclist with lights coming towards us: dip, and slow down for the shorter view first.
@650 bike colour=2 face=front : -2.9,908 | 60s -2.9,608
@797 ask li-31 sp-09
@800 beam low
@800 speed 60

# 5. Still on dipped beam: a pedestrian in dark clothes is seen late; one with a reflector far earlier.
@900 pedestrian colour=2 : 4.4,1012 | 60s 4.4,1096
@900 pedestrian colour=7 reflector face=front : -4.6,1120 | 80s -4.6,1008
@990 ask sa-45

# 6. Wild animals: a deer crosses at the edge of the light.
@1150 sign right A26
@1125 ask sign-A26
@1150 speed 50
@1200 deer face=left : 9,1262 | 2s~ 5,1262 | 3s -12,1262
@1290 speed 70
@1300 beam high

# 7. A faster car overtakes us: dip when it draws level.
@1350 car colour=1 : -1.75,1320 | 14s -1.75,1670 | 3s 1.75,1745 | 30s 1.75,2600
@1489 ask li-48
@1491 beam low

# 8. A lit town street: a child runs towards the road.
@1760 speed 50
@1800 road town
@1850 child colour=3 face=left : 5.5,1902 | 1.8s 3.7,1902 | wait 8s | 2s 6,1902
@1876 ask li-44

# A country road at night: high and dipped beams, being dazzled, a cyclist with a front light, a pedestrian in dark
# clothes, a walking group with a lamp, an elk, and a stop sign with no one about.
ID: night
T: Mörkerkörning || Driving in the dark
D: En landsväg i mörker: helljus och halvljus, möten, en cyklist, fotgängare och en älg i ljuset. || A country road in the dark: high and dipped beams, oncoming traffic, a cyclist, pedestrians and an elk in the lights.
W: night
L: 2120

@0 road rural
@0 speed 70
@0 beam high

# 1. An empty dark road: high beams on.
@60 ask li-03

# 2. An oncoming car: dip in time. Dipped beams light a much shorter stretch.
@200 car colour=3 face=front : -1.75,627 | 40s -1.75,-253
@353 ask li-04
@356 beam low
@378 ask li-14
@406 beam high

# 3. An oncoming lorry dazzles us.
@520 beam low
@430 truck colour=1 face=front : -1.75,744 | 45s -1.75,-156
@560 ask li-12
@600 beam high

# 4. A cyclist with a front light coming towards us.
@650 bike colour=2 face=front : -2.9,908 | 60s -2.9,608
@797 ask li-47
@800 beam low
@800 speed 60

# 5. Still on dipped beams: a pedestrian in dark clothes is seen late.
@900 pedestrian colour=2 : 4.4,1012 | 60s 4.4,1096
@990 ask sa-50

# 6. A group walks towards us on the left verge; the leader carries a lamp.
@1060 pedestrian colour=7 reflector face=front : -4.6,1190 | 90s -4.6,1064
@1060 pedestrian colour=1 face=front : -4.6,1193 | 90s -4.6,1067
@1060 pedestrian colour=0 face=front : -4.6,1196 | 90s -4.6,1070
@1060 pedestrian colour=4 reflector face=front : -4.6,1199 | 90s -4.6,1073
@1140 ask vu-27

# 7. Elk country: one crosses at the edge of the light.
@1300 sign right A19
@1275 ask sign-A19
@1300 speed 50
@1350 moose face=left : 10,1428 | 3s~ 5,1428 | 5s -14,1428
@1450 speed 70
@1460 beam high

# 8. A stop sign at night: nobody is coming, but we must still stop.
@1960 junction both give=stop
@1953 sign right B2
@1920 beam low
@1900 speed 40
@1925 ask rw-50
@1952.5 stop 3

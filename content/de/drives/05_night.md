# Germany - a country road at night: main and dipped beams, being dazzled, a pedestrian in dark clothes, a deer in the
# lights, and a stop sign with no one about. Format: content/DRIVES.md
ID: night
T: Nachtfahrt || Driving at night
D: Eine Landstraße bei Nacht: Fernlicht und Abblendlicht, Gegenverkehr, ein Fußgänger in dunkler Kleidung und ein Reh im Scheinwerferlicht. || A country road at night: main and dipped beams, oncoming traffic, a pedestrian in dark clothes and a deer in the headlights.
W: night
L: 2120

@0 road rural
@0 speed 70
@0 beam high

# 1. An empty dark road: main beam on
@60 ask li-35

# 2. An oncoming car: dip in time. Dipped beam lights a much shorter stretch.
@200 car colour=3 face=front : -1.75,627 | 40s -1.75,-253
@353 ask li-05
@356 beam low
@378 ask sp-37
@406 beam high

# 3. An oncoming lorry does not dip
@520 beam low
@430 truck colour=1 face=front : -1.75,744 | 45s -1.75,-156
@560 ask li-06
@600 beam high

# 4. Another oncoming car makes us dip. On dipped beam a pedestrian in dark clothes is seen late.
@700 car colour=4 face=front : -1.75,1000 | 40s -1.75,120
@800 beam low
@900 pedestrian colour=2 : 4.4,1012 | 60s 4.4,1096
@990 ask wi-28

# 5. A deer stands in the lights
@1150 beam high
@1300 sign right 142-10
@1300 speed 50
@1350 deer face=left : 8,1428 | 2s~ 1.5,1428 | wait 9s | 3s -14,1428
@1405 stop 1
@1405.3 ask wi-21
@1405.6 stop 6
@1407 beam low
@1450 speed 70
@1470 beam high

# 6. A stop sign at night: nobody is coming, but we must still stop
@1960 junction both give=stop
@1953 sign right 206
@1920 beam low
@1900 speed 40
@1925 ask rw-08
@1952.5 stop 3

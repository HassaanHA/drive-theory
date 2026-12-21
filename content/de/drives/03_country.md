# Germany - country road, a level crossing with Baken, and onto the Autobahn. Format: content/DRIVES.md
ID: country
T: Landstraße und Autobahn || Country road and motorway
D: Durch den Wald: ein Reh auf der Straße, ein Bahnübergang mit Baken und Schranken und die Auffahrt auf die Autobahn. || Through the forest: a deer on the road, a level crossing with countdown markers and barriers, and joining the motorway.
W: day
L: 2300

@0 road rural
@0 speed 50
@20 ask sign-311 sg-47
@45 sign right 311
@45 speed 80
@120 curve 12 110
@150 car colour=0 : -1.75,420 | 12s -1.75,80

# 1. Deer crossing
@300 sign right 142-10
@275 ask wi-20
@330 curve -9 100
@432 speed 40
@445 deer always face=left : 7,470 | wait 1s | 4s -12,474
@462 stop 1
@462.3 ask wi-40
@462.6 stop 2
@520 speed 70

# 2. A level crossing: countdown markers, then the barriers come down
@560 sign right 156-10
@535 ask ra-12
@640 sign right 159-10
@720 sign right 162-10
@695 ask ra-14 ra-10
@795 sign right 201
@800 rail trigger=760 down=0 up=14
@768 ask ra-06
@770 train colour=1 : 125,800 | 8s -125,800
@787 stop 11
@787.3 ask ra-03
@787.6 stop 4

# 3. Onto the Autobahn from the acceleration lane
@930 cut 1500
@1500 road motorway merge=yes
@1500 steer 9 len=0
@1500 speed 100
@1512 sign right 330.1
@1500 car colour=4 : 5.4,1512 | 3s 5.4,1597 | 3s~ 1.8,1680 | 30s 1.8,2600
@1530 ask mw-04 mw-05
@1580 steer 5.4 len=80
@1700 road motorway
@1700 ask mw-28
@1700 speed 120

# 4. Overtaking a lorry
@1750 truck colour=2 : 5.4,1800 | 60s 5.4,3120
@1838 steer 1.8 len=60
@1900 ask hz-37
@2015 steer 5.4 len=60
@2100 ask mw-30

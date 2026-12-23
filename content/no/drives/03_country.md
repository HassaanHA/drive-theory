# Norway - country road with an elk, a level crossing, and onto the motorway. Format: content/DRIVES.md
ID: country
T: Landeveg og motorveg || Country road and motorway
D: Gjennom skogen: en elg ved vegen, en planovergang med avstandsskilt og bom, og påkjøring til motorvegen. || Through the forest: an elk by the road, a level crossing with countdown markers and barriers, and joining the motorway.
W: day
L: 2300

@0 road rural
@0 speed 50
@20 ask sign-364 sp-07
@45 sign right 364
@45 speed 80
@120 curve 12 110
@150 car colour=0 : -1.75,420 | 12s -1.75,80

# 1. An elk at the roadside, then it crosses
@300 sign right 146.1
@275 ask sign-146.1
@330 curve -9 100
@425 speed 40
@440 ask wi-16
@445 moose always face=left : 7,470 | wait 1s | 4s -12,474
@462 stop 3
@520 speed 70

# 2. A level crossing: countdown markers, then the barriers come down
@560 sign right 134
@535 ask ra-05
@640 sign right 136
@720 sign right 136
@695 ask ra-07 ra-14
@795 sign right 138.1
@800 rail trigger=760 down=0 up=14
@768 ask ra-22
@770 train colour=1 : 125,800 | 8s -125,800
@787 stop 11
@787.3 ask ra-02
@787.6 stop 4

# 3. Onto the motorway from the acceleration lane
@930 cut 1500
@1500 road motorway merge=yes
@1500 steer 9 len=0
@1500 speed 100
@1512 sign right 502
@1500 car colour=4 : 5.4,1512 | 3s 5.4,1597 | 3s~ 1.8,1680 | 30s 1.8,2600
@1530 ask mw-08 rw-15
@1580 steer 5.4 len=80
@1700 road motorway
@1700 ask mw-18
@1700 speed 110

# 4. Overtaking a lorry
@1750 truck colour=2 : 5.4,1800 | 60s 5.4,3120
@1838 steer 1.8 len=60
@1900 ask hz-28
@2015 steer 5.4 len=60
@2100 ask pl-43

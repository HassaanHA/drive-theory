# Sweden - forest road, a level crossing and the motorway. Format: content/DRIVES.md
ID: country
T: Landsväg och motorväg || Country road and motorway
D: Genom skogen: älg vid vägkanten, en plankorsning med bommar och en påfart till motorvägen. || Through the forest: an elk at the roadside, a level crossing with barriers and a slip road onto the motorway.
W: day
L: 2300

@0 road rural
@0 speed 50
@20 ask sign-E6 sp-01
@45 sign right E6
@45 speed 70
@120 curve 12 110
@150 car colour=0 : -1.75,420 | 12s -1.75,80

# 1. An elk at the roadside
@300 sign right A19
@330 curve -9 100
@432 speed 40
@445 ask sa-08 sa-10
@445 moose always face=left : 7,470 | wait 1s | 4s -12,474
@462 stop 3
@520 speed 70

# 2. A level crossing with barriers
@640 ask signr-A35
@660 sign right A35
@795 sign right A39
@800 rail trigger=760 down=0 up=14
@768 ask ra-02
@770 train colour=1 : 125,800 | 8s -125,800
@787 stop 11
@787.3 ask ra-03
@787.6 stop 4

# 3. Onto the motorway, from the acceleration lane
@930 cut 1500
@1500 road motorway merge=yes
@1500 steer 9 len=0
@1500 speed 100
@1512 sign right E1
@1500 car colour=4 : 5.4,1512 | 3s 5.4,1597 | 3s~ 1.8,1680 | 30s 1.8,2600
@1530 ask mw-06 mw-37
@1580 steer 5.4 len=80
@1700 road motorway
@1700 ask sp-04
@1700 speed 110

# 4. Overtaking a lorry
@1750 truck colour=2 : 5.4,1800 | 60s 5.4,3120
@1838 steer 1.8 len=60
@2015 steer 5.4 len=60
@1900 ask mw-32 pl-23

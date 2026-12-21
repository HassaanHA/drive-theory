# Denmark - country road at dusk, a level crossing and the motorway. Format: content/DRIVES.md
ID: country
T: Landevej og motorvej || Country road and motorway
D: I skumringen: vildt på vejen, en jernbaneoverkørsel med bomme og en tur op på motorvejen. || At dusk: deer on the road, a level crossing with barriers and a drive onto the motorway.
W: dusk
L: 2300

@0 road rural
@0 speed 80
@20 ask sign-E56 sp-02
@45 sign right E56
@120 curve 14 110
@150 car colour=0 : -1.75,420 | 12s -1.75,80

# 1. Deer at dusk
@300 sign right A26
@330 curve -10 100
@435 deer : 14,470 | 2.6s -14,472
@452 ask sa-47
@432 speed 40
@452 deer always face=left : 9,480 | wait 1.2s | 2.8s -14,482
@466 stop 2.5
@520 speed 80

# 2. A level crossing with barriers
@660 sign right A73
@640 ask sign-A73
@795 sign right A74.1
@800 rail trigger=760 down=0 up=14
@768 ask ra-02 ra-01
@770 train : 125,800 | 8s -125,800
@787 stop 14

# 3. Onto the motorway, from the acceleration lane
@930 cut 1500
@1500 road motorway merge=yes
@1500 steer 9 len=0
@1500 speed 100
@1512 sign right E42
@1500 car colour=1 : 5.4,1512 | 3s 5.4,1597 | 3s~ 1.8,1680 | 30s 1.8,2600
@1530 ask pl-17 mw-11
@1580 steer 5.4 len=80
@1700 road motorway
@1700 ask sp-03
@1700 speed 110

# 4. A lorry in the right-hand lane
@1750 truck colour=0 : 5.4,1800 | 60s 5.4,3120
@1838 steer 1.8 len=60
@2015 steer 5.4 len=60
@1900 ask pl-53 mw-06

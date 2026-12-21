# Road works and other obstacles: the works sign, a closed lane on our side (we wait for oncoming traffic), the speed
# limit at works, a lorry parked on our side, and a slow works tractor on the motorway.
ID: roadworks
T: Vejarbejde || Road works
D: Vejarbejde og forhindringer: et lukket spor, hastighed og et langsomt arbejdskøretøj på motorvejen. || Road works and obstacles: a closed lane, speed and a slow works vehicle on the motorway.
L: 1300

@0 road rural
@0 speed 70

# 1. The road works sign.
@120 sign right A39
@95 ask sign-A39
@150 speed 50

# 2. Our lane is closed and nobody is working today. Oncoming traffic goes first: the obstacle is on our side.
@250 works to=380 side=right taper=20
@227 car colour=5 face=front : -1.75,330 | 14s -1.75,90
@232 stop 1
@232.3 ask sp-51
@232.6 stop 5
@237 steer -1.3 len=15
@386 steer 1.75 len=20

# 3. Speeding at road works.
@300 ask sp-18

# 4. A lorry parked on our side, and a car coming towards us.
@600 truck colour=0 always : 1.9,600
@560 car colour=3 face=front : -1.75,700 | 16s -1.75,420
@578 stop 1
@578.3 ask pl-16
@578.6 stop 5
@582 steer -1.2 len=12
@613 steer 1.75 len=15
@640 speed 70

# 5. On the motorway: a slow works tractor with a flashing amber light.
@720 cut 900
@900 road motorway lanes=2
@900 steer 5.4 len=1
@900 speed 110
@900 tractor beacon always : 5.4,1000 | 60s 5.4,1500
@985 ask mw-34 mw-33
@990 steer 1.8 len=50
@1150 steer 5.4 len=60

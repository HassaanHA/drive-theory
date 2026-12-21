# Finland - a winter road in Lapland: snow, reindeer, an ambulance and a level crossing. Format: content/DRIVES.md
ID: winter
T: Talvitiellä || På vinterväg || On a winter road
D: Lumisateessa: jyrkkä mutka, porot tiellä, vastaan tuleva ambulanssi ja rautatien tasoristeys puomeineen. || I snöfall: en skarp kurva, renar på vägen, en mötande ambulans och en plankorsning med bommar. || In falling snow: a sharp bend, reindeer on the road, an oncoming ambulance and a level crossing with barriers.
W: snow
L: 1700

@0 road rural
@0 speed 80
@25 ask sp-02 sp-10
@60 speed 70
@90 car colour=3 : -1.75,330 | 11s -1.75,40

# 1. A sharp bend to the right
@170 sign right A1.1
@150 ask sign-A1.1 pl-52
@175 speed 50
@205 steer 2.3 len=20
@225 curve 60 90
@320 steer 1.75 len=25
@330 speed 70

# 2. Reindeer on the road
@420 sign right A20.2
@405 ask sign-A20.2
@470 speed 40
@496 ask wi-25
@470 reindeer always face=front : 1.3,520 | wait 5s | 6s -10,525
@470 reindeer always face=left : -1.9,527 | wait 6.5s | 5s -11,531
@470 reindeer always face=right : 4.4,534 | wait 4s | 4s 11,538
@505 stop 9
@560 speed 70

# 3. An ambulance coming towards us
@745 ambulance : -1.75,905 | 14s -1.75,555 | 10s -1.75,305
@780 ask rw-59
@785 speed 40
@785 steer 2.7 len=20
@880 steer 1.75 len=30
@900 speed 70

# 4. A level crossing with barriers
@1230 ask signr-A27
@1250 sign right A27
@1395 sign right A29.1
@1400 rail trigger=1360 down=0 up=14
@1368 ask ra-04 ra-02
@1370 train colour=2 : 125,1400 | 8s -125,1400
@1387 stop 14
@1420 speed 70

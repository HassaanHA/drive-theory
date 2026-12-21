# Finland - a country road at dusk: a cyclist, a tractor from a field, an oncoming overtaker, deer, a pedestrian and an ambulance. Format: content/DRIVES.md
ID: dusk
T: Maantiellä hämärässä || På landsväg i skymningen || Country road at dusk
D: Pyöräilijä ja vastaantuleva auto, pellolta tielle tuleva traktori, vastaantuleva ohittaja, peuroja tiellä, jalankulkija tien reunassa ja ambulanssi takaa. || En cyklist och en mötande bil, en traktor som kör ut från en åker, en mötande bil som kör om, hjortdjur på vägen, en fotgängare vid vägkanten och en ambulans bakifrån. || A cyclist and an oncoming car, a tractor pulling out from a field, an oncoming overtaker, deer on the road, a pedestrian at the roadside and an ambulance from behind.
W: dusk
L: 2150

@0 road rural
@0 speed 80

# 1. A cyclist ahead, and a car coming towards us
@60 bike colour=1 always : 2.6,170 | 80s 2.6,530
@150 car colour=4 : -1.75,420 | 11s -1.75,150
@170 ask vu-20 pl-26
@175 speed 25
@240 steer -0.3 len=25
@240 speed 60
@288 steer 1.75 len=30
@300 speed 80

# 2. A tractor pulls out of a field track onto the road
@620 junction right
@560 tractor : 13,621.7 | 3s 6,621.7 | 3s~ 1.75,632 | 44s 1.75,940 | 4s~ 2.6,962 | wait 1.5s | 3s~ -2.0,979 | 3s -14,981.7
@590 ask rw-09
@560 speed 25

# 3. The tractor slows and moves to the right edge: it may turn left
@980 junction left
@918 ask ha-35
@948 stop 6
@1000 speed 80

# 4. An oncoming car overtakes a lorry and comes into our lane
@1150 truck colour=0 : -1.75,1364 | 20s -1.75,1064
@1150 car colour=6 : -1.75,1387 | 3s 0.6,1327 | 4.1s 0.6,1245 | 1.5s -1.75,1215 | 10s -1.75,1015
@1180 speed 30
@1180 steer 2.7 len=20
@1215 ask ha-09
@1270 steer 1.75 len=25
@1280 speed 80

# 5. Deer at dusk: one crosses, more may follow
@1330 sign right A20.3
@1395 deer : 14,1440 | 2.6s -14,1442
@1392 speed 40
@1412 ask ha-30
@1412 deer always face=left : 9,1450 | wait 1.2s | 2.8s -14,1452
@1426 stop 2.5
@1480 speed 80

# 6. A pedestrian walking towards us at the edge of the road
@1560 pedestrian colour=0 always face=front : -3.2,1650 | 60s -3.2,1570
@1615 ask vu-08 vu-10
@1615 speed 50
@1660 speed 80

# 7. An ambulance with blue lights comes up behind us
@1780 ambulance : 0.2,1750 | 4s -0.4,1850 | 12s -1.0,2150
@1765 speed 40
@1765 steer 2.6 len=25
@1812 ask rw-28
@1900 steer 1.75 len=30
@1900 speed 80

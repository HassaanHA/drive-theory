# Sweden - a country road: a cyclist, a tractor behind a solid line, overtaking, an oncoming overtaker, a pedestrian and an ambulance. Format: content/DRIVES.md
ID: tractor
T: Traktor och cyklist på landsvägen || Tractor and cyclist on the country road
D: En cyklist och en mötande bil, en traktor bakom en heldragen linje, en omkörning, en mötande bil som kör om i ditt körfält, en gående på vägkanten och en ambulans bakifrån. || A cyclist and an oncoming car, a tractor behind a solid line, overtaking, an oncoming car overtaking in your lane, a pedestrian on the verge and an ambulance from behind.
W: day
L: 2150

@0 road rural
@0 speed 70

# 1. A cyclist ahead, and a car coming towards us
@60 bike colour=3 always : 2.6,170 | 80s 2.6,530
@150 car colour=4 : -1.75,420 | 11s -1.75,150
@170 ask vu-58 vu-35
@175 speed 25
@240 steer -0.3 len=25
@240 speed 60
@288 steer 1.75 len=30
@300 speed 70

# 2. A slow-vehicle sign, a tractor and a solid centre line
@430 sign right A31
@405 ask sign-A31
@560 road rural centre=solid
@480 tractor always : 1.75,560 | 120s 1.75,1393
@600 ask ma-01
@600 speed 25
@700 car colour=1 : -1.75,980 | 14s -1.75,690

# 3. The line becomes broken and the road is clear: overtake the tractor
@860 road rural
@866 ask pl-22 pl-46
@870 speed 70
@872 steer -1.75 len=40
@960 steer 1.75 len=40
@962 ask pl-47

# 4. An oncoming car overtakes a lorry and comes into our lane
@1150 truck colour=0 : -1.75,1364 | 20s -1.75,1064
@1150 car colour=6 : -1.75,1387 | 3s 0.6,1327 | 4.1s 0.6,1245 | 1.5s -1.75,1215 | 10s -1.75,1015
@1180 speed 30
@1180 steer 2.7 len=20
@1215 ask pl-40 sa-55
@1270 steer 1.75 len=25
@1280 speed 70

# 5. A pedestrian walking towards us on the verge
@1500 pedestrian colour=3 always face=front : -3.2,1590 | 60s -3.2,1510
@1555 ask vu-20 vu-10
@1555 speed 50
@1600 speed 70

# 6. An ambulance with blue lights comes up behind us
@1760 ambulance : 0.2,1730 | 4s -0.4,1830 | 12s -1.0,2150
@1745 speed 40
@1745 steer 2.6 len=25
@1792 ask rw-44
@1880 steer 1.75 len=30
@1880 speed 70

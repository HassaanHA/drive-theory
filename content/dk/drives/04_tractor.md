# Denmark - a country road: a cyclist, a tractor behind a no-crossing line, a car from a side road, a pedestrian and an ambulance. Format: content/DRIVES.md
ID: tractor
T: Traktor og cyklist på landevejen || Tractor and cyclist on the country road
D: En cyklist og en modkørende bil, en traktor bag en spærrelinje, en overhaling, en bil der kører ud fra en sidevej, en fodgænger i vejkanten og en udrykning bagfra. || A cyclist and an oncoming car, a tractor behind a no-crossing line, overtaking, a car pulling out of a side road, a pedestrian at the roadside and an ambulance from behind.
W: day
L: 2150

@0 road rural
@0 speed 80
@20 ask sp-02

# 1. A cyclist ahead, and a car coming towards us
@60 bike colour=2 always : 2.6,170 | 80s 2.6,530
@150 car colour=4 : -1.75,420 | 11s -1.75,150
@170 ask vu-14 li-42
@175 speed 25
@240 steer -0.3 len=25
@240 speed 60
@288 steer 1.75 len=30
@300 speed 80

# 2. A tractor, and a solid line in the middle: no crossing
@560 road rural centre=solid
@480 tractor always : 1.75,560 | 120s 1.75,1393
@600 ask mk-05 sp-24
@600 speed 25
@700 car colour=1 : -1.75,980 | 14s -1.75,690

# 3. The line becomes broken and the road is clear: overtake the tractor
@860 road rural
@866 ask pl-07 sp-39
@870 speed 80
@872 steer -1.75 len=40
@960 steer 1.75 len=40
@962 ask pl-13

# 4. On a main road: a car pulls out of a side road on the left
@1120 sign right B16
@1090 ask rw-13
@1300 junction left give=them
@1262 car colour=5 blink=right : -12,1298.3 | 2.2s~ -4,1298.3 | 2.6s~ 1.75,1306 | 9s 1.75,1436 | 2.4s~ 6,1451.7 | 3s 22,1451.7
@1452 junction right
@1276 ask rw-57
@1250 speed 40
@1288 stop 2
@1300 speed 60
@1460 speed 80

# 5. A pedestrian walking towards us at the roadside
@1500 pedestrian colour=3 always face=front : -3.2,1590 | 60s -3.2,1510
@1555 ask vu-07
@1555 speed 50
@1600 speed 80

# 6. An ambulance with blue lights comes up behind us
@1760 ambulance : 0.2,1730 | 4s -0.4,1830 | 12s -1.0,2150
@1745 speed 40
@1745 steer 2.6 len=25
@1792 ask rw-50
@1880 steer 1.75 len=30
@1880 speed 80

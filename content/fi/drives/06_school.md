# Finland - a living street, a school road, an ice-cream van, a school transport and an elderly pedestrian. Format: content/DRIVES.md
ID: school
T: Pihakatu ja koulutie || Gårdsgata och skolväg || Living street and school road
D: Pihakadulla kävelijä keskellä katua, pihakadulta kadulle, koulun lähellä jäätelöauto, lapsiryhmä suojatien ulkopuolella, koulukuljetus ja vanhus rollaattorin kanssa. || En fotgängare mitt på gårdsgatan, ut från gårdsgatan, en glassbil nära skolan, en barngrupp som går över gatan, en skolskjuts och en äldre person med rollator. || A pedestrian in the middle of a living street, out of the living street, an ice-cream van near a school, a group of children crossing, a school transport and an elderly person with a walker.
W: day
L: 1000

@0 road town centre=none
@0 speed 20

# 1. A living street: a pedestrian walks in the middle
@16 sign right E24
@2 ask vu-14 rw-69
@0 pedestrian colour=3 always face=front : 0.4,46 | wait 3s | 9s 0.4,34 | 2.5s -3.9,33
@14 ask vu-13
@20 speed 8
@24 stop 5

# 2. Out of the living street onto an ordinary street
@60 sign right E25
@62 junction both give=us
@44 car colour=2 : -14,60.3 | 6.3s 22,60.3
@47 ask rw-07
@54.5 stop 3
@70 road town cycle=yes
@70 speed 40

# 3. Near a school: a child looks at an ice-cream van across the street
@160 sign right A17
@135 ask vu-37
@240 van colour=3 always face=front : -2.4,262
@240 child colour=4 always face=left : 5.0,258 | wait 60s
@240 ask vu-55
@236 speed 20
@275 speed 40

# 4. A group of children crossing, away from a crossing
@388 pedestrian colour=1 always face=left : 6.6,420 | wait 1s | 11s -6.6,420
@388 child colour=2 always face=left : 7.4,419.3 | wait 1s | 11s -5.8,419.3
@388 child colour=4 always face=left : 7.6,420.7 | wait 1s | 11s -5.6,420.7
@388 child colour=6 always face=left : 8.4,419.6 | wait 1s | 11s -4.8,419.6
@388 child colour=3 always face=left : 9.2,420.4 | wait 1s | 11s -4.0,420.4
@392 ask rw-31
@408 stop 9

# 5. A school transport has stopped: children get off
@584 sign right E6
@532 ask vu-22
@560 bus always : 1.6,570 | wait 60s
@558 child colour=5 always face=left : 2.3,583.4 | wait 1s | 5.5s -5.5,583.4
@558 stop 7
@559 steer -1.3 len=8
@559 speed 15
@590 steer 1.6 len=15
@605 speed 40

# 6. An elderly person with a walker at the edge of the street
@700 pedestrian colour=0 always : 3.2,770 | 120s 3.2,830
@742 ask vu-53
@730 speed 20
@745 steer 0.4 len=15
@800 steer 1.6 len=15
@815 speed 40

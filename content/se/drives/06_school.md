# Sweden - a walking-pace zone, children by the road, a school bus and a dead-end street. Format: content/DRIVES.md
ID: school
T: Gångfartsområde och skolväg || Walking-pace zone and school road
D: Ett gångfartsområde med ett barn mitt i gatan, ut på gatan från området, lekande barn, en barngrupp som går över, en skolbuss och en bil från en återvändsgata. || A walking-pace zone with a child in the middle of the street, out of the zone onto the street, children playing, a group of children crossing, a school bus and a car from a dead-end street.
W: day
L: 900

@0 road town centre=none
@0 speed 7

# 1. A walking-pace zone: a child walks in the middle of the street
@16 sign right E9
@2 ask vu-13
@0 child colour=4 always : 0.6,24 | 14s 0.6,44 | 2s 3.9,45
@14 ask vu-52
@19 stop 5

# 2. Out of the zone onto the street
@60 sign right E10
@62 junction both give=us
@40 car colour=2 : -18,60.3 | 7s 22,60.3
@46 ask rw-08
@54.5 stop 3
@70 road town cycle=yes
@70 speed 40

# 3. Children playing at the roadside
@170 sign right A15
@188 child colour=1 always face=left : 5.8,212 | wait 60s
@188 child colour=6 always face=right : 4.6,214.5 | wait 60s
@188 ball always : 5.2,213.2
@185 ask vu-11
@185 speed 25
@230 speed 40

# 4. A group of children with a leader crossing
@338 pedestrian colour=1 always face=left : 6.6,370 | wait 1s | 11s -6.6,370
@338 child colour=2 always face=left : 7.4,369.3 | wait 1s | 11s -5.8,369.3
@338 child colour=4 always face=left : 7.6,370.7 | wait 1s | 11s -5.6,370.7
@338 child colour=6 always face=left : 8.4,369.6 | wait 1s | 11s -4.8,369.6
@338 child colour=3 always face=left : 9.2,370.4 | wait 1s | 11s -4.0,370.4
@342 ask rw-37
@358 stop 9

# 5. A school bus letting children off
@534 sign right E22
@482 ask vu-12
@510 bus always : 1.6,520 | wait 60s
@508 child colour=5 always face=left : 2.3,533.4 | wait 1s | 5.5s -5.5,533.4
@508 stop 7
@509 steer -1.3 len=8
@509 speed 15
@540 steer 1.6 len=15
@555 speed 40

# 6. A car comes out of a dead-end street on the right
@760 junction right
@765 sign right E17
@730 ask rw-55
@712 car colour=0 blink=left : 12,761.7 | 2s 6,761.7 | 2.5s~ -1.6,758 | 12s -1.6,640
@752 stop 4

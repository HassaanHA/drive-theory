# Denmark - a pedestrian street, a school road, a school bus and a play street. Format: content/DRIVES.md
ID: school
T: Gågade, skolevej og legegade || Pedestrian street, school road and play street
D: Ud af en gågade, en skolevej med en børnegruppe, en bus med børn ved stoppestedet og en legegade med børn på vejen. || Out of a pedestrian street, a school road with a group of children, a bus letting children off at a stop and a play street with children on the road.
W: day
L: 860

@0 road town centre=none
@0 speed 15
@0 pedestrian colour=2 always face=front : -2.0,95 | 50s -2.0,45
@0 pedestrian colour=5 always : 4.0,60 | 60s 4.0,120
@0 pedestrian colour=6 always face=right : -4.2,82

# 1. Out of the pedestrian street onto an ordinary road
@75 sign right E50
@58 ask rw-61
@92 junction both give=us
@76 car colour=4 : -18,90.3 | 6s 22,90.3
@84.5 stop 3
@100 road town cycle=yes
@100 speed 40

# 2. Children ahead: a group crossing with a leader
@200 sign right A22
@170 ask sign-A22 vu-05
@268 pedestrian colour=1 always face=left : 6.6,300 | wait 1s | 11s -6.6,300
@268 child colour=2 always face=left : 7.4,299.3 | wait 1s | 11s -5.8,299.3
@268 child colour=4 always face=left : 7.6,300.7 | wait 1s | 11s -5.6,300.7
@268 child colour=6 always face=left : 8.4,299.6 | wait 1s | 11s -4.8,299.6
@268 child colour=3 always face=left : 9.2,300.4 | wait 1s | 11s -4.0,300.4
@272 ask rw-54
@288 stop 9

# 3. A bus letting children off at a stop
@464 sign right E31
@412 ask vu-21 rw-56
@440 bus always : 1.6,450 | wait 60s
@438 child colour=5 always face=left : 2.3,463.4 | wait 1s | 5.5s -5.5,463.4
@438 stop 7
@439 steer -1.3 len=8
@439 speed 15
@470 steer 1.6 len=15
@485 speed 40

# 4. A play street: children on the road
@560 sign right E51
@560 road town centre=none
@560 speed 15
@596 ask vu-36
@585 child colour=1 always face=front : 0.8,625 | wait 5s | 2.5s 4.4,626
@585 child colour=3 always face=right : -1.2,628 | wait 4s | 2.5s -4.4,628
@585 ball always : 0.2,624
@612 stop 6
@680 ask en-02

# 5. The play street ends
@760 sign right E52
@735 ask sign-E52
@770 road town cycle=yes
@770 speed 40

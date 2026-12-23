# France - who gives way at junctions. Format: content/DRIVES.md
ID: junctions
T: Priorités aux intersections || Priority at junctions
D: Une route prioritaire, sa fin, la priorité à droite, un cédez-le-passage, un stop et un feu jaune clignotant. || A priority road and its end, priority to the right, a give-way sign, a stop sign and a flashing amber light.
W: day
L: 1120

@0 road town
@0 speed 50
@10 car colour=5 : -1.6,190 | 13s -1.6,10

# 1. A priority road: a car waits in a side road on the right
@20 ask sign-AB6
@50 sign right AB6
@170 junction right give=them
@145 ask rw-20
@100 car colour=2 always blink=left face=left : 7.1,171.7 | wait 30s

# 2. A car from the left rolls towards its give-way line
@330 junction left give=them
@270 car colour=4 : -16,328.3 | 2.5s -10,328.3 | 3s~ -7.0,328.3 | wait 20s
@308 ask pr-20
@296 speed 30
@335 speed 50

# 3. The priority road ends, then a junction with no sign at all: a car from the right
@400 sign right AB7
@375 ask sign-AB7 rw-21
@560 junction both
@515 car colour=6 : 13,561.7 | 6.2s -18,561.7
@530 ask rw-01
@552 stop 1.5

# 4. Give way: a car on the priority road from the left
@720 junction both give=us
@711 sign right AB3a
@700 ask sign-AB3a rw-08
@692 car colour=3 : -16,718.3 | 6s 25,718.3
@712.5 stop 3.5

# 5. Stop: stop at the line, then creep forward to see
@880 junction both give=stop
@871 sign right AB4
@850 ask sign-AB4 ma-09
@872.5 stop 2.5
@872.8 ask rw-24
@874.5 stop 5
@872 car colour=1 : -20,878.3 | wait 4.5s | 5s 22,878.3

# 6. A flashing amber light: the signs and priority to the right apply
@1040 junction both
@1034.5 lights right trigger=1010 amber@-99 amber@-40 off@-39.5 amber@-39 off@-38.5 amber@-38 off@-37.5 amber@-37 off@-36.5 amber@-36 off@-35.5 amber@-35 off@-34.5 amber@-34 off@-33.5 amber@-33 off@-32.5 amber@-32 off@-31.5 amber@-31 off@-30.5 amber@-30 off@-29.5 amber@-29 off@-28.5 amber@-28 off@-27.5 amber@-27 off@-26.5 amber@-26 off@-25.5 amber@-25 off@-24.5 amber@-24 off@-23.5 amber@-23 off@-22.5 amber@-22 off@-21.5 amber@-21 off@-20.5 amber@-20 off@-19.5 amber@-19 off@-18.5 amber@-18 off@-17.5 amber@-17 off@-16.5 amber@-16 off@-15.5 amber@-15 off@-14.5 amber@-14 off@-13.5 amber@-13 off@-12.5 amber@-12 off@-11.5 amber@-11 off@-10.5 amber@-10 off@-9.5 amber@-9 off@-8.5 amber@-8 off@-7.5 amber@-7 off@-6.5 amber@-6 off@-5.5 amber@-5 off@-4.5 amber@-4 off@-3.5 amber@-3 off@-2.5 amber@-2 off@-1.5 amber@-1 off@-0.5 amber@0 off@0.5 amber@1 off@1.5 amber@2 off@2.5 amber@3 off@3.5 amber@4 off@4.5 amber@5 off@5.5 amber@6 off@6.5 amber@7 off@7.5 amber@8 off@8.5 amber@9 off@9.5 amber@10 off@10.5 amber@11 off@11.5 amber@12 off@12.5 amber@13 off@13.5 amber@14 off@14.5 amber@15 off@15.5 amber@16 off@16.5 amber@17 off@17.5 amber@18 off@18.5 amber@19 off@19.5 amber@20 off@20.5 amber@21 off@21.5 amber@22 off@22.5 amber@23 off@23.5 amber@24 off@24.5 amber@25 off@25.5 amber@26 off@26.5 amber@27 off@27.5 amber@28 off@28.5 amber@29 off@29.5 amber@30
@1010 ask rw-15
@1010 car colour=0 : 16,1041.7 | wait 1s | 7s -24,1041.7
@1031.6 stop 4

# France - a drive into town. Format: content/DRIVES.md
ID: town
T: En ville || Into town
D: Entrée d'agglomération, un passage piéton, un bus à l'arrêt, un cycliste venant de droite, des feux et un ballon entre les voitures garées. || Entering a built-up area, a zebra crossing, a bus at a stop, a cyclist from the right, traffic lights and a ball between parked cars.
W: day
L: 1180

@0 road rural
@0 speed 80
@40 curve 8 90
@60 car colour=2 : -1.75,260 | 9s -1.75,40

# 1. Into a built-up area: 50 km/h from the town sign
@130 ask sign-EB10 sp-01
@158 sign right EB10
@158 speed 50
@172 road town cycle=yes

# 2. A pedestrian waiting at a zebra crossing
@260 crossing
@262 sign right C20a
@232 ask rw-09
@236 pedestrian colour=3 always : 6.8,261 | 9.5s -6.8,261
@254 stop 6.5
@300 car colour=5 : -1.6,470 | 11s -1.6,300
@330 bike colour=2 : 4.6,360 | 30s 4.6,500

# 3. A bus indicates and pulls out from its stop
@380 road town
@466 sign right C6
@415 ask rw-26
@418 bus always blink=left : 1.6,452 | wait 1.5s | 5s~ 1.6,482 | 14s 1.6,682
@436 stop 3
@505 cut 700

# 4. A warning sign, then a junction without signs: a cyclist from the right
@745 sign right AB1
@722 ask sign-AB1
@820 junction both
@790 ask rw-22
@775 bike colour=1 : 9.5,821.2 | 7s -12,821.2
@812 stop 3

# 5. Traffic lights turning amber
@940 junction both
@934.5 lights right trigger=910 green@-99 amber@-0.3 red@3 green@12.5
@910 ask rw-16
@931.6 stop 9.5
@950 car colour=6 : -1.6,1080 | 9s -1.6,960

# 6. A 30 zone with parked cars, then a ball rolls out between them
@1000 road town centre=none
@1000 steer -0.1 len=25
@1005 sign right B30
@982 ask sp-28
@1005 speed 30
@1072 car always colour=3 face=back : 2.4,1072
@1079 car always colour=0 face=back : 2.4,1079
@1099 car always colour=5 face=back : 2.4,1099
@1105 van always colour=1 face=back : 2.4,1105
@1118 car always colour=4 face=back : 2.4,1118
@1064 ball : 3.6,1095 | 2.2s -4.2,1096
@1064 child colour=2 always face=left : 4.4,1094.5 | wait 2.2s | 1.1s~ 1.4,1094.5 | wait 2s | 1.2s 4.4,1094.5
@1072 ask vu-38
@1083 stop 4.5

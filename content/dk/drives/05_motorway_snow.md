# Denmark - motorway in snow: a queue, an emergency corridor, the end of the motorway and a give-way junction. Format: content/DRIVES.md
ID: snow
T: Motorvej i sne || Motorway in snow
D: Sne og glat føre: kø på motorvejen, en redningskorridor med en udrykning, motorvejen ender, en bil glider ud fra en sidevej og et kryds med vigepligt. || Snow and slippery roads: a queue on the motorway, an emergency corridor with an ambulance, the end of the motorway, a car sliding out of a side road and a give-way junction.
W: snow
L: 1760

@0 road motorway
@0 speed 90
@30 ask sa-18

# 1. Queues ahead
@350 sign right A20
@320 ask sign-A20
@430 speed 50

# 2. The traffic stops: form an emergency corridor
@640 car colour=1 always : 5.4,690 | 5s 5.4,697 | 5s~ 6.6,704 | wait 13s | 6s~ 5.4,762 | 16.7s 5.4,1110
@640 truck colour=2 always : 5.4,700 | 5s 5.4,707 | 5s~ 6.7,714 | wait 13s | 6s~ 5.4,772 | 16.7s 5.4,1125
@640 car colour=4 always : 1.8,694 | 5s 1.8,701 | 5s~ 0.7,708 | wait 13s | 6s~ 1.8,770 | 16.7s 1.8,1118
@640 van colour=0 always : 1.8,704 | 5s 1.8,711 | 5s~ 0.7,718 | wait 13s | 6s~ 1.8,780 | 16.7s 1.8,1135
@655 ask mw-21
@683 steer 6.5 len=14

# 3. An ambulance comes through the corridor
@690 ambulance : 3.6,630 | 12s 3.6,900 | 100s 3.6,4000
@697 stop 1
@697.3 ask mw-40
@697.6 stop 13.5
@700 speed 70
@720 steer 5.4 len=40

# 4. The motorway ends
@1000 sign right E44
@975 ask sign-E44
@1040 cut 1200
@1200 road rural
@1200 speed 70

# 5. Slippery road: a car slides out of a side road
@1300 sign right A31
@1275 ask sign-A31
@1430 junction right give=them
@1385 car colour=6 : 20,1431.7 | 3.4s~ 5.3,1431.7 | wait 20s
@1400 ask sa-63
@1385 speed 30
@1408 steer 1.2 len=15
@1445 steer 1.75 len=20
@1450 speed 70

# 6. A junction with a give-way sign
@1680 junction both give=us
@1671 sign right B11
@1645 ask rw-04 rw-17
@1636 car colour=3 : -18,1678.3 | 7s 24,1678.3
@1640 car colour=5 : 18,1681.7 | 7s -24,1681.7
@1672.5 stop 4

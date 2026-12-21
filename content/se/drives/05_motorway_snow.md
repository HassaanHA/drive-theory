# Sweden - motorway in snow: a queue, the end of the motorway, an oncoming lorry and ambulance, and a give-way junction. Format: content/DRIVES.md
ID: snow
T: Motorväg i snö || Motorway in snow
D: Snö och halka: kö på motorvägen, motorvägen upphör, en mötande lastbil som yr upp snö, en mötande ambulans och en korsning med väjningsplikt. || Snow and slippery roads: a queue on the motorway, the end of the motorway, an oncoming lorry throwing up snow, an oncoming ambulance and a give-way junction.
W: snow
L: 1900

@0 road motorway
@0 speed 90
@30 ask sa-24

# 1. Queues ahead
@350 sign right A34
@320 ask sign-A34
@430 speed 50

# 2. The end of the queue
@640 car colour=1 always : 5.4,690 | 5s 5.4,697 | 5s~ 5.4,704 | wait 13s | 6s~ 5.4,762 | 16.7s 5.4,1110
@640 truck colour=2 always : 5.4,700 | 5s 5.4,707 | 5s~ 5.4,714 | wait 13s | 6s~ 5.4,772 | 16.7s 5.4,1125
@640 car colour=4 always : 1.8,694 | 5s 1.8,701 | 5s~ 1.8,708 | wait 13s | 6s~ 1.8,770 | 16.7s 1.8,1118
@640 van colour=0 always : 1.8,704 | 5s 1.8,711 | 5s~ 1.8,718 | wait 13s | 6s~ 1.8,780 | 16.7s 1.8,1135
@655 ask mw-12
@697 stop 1
@697.3 ask sp-49
@697.6 stop 13.5
@700 speed 70

# 3. The motorway ends
@1000 sign right E2
@975 ask sign-E2
@1040 cut 1200
@1200 road rural
@1200 speed 70

# 4. A lorry comes towards us in loose snow
@1210 truck colour=1 : -1.75,1471 | 12s -1.75,1171
@1300 ask sa-48
@1290 speed 50
@1340 speed 70

# 5. An ambulance with blue lights comes towards us
@1440 ambulance : -1.75,1650 | 14s -1.75,1270 | 10s -1.75,970
@1490 ask rw-11
@1480 speed 30
@1480 steer 2.7 len=20
@1560 steer 1.75 len=30
@1570 speed 70

# 6. Slippery road, then a junction with a give-way sign
@1680 sign right A10
@1655 ask sign-A10
@1820 junction both give=us
@1811 sign right B1
@1785 ask rw-02 rw-67
@1776 car colour=3 : -18,1818.3 | 7s 24,1818.3
@1780 car colour=5 : 18,1821.7 | 7s -24,1821.7
@1812.5 stop 4
